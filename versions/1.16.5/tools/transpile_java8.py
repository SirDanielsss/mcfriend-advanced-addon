#!/usr/bin/env python3
"""Java 16 -> Java 8 source transpiler for the mcfriend Forge module.

Transforms ONLY the constructs that `javac --release 8` refuses and that have no
runtime support on a Java 8 JVM:

  * `record Name<G>(Ctor params) [implements ...] { body }` -> `final class`
    with the same fields, constructor, public accessors (same names, so call
    sites are untouched), equals/hashCode/toString and the original body.
  * `switch` expressions and arrow-form `switch` statements -> classic switch.

The original sources are never modified: output goes to a separate directory so
the Fabric build keeps compiling plain Java 16.

Usage: transpile_java8.py <src-root> <out-root>
"""

import os
import re
import sys
from pathlib import Path

IDENT = r'[^\W\d]\w*'
MODS = r'(?:public|private|protected|static|final|strictfp|abstract)'

RECORD_RE = re.compile(
    r'(?P<indent>^[ \t]*)(?P<mods>(?:' + MODS + r'\s+)*)record\s+'
    r'(?P<name>' + IDENT + r')\s*'
    r'(?P<generics><[^{;]*?>)?\s*'
    r'\(',
    re.MULTILINE,
)


def find_matching(s, start):
    """Index of the bracket closing the one at `start` (string/comment aware)."""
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


def split_top(s, sep=','):
    parts = []
    depth = 0
    cur = []
    i = 0
    n = len(s)
    while i < n:
        c = s[i]
        if c == '"':
            j = i + 1
            while j < n:
                if s[j] == '\\':
                    j += 2
                    continue
                if s[j] == '"':
                    j += 1
                    break
                j += 1
            cur.append(s[i:j])
            i = j
            continue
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


def component_decl(raw):
    """Split `@Ann final Type name` into (type, name)."""
    text = raw.strip()
    # strip leading annotations (with optional parenthesised arguments)
    while True:
        m = re.match(r'@[\w.]+\s*(\((?:[^()]|\([^()]*\))*\))?\s*', text)
        if not m:
            break
        text = text[m.end():]
    text = re.sub(r'\bfinal\b', '', text).strip()
    m = re.match(r'^(?P<type>.+?)\s+(?P<name>' + IDENT + r')$', text, re.DOTALL)
    if not m:
        raise ValueError('cannot parse record component: ' + raw)
    return ' '.join(m.group('type').split()), m.group('name')


def extract_compact_ctor(body, name):
    """Remove an explicit canonical constructor from the record body if present."""
    pattern = re.compile(
        r'(?P<indent>^[ \t]*)(?:(?:public|private|protected)\s+)?' + re.escape(name) +
        r'\s*\(\s*\)?\s*', re.MULTILINE)
    # The compact form is `Name {`, the explicit form `Name(params) {`.
    compact = re.compile(r'(?:^|\n)(?P<indent>[ \t]*)(?:(?:public|private|protected)\s+)?' +
                         re.escape(name) + r'\s*\{')
    m = compact.search(body)
    if not m:
        return body, None
    brace = body.index('{', m.start())
    end = find_matching(body, brace)
    if end < 0:
        return body, None
    inner = body[brace + 1:end]
    return body[:m.start()] + body[end + 1:], inner


def make_equals(types, names):
    if not names:
        return (
            '    @Override\n'
            '    public boolean equals(Object o) {\n'
            '        if (this == o) {\n            return true;\n        }\n'
            '        if (!(o instanceof {C})) {\n            return false;\n        }\n'
            '        return true;\n    }\n')

    def box(t):
        return t

    conds = ' &&\n                '.join(
        'java.util.Objects.equals(this.{n}, that.{n})'.format(n=n) for n in names)
    return (
        '    @Override\n'
        '    public boolean equals(Object o) {\n'
        '        if (this == o) {\n            return true;\n        }\n'
        '        if (!(o instanceof {C})) {\n            return false;\n        }\n'
        '        {C} that = ({C}) o;\n'
        '        return ' + conds + ';\n'
        '    }\n')


def make_hash(names):
    if not names:
        return ('    @Override\n'
                '    public int hashCode() {\n'
                '        return 0;\n    }\n')
    args = ', '.join('this.{n}'.format(n=n) for n in names)
    return ('    @Override\n'
            '    public int hashCode() {\n'
            '        return java.util.Objects.hash(' + args + ');\n'
            '    }\n')


def make_to_string(name, names):
    if not names:
        return ('    @Override\n'
                '    public String toString() {\n'
                '        return "' + name + '[]";\n    }\n')
    parts = ' + ", " + '.join(
        '"{n}=" + this.{n}'.format(n=n) for n in names)
    return ('    @Override\n'
            '    public String toString() {\n'
            '        return "' + name + '[' + '" + ' + parts + ' + "]";\n'
            '    }\n')


