#!/usr/bin/env python3
"""Second pass: rewrite Java 14+ switch expressions / arrow statements as classic switch.

Handles the shapes that actually occur in the mcfriend sources:
  * `return switch (v) { case A -> e; default -> d; };`
  * `lhs = switch (v) { ... };`
  * `switch (v) { case A -> stmt; default -> { ... } }`   (arrow statement)

Bodies may be expressions or blocks; `yield x;` inside a block becomes a
`return x;` (return-switch) or `lhs = x; break;` (assignment switch).
The three call-argument switches are left for manual handling and reported.
"""

import re
import sys
from pathlib import Path

IDENT = r'[^\W\d]\w*'


def find_matching(s, start):
    pairs = {'(': ')', '{': '}', '[': ']'}
    opener = s[start]
    closer = pairs[opener]
    depth = 0
    i = start
    n = len(s)
    while i < n:
        c = s[i]
        if c == '"':
            if s.startswith('"""', i):
                j = s.find('"""', i + 3)
                i = n if j < 0 else j + 3
                continue
            i += 1
            while i < n:
                if s[i] == '\\':
                    i += 2
                    continue
                if s[i] == '"':
                    i += 1
                    break
                i += 1
            continue
        if c == "'":
            i += 1
            while i < n:
                if s[i] == '\\':
                    i += 2
                    continue
                if s[i] == "'":
                    i += 1
                    break
                i += 1
            continue
        if c == '/' and i + 1 < n and s[i + 1] == '/':
            j = s.find('\n', i)
            i = n if j < 0 else j
            continue
        if c == '/' and i + 1 < n and s[i + 1] == '*':
            j = s.find('*/', i + 2)
            i = n if j < 0 else j + 2
            continue
        if c == opener:
            depth += 1
        elif c == closer:
            depth -= 1
            if depth == 0:
                return i
        i += 1
    return -1


def split_cases(body):
    """Split a switch body into [(label_text, arrow_body_or_None)] at depth 0."""
    marks = []
    depth = 0
    i = 0
    n = len(body)
    while i < n:
        c = body[i]
        if c == '"':
            i += 1
            while i < n:
                if body[i] == '\\':
                    i += 2
                    continue
                if body[i] == '"':
                    i += 1
                    break
                i += 1
            continue
        if c == "'":
            i += 1
            while i < n:
                if body[i] == '\\':
                    i += 2
                    continue
                if body[i] == "'":
                    i += 1
                    break
                i += 1
            continue
        if c in '({[':
            depth += 1
        elif c in ')}]':
            depth -= 1
        elif depth == 0 and (body.startswith('case', i) or body.startswith('default', i)):
            prev_ok = i == 0 or not (body[i - 1].isalnum() or body[i - 1] == '_')
            word_end = i + (4 if body.startswith('case', i) else 7)
            next_ok = word_end < n and (body[word_end].isspace() or body[word_end] in '({')
            if prev_ok and next_ok:
                marks.append(i)
        i += 1
    if not marks:
        return []
    segments = []
    for k, start in enumerate(marks):
        end = marks[k + 1] if k + 1 < len(marks) else n
        segments.append(body[start:end])
    return segments


def arrow_index(seg):
    depth = 0
    i = 0
    n = len(seg)
    while i < n:
        c = seg[i]
        if c in '({[':
            depth += 1
        elif c in ')}]':
            depth -= 1
        elif depth == 0 and c == '-' and i + 1 < n and seg[i + 1] == '>':
            return i
        i += 1
    return -1


def labels(text):
    text = text.strip()
    if text.startswith('default'):
        return ['default:']
    body = text[len('case'):]
    out = []
    for part in split_top(body, ','):
        part = part.strip()
        if part:
            out.append('case ' + part + ':')
    return out