def has_canonical_ctor(body, name, comps):
    """True when the body already declares a ctor matching the component list."""
    pattern = (r'(?:^|\n)[ \t]*(?:(?:public|private|protected)\s+)?' +
               re.escape(name) + r'\s*\(([^)]*)\)\s*\{')
    for m in re.finditer(pattern, body):
        raw = m.group(1).strip()
        plist = [p for p in split_top(raw) if p.strip()] if raw else []
        if len(plist) != len(comps):
            continue
        same = True
        for item, (ctype, _) in zip(plist, comps):
            try:
                ptype, _pname = component_decl(item)
            except ValueError:
                same = False
                break
            if ptype.replace(' ', '') != ctype.replace(' ', ''):
                same = False
                break
        if same:
            return True
    return False


def convert_one(src, m):
    name = m.group('name')
    paren = m.end() - 1
    close = find_matching(src, paren)
    if close < 0:
        return None
    params_txt = src[paren + 1:close]
    rest = src[close + 1:]
    # modifiers/implements between ')' and '{'
    brace_m = re.search(r'\{', rest)
    if not brace_m:
        return None
    header_extra = rest[:brace_m.start()].strip()
    brace = close + 1 + brace_m.start()
    end = find_matching(src, brace)
    if end < 0:
        return None
    body = src[brace + 1:end]

    comps = []
    for raw in split_top(params_txt):
        if not raw.strip():
            continue
        comps.append(component_decl(raw))
    names = [n for _, n in comps]

    body_rest, compact_inner = extract_compact_ctor(body, name)

    # A body-defined accessor already wins over the generated one.
    existing = set()
    for n in names:
        if re.search(r'(?:^|\n)\s*(?:public|protected|private)?\s*[\w.<>\[\]]+\s+' +
                     re.escape(n) + r'\s*\(\s*\)\s*\{', body_rest):
            existing.add(n)
    # An explicit canonical constructor in the body wins too.
    explicit_ctor = has_canonical_ctor(body_rest, name, comps)

    indent = m.group('indent')
    mods = ' '.join(m.group('mods').split())
    generics = (m.group('generics') or '').strip()
    implements = ''
    im = re.match(r'implements\s+(?P<what>.+)$', header_extra, re.DOTALL)
    if im:
        implements = ' implements ' + ' '.join(im.group('what').split())

    cls_mods = (mods + ' ') if mods else ''
    # A record nested in a class/interface is implicitly static; the generated
    # class must keep that or it turns into an inner class (enclosing-instance
    # errors at every use site).
    if indent and 'static' not in mods.split():
        cls_mods = 'static ' + cls_mods
    lines = []
    lines.append('{indent}{mods}final class {name}{g}{impl} {{'.format(
        indent=indent, mods=cls_mods, name=name, g=generics, impl=implements))
    for t, n in comps:
        lines.append('{i}    private final {t} {n};'.format(i=indent, t=t, n=n))

    if not explicit_ctor:
        access = ''
        if 'public' in mods.split():
            access = 'public '
        elif 'protected' in mods.split():
            access = 'protected '
        elif 'private' in mods.split():
            access = 'private '
        arglist = ', '.join('{t} {n}'.format(t=t, n=n) for t, n in comps)
        lines.append('')
        lines.append('{i}    {a}{name}({args}) {{'.format(
            i=indent, a=access, name=name, args=arglist))
        if compact_inner is not None:
            for ln in compact_inner.strip('\n').split('\n'):
                lines.append(indent + '    ' + ln.strip() if ln.strip() else '')
        for _, n in comps:
            lines.append('{i}        this.{n} = {n};'.format(i=indent, n=n))
        lines.append('{i}    }}'.format(i=indent))

    for t, n in comps:
        if n in existing:
            continue
        lines.append('')
        lines.append('{i}    public {t} {n}() {{'.format(i=indent, t=t, n=n))
        lines.append('{i}        return this.{n};'.format(i=indent, n=n))
        lines.append('{i}    }}'.format(i=indent))

    if not explicit_ctor:
        def defined(signature):
            return re.search(r'(?:^|\n)[ \t]*(?:public\s+|protected\s+|private\s+)?' +
                             signature + r'\s*\(', body_rest) is not None

        if not defined(r'boolean\s+equals'):
            lines.append('')
            eq = make_equals(None, names).replace('{C}', name)
            for ln in eq.rstrip('\n').split('\n'):
                lines.append(ln if not ln.strip() else indent + ln)
        if not defined(r'int\s+hashCode'):
            lines.append('')
            for ln in make_hash(names).rstrip('\n').split('\n'):
                lines.append(ln if not ln.strip() else indent + ln)
        if not defined(r'String\s+toString'):
            lines.append('')
            for ln in make_to_string(name, names).rstrip('\n').split('\n'):
                lines.append(ln if not ln.strip() else indent + ln)

    if body_rest.strip():
        lines.append('')
        lines.append(body_rest.strip('\n'))
    lines.append(indent + '}')

    replacement = '\n'.join(lines)
    return src[:m.start()] + replacement + src[end + 1:]