def split_top(s, sep=','):
    parts = []
    depth = 0
    cur = []
    i = 0
    n = len(s)
    while i < n:
        c = s[i]
        if c in '(<[{':
            depth += 1
        elif c in ')>]}':
            depth -= 1
        if c == sep and depth == 0:
            parts.append(''.join(cur))
            cur = []
        else:
            cur.append(c)
        i += 1
    parts.append(''.join(cur))
    return parts


def replace_yield(block_body, collector):
    """Replace top-level `yield X;` inside a case block."""
    out = []
    i = 0
    n = len(block_body)
    depth = 0
    while i < n:
        c = block_body[i]
        if c in '({[':
            depth += 1
            out.append(c)
            i += 1
            continue
        if c in ')}]':
            depth -= 1
            out.append(c)
            i += 1
            continue
        if block_body.startswith('yield', i) and (
                i == 0 or not (block_body[i - 1].isalnum() or block_body[i - 1] == '_')):
            j = i + 5
            while j < n and block_body[j].isspace():
                j += 1
            k = j
            d2 = 0
            while k < n:
                ch = block_body[k]
                if ch in '({[':
                    d2 += 1
                elif ch in ')}]':
                    if d2 == 0:
                        break
                    d2 -= 1
                elif ch == ';' and d2 == 0:
                    break
                k += 1
            expr = block_body[j:k].strip()
            out.append(collector(expr))
            i = k + 1 if k < n and block_body[k] == ';' else k
            continue
        out.append(c)
        i += 1
    return ''.join(out)


def case_is_arrow(seg):
    """A case is arrow-form only when '->' comes before any ':' at depth 0."""
    depth = 0
    i = 0
    n = len(seg)
    while i < n:
        c = seg[i]
        if c in '({[':
            depth += 1
        elif c in ')}]':
            depth -= 1
        elif depth == 0:
            if c == ':':
                return False
            if c == '-' and i + 1 < n and seg[i + 1] == '>':
                return True
        i += 1
    return False


def emit_case(label_lines, body_text, collector, indent):
    """Emit one classic case: labels, body, break as needed."""
    body = body_text.strip()
    out = []
    for lab in label_lines:
        out.append(indent + lab)
    if body.startswith('{'):
        inner_end = find_matching(body, 0)
        if inner_end == len(body) - 1:
            inner = body[1:-1]
            block = '{' + (replace_yield(inner, collector) if collector else inner) + '}'
        else:
            block = body
        out.append(indent + '    ' + block.strip())
        return '\n'.join(out)
    expr = body.rstrip()
    if expr.endswith(';'):
        expr = expr[:-1]
    expr = expr.strip()
    # `throw` (and `return`/`break`/`continue`) are statements, not values:
    # never prefix them with the result collector.
    if re.match(r'(?:throw|return|break|continue)\b', expr):
        out.append(indent + '    ' + expr + ';')
        return '\n'.join(out)
    if collector:
        out.append(indent + '    ' + collector(expr))
    else:
        out.append(indent + '    ' + expr + ';')
        out.append(indent + '    break;')
    return '\n'.join(out)


def leading_indent(s, pos):
    line_start = s.rfind('\n', 0, pos) + 1
    m = re.match(r'[ \t]*', s[line_start:])
    return m.group(0) if m else ''


def lhs_of(s, eq_pos):
    i = eq_pos - 1
    while i >= 0 and s[i] in ' \t':
        i -= 1
    end = i + 1
    depth = 0
    while i >= 0:
        c = s[i]
        if c in ')]}':
            depth += 1
        elif c in '([{':
            if depth == 0:
                break
            depth -= 1
        elif depth == 0 and c in ';{}':
            break
        i -= 1
    return s[i + 1:end].strip()


SWITCH_RE = re.compile(r'\bswitch\s*\(')


def transform_at(text, pos):
    """Rewrite the first arrow switch at/after `pos`.

    Returns (new_text, next_pos, status) where status is True (converted),
    None (classic switch, skipped) or a string (needs manual work).
    """
    m = SWITCH_RE.search(text, pos)
    if not m:
        return text, None, 'done'
    par = find_matching(text, m.end() - 1)
    if par < 0:
        return text, m.end(), 'unmatched-paren'
    rest = text[par + 1:]
    bm = re.search(r'\{', rest)
    if not bm:
        return text, m.end(), 'no-body'
    br = par + 1 + bm.start()
    end = find_matching(text, br)
    if end < 0:
        return text, m.end(), 'unmatched-brace'
    body = text[br + 1:end]
    if '->' not in body:
        return text, end + 1, None
    segments = split_cases(body)
    if not segments:
        return text, end + 1, None
    # Mixed/classic switches (case bodies containing lambdas) must be left alone.
    if not all(case_is_arrow(seg) for seg in segments):
        return text, end + 1, None

    before = text[:m.start()]
    stripped = before.rstrip()
    indent = leading_indent(text, m.start())

    collector = None
    decl_prefix = ''
    kind = 'stmt'
    stmt_start = m.start()
    if re.search(r'\breturn$', stripped):
        kind = 'return'
        stmt_start = stripped.rfind('return')
        collector = lambda e: 'return ' + e + ';'
    elif stripped.endswith('='):
        kind = 'assign'
        eq = len(stripped) - 1
        lhs = lhs_of(text, eq)
        if not lhs:
            return text, end + 1, 'assign-no-lhs'
        stmt_start = text.rfind(lhs, 0, eq)
        decl_prefix = ''
        name = lhs
        parts = lhs.rsplit(None, 1)
        if len(parts) == 2 and re.match(r'^[A-Za-zА-Яа-я_][\wА-Яа-я.<>\[\],? ]*$',
                                        parts[0].replace('.', '')):
            # `Type name = switch (...)`: declare once, assign per case.
            decl_prefix = lhs + ';\n' + indent
            name = parts[1]
        collector = (lambda L: (lambda e: L + ' = ' + e + '; break;'))(name)
    elif stripped.endswith('(') or stripped.endswith(','):
        return text, end + 1, 'arg-switch'

    out = []
    for seg in segments:
        ai = arrow_index(seg)
        if ai < 0:
            return text, end + 1, 'tail-colon-cases'
        label_text = seg[:ai]
        body_text = seg[ai + 2:]
        lab = labels(label_text)
        if not lab:
            return text, end + 1, 'tail-colon-cases'
        out.append(emit_case(lab, body_text, collector, indent))

    classic = ('switch (' + text[m.end():par] + ') {\n' + '\n'.join(out) + '\n' +
               indent + '}')
    tail_start = end + 1
    if kind == 'return':
        # The original `return switch (...) {...};` ends with ';' which would be
        # an unreachable empty statement once every case returns.
        j = tail_start
        while j < len(text) and text[j] in ' \t':
            j += 1
        if j < len(text) and text[j] == ';':
            tail_start = j + 1
    new = text[:stmt_start] + decl_prefix + classic + text[tail_start:]
    return new, stmt_start, True