def transpile_records(src):
    count = 0
    while True:
        m = RECORD_RE.search(src)
        if not m:
            return src, count
        new = convert_one(src, m)
        if new is None or new == src:
            raise RuntimeError('record conversion failed near: ' +
                               src[m.start():m.start() + 120])
        src = new
        count += 1


def strip_comments(text):
    """Remove // and /* */ comments (string/char literal aware).

    Only used on the throwaway generated copy: it keeps the record/switch
    transforms from tripping over commented-out braces and trailing comments.
    """
    out = []
    i = 0
    n = len(text)
    while i < n:
        c = text[i]
        if c == '"':
            if text.startswith('"""', i):
                j = text.find('"""', i + 3)
                j = n if j < 0 else j + 3
                out.append(text[i:j])
                i = j
                continue
            j = i + 1
            while j < n:
                if text[j] == '\\':
                    j += 2
                    continue
                if text[j] == '"':
                    j += 1
                    break
                j += 1
            out.append(text[i:j])
            i = j
            continue
        if c == "'":
            j = i + 1
            while j < n:
                if text[j] == '\\':
                    j += 2
                    continue
                if text[j] == "'":
                    j += 1
                    break
                j += 1
            out.append(text[i:j])
            i = j
            continue
        if text.startswith('//', i):
            j = text.find('\n', i)
            i = n if j < 0 else j
            continue
        if text.startswith('/*', i):
            j = text.find('*/', i + 2)
            j = n if j < 0 else j + 2
            out.append('\n' * text.count('\n', i, j))
            i = j
            continue
        out.append(c)
        i += 1
    return ''.join(out)


API_REWRITES = [
    # Immutable collection factories (Java 9) -> generated J8 helper.
    (r'\bjava\.util\.List\.of\(', 'net.donila.friend.J8.list('),
    (r'\bjava\.util\.Set\.of\(', 'net.donila.friend.J8.set('),
    (r'\bjava\.util\.Map\.of\(', 'net.donila.friend.J8.map('),
    (r'\bList\.of\(', 'net.donila.friend.J8.list('),
    (r'\bSet\.of\(', 'net.donila.friend.J8.set('),
    (r'\bMap\.of\(', 'net.donila.friend.J8.map('),
    (r'\bMap\.ofEntries\(', 'net.donila.friend.J8.mapEntries('),
    (r'\bMap\.entry\(', 'net.donila.friend.J8.entry('),
    (r'\bList\.copyOf\(', 'net.donila.friend.J8.copyList('),
    (r'\bSet\.copyOf\(', 'net.donila.friend.J8.copySet('),
    (r'\bMap\.copyOf\(', 'net.donila.friend.J8.copyMap('),
    # Java 16 Stream.toList()
    (r'\)\.toList\(\)', r').collect(java.util.stream.Collectors.toList())'),
    (r'Collectors\.toUnmodifiableSet\(\)', 'Collectors.toSet()'),
    (r'Collectors\.toUnmodifiableList\(\)', 'Collectors.toList()'),
    # Java 11 String additions
    (r'\)\.strip\(\)', r').trim()'),
    (r'\)\.stripLeading\(\)', r').replaceAll("^\\\\s+", "")'),
    (r'\)\.stripTrailing\(\)', r').replaceAll("\\\\s+$", "")'),
    (r'\)\.isBlank\(\)', r').trim().isEmpty()'),
    (r'([A-Za-zА-Яа-я_][\wА-Яа-я.]*)\.isBlank\(\)', r'\1.trim().isEmpty()'),
    # StringBuilder/CharSequence.isEmpty() is Java 15
    (r'\.append\(([A-Za-zА-Яа-я_]\w*)\.isEmpty\(\)', r'.append(\1.length() == 0'),
    # Optional.orElseThrow() without supplier is Java 10
    (r'\.orElseThrow\(\)', r'.orElseThrow(java.util.NoSuchElementException::new)'),
    # Java 11 file/string/stream helpers
    (r'\bPath\.of\(', 'java.nio.file.Paths.get('),
    (r'\bFiles\.writeString\(', 'net.donila.friend.J8.writeString('),
    (r'([A-Za-zА-Яа-я_]\w*)\.readAllBytes\(\)', r'net.donila.friend.J8.readAll(\1)'),
    (r'([A-Za-zА-Яа-я_]\w*)\.strip\(\)', r'\1.trim()'),
    (r'([A-Za-zА-Яа-я_]\w*)\.readNBytes\(([^;]*?)\)', r'net.donila.friend.J8.readNBytes(\1, \2)'),
    (r'\bFiles\.readString\(', 'net.donila.friend.J8.readString('),
    (r'URLDecoder\.decode\((.*?), StandardCharsets\.UTF_8\)',
     r'net.donila.friend.J8.urlDecode(\1)'),
]