def transform_once(text):
    """Backwards-compatible single-shot helper (unused by main)."""
    m = SWITCH_RE.search(text)
    if not m:
        return text, None
    par = find_matching(text, m.end() - 1)
    if par < 0:
        return text, 'unmatched-paren'
    rest = text[par + 1:]
    bm = re.search(r'\{', rest)
    if not bm:
        return text, 'no-body'
    br = par + 1 + bm.start()
    end = find_matching(text, br)
    if end < 0:
        return text, 'unmatched-brace'
    body = text[br + 1:end]
    if '->' not in body:
        return text, None  # classic switch: leave it, keep scanning after it
    segments = split_cases(body)
    if not segments:
        return text, 'no-cases'

    before = text[:m.start()]
    stripped = before.rstrip()
    indent = leading_indent(text, m.start())

    collector = None
    kind = 'stmt'
    stmt_start = m.start()
    if re.search(r'\breturn$', stripped):
        kind = 'return'
        stmt_start = stripped.rfind('return')
        collector = lambda e: 'return ' + e + ';'
    elif stripped.endswith('='):
        eq = len(stripped) - 1
        lhs = lhs_of(text, eq)
        if not lhs:
            return text, 'assign-no-lhs'
        kind = 'assign'
        stmt_start = text.rfind(lhs, 0, eq)
        collector = (lambda L: (lambda e: L + ' = ' + e + '; break;'))(lhs)
    elif stripped.endswith('(') or stripped.endswith(','):
        return text, 'arg-switch'

    out = []
    ok = True
    for seg in segments:
        ai = arrow_index(seg)
        if ai < 0:
            ok = False
            break
        label_text = seg[:ai]
        body_text = seg[ai + 2:]
        lab = labels(label_text)
        if not lab:
            ok = False
            break
        out.append(emit_case(lab, body_text, collector, indent))
    if not ok:
        return text, 'tail-colon-cases'

    classic = 'switch (' + text[m.end():par] + ') {\n' + '\n'.join(out) + '\n' + indent + '}'
    new = text[:stmt_start] + classic + text[end + 1:]
    return new, True


DECL_SWITCH_RE = re.compile(
    r'(?P<type>[A-Za-zА-Яа-я_][\wА-Яа-я.<>\[\], ?]*?[ \t]+)(?P<name>[A-Za-zА-Яа-я_]\w*)'
    r'\s*=\s*switch\s*\(')


def decl_switch_pass(text):
    """`Type name = switch (sel) { ... }` -> declare once, assign inside a classic switch."""
    count = 0
    pos = 0
    while True:
        m = DECL_SWITCH_RE.search(text, pos)
        if not m:
            break
        typ = m.group('type')
        if any(ch in typ for ch in '=;(){}'):
            pos = m.end()
            continue
        name = m.group('name')
        sw = text.index('switch', m.start())
        par = find_matching(text, sw + len('switch '))
        if par < 0:
            pos = m.end()
            continue
        brace = text.find('{', par)
        if brace < 0:
            pos = m.end()
            continue
        end = find_matching(text, brace)
        if end < 0:
            pos = m.end()
            continue
        body = text[brace + 1:end]
        segs = split_cases(body)
        if not segs or not all(case_is_arrow(s) for s in segs):
            pos = end + 1
            continue
        indent = leading_indent(text, m.start())
        out = []
        for seg in segs:
            ai = arrow_index(seg)
            if ai < 0:
                out = None
                break
            lab = labels(seg[:ai])
            if not lab:
                out = None
                break
            out.append(emit_case(lab, seg[ai + 2:], lambda e: name + ' = ' + e + '; break;', indent))
        if out is None:
            pos = end + 1
            continue
        selector = text[sw + len('switch ('):par]
        classic = ('switch (' + selector + ') {\n' + '\n'.join(out) + '\n' + indent + '}')
        text = text[:m.start()] + typ + name + ';\n' + indent + classic + text[end + 1:]
        count += 1
        pos = m.start() + 1
    return text, count


def main():
    root = Path(sys.argv[1])
    converted = 0
    manual = []
    for path in sorted(root.rglob('*.java')):
        text = path.read_text(encoding='utf-8')
        text, decl_count = decl_switch_pass(text)
        converted += decl_count
        pos = 0
        changed = 0
        while True:
            new, npos, status = transform_at(text, pos)
            if status == 'done':
                break
            if status is True:
                text = new
                pos = max(npos, pos + 1)
                changed += 1
                continue
            if isinstance(status, str) and status not in ('unmatched-paren', 'no-body'):
                manual.append((str(path.relative_to(root)), status))
            pos = max(npos if npos is not None else pos + 1, pos + 1)
        if changed:
            path.write_text(text, encoding='utf-8')
            converted += changed
    print('switch constructs converted:', converted)
    print('manual sites:', len(manual))
    for p, f in manual:
        print('  ', p, f)


if __name__ == '__main__':
    main()