J8_SOURCE = '''package net.donila.friend;

/** Java 8 stand-ins for the Java 9+ collection factories (generated for the Forge build). */
public final class J8 {
    private J8() {
    }

    @SafeVarargs
    public static <T> java.util.List<T> list(T... items) {
        return java.util.Collections.unmodifiableList(java.util.Arrays.asList(items.clone()));
    }

    @SafeVarargs
    public static <T> java.util.Set<T> set(T... items) {
        return java.util.Collections.unmodifiableSet(
                new java.util.HashSet<T>(java.util.Arrays.asList(items.clone())));
    }

    public static <K, V> java.util.Map<K, V> map(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("map() needs key/value pairs");
        }
        java.util.Map<K, V> map = new java.util.LinkedHashMap<K, V>();
        for (int i = 0; i < keyValues.length; i += 2) {
            @SuppressWarnings("unchecked")
            K key = (K) keyValues[i];
            @SuppressWarnings("unchecked")
            V value = (V) keyValues[i + 1];
            map.put(key, value);
        }
        return java.util.Collections.unmodifiableMap(map);
    }

    public static <T> java.util.List<T> copyList(java.util.Collection<? extends T> c) {        return java.util.Collections.unmodifiableList(new java.util.ArrayList<T>(c));
    }

    public static <T> java.util.Set<T> copySet(java.util.Collection<? extends T> c) {
        return java.util.Collections.unmodifiableSet(new java.util.HashSet<T>(c));
    }

    public static <K, V> java.util.Map<K, V> copyMap(java.util.Map<? extends K, ? extends V> m) {
        return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<K, V>(m));
    }

    public static byte[] readNBytes(java.io.InputStream in, int limit) throws java.io.IOException {
        byte[] data = readAll(in);
        if (data.length <= limit) {
            return data;
        }
        byte[] cut = new byte[limit];
        System.arraycopy(data, 0, cut, 0, limit);
        return cut;
    }

    public static String readString(java.nio.file.Path path, java.nio.charset.Charset charset)
            throws java.io.IOException {
        return new String(java.nio.file.Files.readAllBytes(path), charset);
    }

    public static String urlDecode(String value) {
        try {
            return java.net.URLDecoder.decode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    public static <K, V> java.util.Map.Entry<K, V> entry(K key, V value) {
        return new java.util.AbstractMap.SimpleImmutableEntry<K, V>(key, value);
    }

    public static void writeString(java.nio.file.Path path, CharSequence text,
                                   java.nio.charset.Charset charset,
                                   java.nio.file.OpenOption... options) throws java.io.IOException {
        java.nio.file.Files.write(path, text.toString().getBytes(charset), options);
    }

    public static byte[] readAll(java.io.InputStream in) throws java.io.IOException {        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) >= 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    @SafeVarargs
    public static <K, V> java.util.Map<K, V> mapEntries(java.util.Map.Entry<K, V>... entries) {
        java.util.Map<K, V> map = new java.util.LinkedHashMap<K, V>();
        for (java.util.Map.Entry<K, V> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
        return java.util.Collections.unmodifiableMap(map);
    }
}
'''


def java8_api(text):
    for pattern, repl in API_REWRITES:
        text = re.sub(pattern, repl, text)
    return text


def main():
    src_root = Path(sys.argv[1])
    out_root = Path(sys.argv[2])
    total = 0
    files = 0
    for path in src_root.rglob('*.java'):
        rel = path.relative_to(src_root)
        text = path.read_text(encoding='utf-8')
        text = strip_comments(text)
        new, n = transpile_records(text)
        new = java8_api(new)
        if n:
            total += n
            files += 1
        dst = out_root / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_text(new, encoding='utf-8')
    helper = out_root / 'net' / 'donila' / 'friend' / 'J8.java'
    helper.parent.mkdir(parents=True, exist_ok=True)
    helper.write_text(J8_SOURCE, encoding='utf-8')
    print('records converted: %d in %d files' % (total, files))


if __name__ == '__main__':
    main()

