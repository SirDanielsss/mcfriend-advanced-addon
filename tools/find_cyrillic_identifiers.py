#!/usr/bin/env python3
"""Найти кириллические идентификаторы Java.

Сканирует .java в четырёх целях: common/, loaders/ (обёртки 1.21.1),
versions/forge-1.20.1 и versions/1.16.5. Строковые литералы, символы
и комментарии пропускаются: русский текст там остаётся.

Код возврата 0, если не осталось ни кириллических идентификаторов, ни кириллических
имён файлов и каталогов. Иначе 1.
Так последующие PR переименования (#25, #26, #27) проверяют, что ничего
не осталось. В CI шаг подключён, но выключен, пока эти PR не влиты
(см. .github/workflows/ci.yml и docs/NAMING.md).

Запуск из любой папки:

    python3 tools/find_cyrillic_identifiers.py
    python3 tools/find_cyrillic_identifiers.py --json
    python3 tools/find_cyrillic_identifiers.py --list
    python3 tools/find_cyrillic_identifiers.py --stable-json
    python3 tools/find_cyrillic_identifiers.py --self-test
"""

from __future__ import annotations

import argparse
import json
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

# Четыре цели, между которыми одно русское имя переводится одинаково.
TARGETS = (
    ("common", (ROOT / "common",)),
    ("loaders", (ROOT / "loaders",)),
    ("forge-1.20.1", (ROOT / "versions" / "forge-1.20.1",)),
    ("1.16.5", (ROOT / "versions" / "1.16.5",)),
)

SKIP_DIRS = {"build", "run", ".gradle", "bin", "out", ".git"}

KEYWORDS = frozenset(
    """
    abstract assert boolean break byte case catch char class const continue
    default do double else enum extends final finally float for goto if
    implements import instanceof int interface long native new package
    private protected public return short static strictfp super switch
    synchronized this throw throws transient try void volatile while
    var yield record sealed permits true false null
    _.
    """.split()
)

MODIFIERS = frozenset(
    """
    public protected private static final abstract native synchronized
    transient volatile strictfp default sealed transitive
    """.split()
)

TYPE_WORDS = frozenset({"class", "interface", "enum", "record"})
PRIMITIVES = frozenset({"boolean", "byte", "short", "int", "long", "char", "float", "double", "void"})

# Методы CompoundTag / NbtCompound. put/get/contains слишком общие:
# их строковый аргумент берём только вместе с признаком ключа сохранения.
NBT_METHODS = frozenset(
    """
    putBoolean putInt putLong putString putUUID putUuid putDouble putFloat
    putShort putByte putCompound putByteArray putIntArray putLongArray
    getBoolean getInt getLong getString getUUID getUuid hasUUID hasUuid
    containsUuid getDouble getFloat getShort getByte getCompound
    getByteArray getIntArray getLongArray getList
    putShort putByte
    """.split()
)
NBT_AMBIGUOUS = frozenset({"put", "get", "contains", "remove"})

OPEN_TO_CLOSE = {"(": ")", "{": "}", "[": "]"}
CLOSES = frozenset({")", "}", "]"})


def has_cyrillic(text: str) -> bool:
    for ch in text:
        code = ord(ch)
        if (
            0x0400 <= code <= 0x04FF
            or 0x0500 <= code <= 0x052F
            or 0x2DE0 <= code <= 0x2DFF
            or 0xA640 <= code <= 0xA69F
        ):
            return True
    return False


def is_ident_start(ch: str) -> bool:
    return ch.isalpha() or ch in "_$"


def is_ident_part(ch: str) -> bool:
    return ch.isalnum() or ch in "_$"


class Tok:
    __slots__ = ("kind", "value", "line", "literal")

    def __init__(self, kind: str, value: str, line: int, literal: str | None = None) -> None:
        self.kind = kind
        self.value = value
        self.line = line
        # У строковых токенов value пустой: содержимое не должно совпасть с «{», «}», «class».
        self.literal = value if literal is None else literal

    def __repr__(self) -> str:
        return f"{self.kind}:{self.value}@{self.line}"


def lex(text: str) -> list[Tok]:
    """Лексер Java. Комментарии выкидываются, литералы становятся одним токеном."""
    tokens: list[Tok] = []
    i = 0
    n = len(text)
    line = 1
    while i < n:
        ch = text[i]
        if ch == "\n":
            line += 1
            i += 1
            continue
        if ch in " \t\r\f":
            i += 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "/":
            i += 2
            while i < n and text[i] != "\n":
                i += 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "*":
            i += 2
            while i + 1 < n and not (text[i] == "*" and text[i + 1] == "/"):
                if text[i] == "\n":
                    line += 1
                i += 1
            i = min(n, i + 2)
            continue
        if ch == '"':
            if text.startswith('"""', i):
                i += 3
                buf = []
                while i + 2 < n and not text.startswith('"""', i):
                    if text[i] == "\\" and i + 1 < n:
                        if text[i + 1] == "\n":
                            line += 1
                        buf.append(text[i + 1])
                        i += 2
                        continue
                    if text[i] == "\n":
                        line += 1
                        buf.append("\n")
                    else:
                        buf.append(text[i])
                    i += 1
                i = min(n, i + 3)
                tokens.append(Tok("str", "", line, literal="".join(buf)))
            else:
                i += 1
                buf = []
                while i < n and text[i] != '"':
                    if text[i] == "\n":
                        line += 1
                        break
                    if text[i] == "\\" and i + 1 < n:
                        buf.append(text[i + 1])
                        i += 2
                        continue
                    buf.append(text[i])
                    i += 1
                else:
                    i += 1
                tokens.append(Tok("str", "", line, literal="".join(buf)))
            continue
        if ch == "'":
            i += 1
            while i < n and text[i] != "'":
                if text[i] == "\n":
                    line += 1
                    break
                if text[i] == "\\" and i + 1 < n:
                    i += 2
                    continue
                i += 1
            i = min(n, i + 1)
            tokens.append(Tok("char", "", line))
            continue
        if is_ident_start(ch):
            j = i + 1
            while j < n and is_ident_part(text[j]):
                j += 1
            word = text[i:j]
            if word == "non" and text.startswith("-sealed", j) and (j + 7 == n or not is_ident_part(text[j + 7])):
                tokens.append(Tok("kw", "non-sealed", line))
                i = j + 7
                continue
            kind = "kw" if word in KEYWORDS else "ident"
            tokens.append(Tok(kind, word, line))
            i = j
            continue
        if ch == "-" and i + 1 < n and text[i + 1] == ">":
            tokens.append(Tok("op", "->", line))
            i += 2
            continue
        two = text[i : i + 2]
        if two in {"::", "==", "!=", "<=", ">=", "&&", "||", "++", "--", "+=", "-=", "*=", "/=", "&=", "|=", "^="}:
            tokens.append(Tok("op", two, line))
            i += 2
            continue
        if ch in "(){}[]<>.,;?:@=~!&|^+-*/%":
            tokens.append(Tok("sym", ch, line))
            i += 1
            continue
        if ch.isdigit() or (ch == "." and i + 1 < n and text[i + 1].isdigit()):
            j = i + 1
            while j < n and (text[j].isalnum() or text[j] in "._"):
                j += 1
            tokens.append(Tok("num", text[i:j], line))
            i = j
            continue
        tokens.append(Tok("other", ch, line))
        i += 1
    tokens.append(Tok("eof", "eof", line))
    return tokens


class Parser:
    """Объявления типов, полей, методов и констант enum.

    Тела методов обходятся, чтобы не пропустить локальный и анонимный класс.
    Разбор выражений не требуется: скобки считаются, а class/new узнаются по виду.
    """

    def __init__(self, tokens: list[Tok], path: str) -> None:
        self.ts = tokens
        self.n = len(tokens)
        self.i = 0
        self.path = path
        self.decls: list[tuple[str, str, int, str]] = []
        self.errors: list[str] = []
        self.steps = 0
        self.owners: list[str] = []

    def owner(self) -> str:
        return ".".join(self.owners)

    def note(self, kind: str, name: str, line: int) -> None:
        self.decls.append((kind, name, line, self.owner()))

    def bump(self) -> None:
        self.steps += 1
        if self.steps > 5_000_000:
            token = self.tok()
            raise RuntimeError(f"разбор зациклился: {self.path}:{token.line} {token.value!r}")

    def tok(self) -> Tok:
        return self.ts[self.i]

    def peek(self, k: int = 0) -> Tok:
        j = self.i + k
        if j >= self.n:
            return self.ts[-1]
        return self.ts[j]

    def adv(self) -> None:
        self.bump()
        if self.i < self.n - 1:
            self.i += 1

    def error(self, message: str) -> None:
        self.errors.append(f"{self.path}:{self.tok().line}: {message}")

    def skip_pairs_from(self, start: int) -> int | None:
        stack: list[str] = []
        j = start
        while j < self.n:
            value = self.ts[j].value
            if value in OPEN_TO_CLOSE:
                stack.append(OPEN_TO_CLOSE[value])
            elif value in CLOSES:
                if not stack or value != stack[-1]:
                    return None
                stack.pop()
                if not stack:
                    return j + 1
            j += 1
        return None

    def skip_angles_from(self, start: int) -> int | None:
        if self.ts[start].value != "<":
            return None
        depth = 0
        j = start
        while j < self.n:
            value = self.ts[j].value
            if value == "<":
                depth += 1
            elif value == ">":
                depth -= 1
                if depth == 0:
                    return j + 1
            elif value in "{;":
                return None
            j += 1
        return None

    def anonymous_body_at(self, new_at: int) -> int | None:
        """Индекс «{» тела анонимного класса, если new — это анонимный класс."""
        j = new_at + 1
        if j >= self.n or self.ts[j].value in PRIMITIVES or self.ts[j].kind != "ident":
            return None
        j += 1
        while j + 1 < self.n and self.ts[j].value == "." and self.ts[j + 1].kind == "ident":
            j += 2
        if j < self.n and self.ts[j].value == "<":
            nxt = self.skip_angles_from(j)
            if nxt is None:
                return None
            j = nxt
        if j >= self.n or self.ts[j].value == "[":
            return None
        if self.ts[j].value != "(":
            return None
        after = self.skip_pairs_from(j)
        if after is None:
            return None
        if after < self.n and self.ts[after].value == "{":
            return after
        return None

    def skip_annotation(self) -> None:
        if self.tok().value != "@":
            return
        self.adv()
        if self.tok().kind != "ident":
            return
        self.adv()
        while self.tok().value == ".":
            self.adv()
            if self.tok().kind == "ident":
                self.adv()
        if self.tok().value == "(":
            end = self.skip_pairs_from(self.i)
            if end is None:
                self.error("не закрыта скобка аннотации")
                self.adv()
                return
            self.i = end

    def skip_modifiers_and_annotations(self) -> None:
        while True:
            token = self.tok()
            if token.value == "@":
                self.skip_annotation()
                continue
            if token.value in MODIFIERS or token.value == "non-sealed":
                self.adv()
                continue
            break

    def parse_file(self) -> None:
        self.skip_modifiers_and_annotations()
        if self.tok().value == "package":
            self.adv()
            while self.tok().kind == "ident" or self.tok().value == ".":
                if self.tok().kind == "ident" and has_cyrillic(self.tok().value):
                    self.note("package", self.tok().value, self.tok().line)
                self.adv()
            if self.tok().value == ";":
                self.adv()
        while self.tok().kind != "eof":
            if self.tok().value == ";":
                self.adv()
                continue
            if self.tok().value == "import":
                while self.tok().value not in {";", "eof"}:
                    self.adv()
                if self.tok().value == ";":
                    self.adv()
                continue
            before = self.i
            self.parse_member("")
            if self.i == before:
                self.error(f"разбор застрял на {self.tok().value!r}")
                self.adv()

    def parse_member(self, class_name: str) -> None:
        if self.tok().value == ";":
            self.adv()
            return
        if self.tok().value == "{":
            self.scan_block()
            return
        if self.tok().value == "static" and self.peek(1).value == "{":
            self.adv()
            self.scan_block()
            return
        self.skip_modifiers_and_annotations()
        if self.tok().value in TYPE_WORDS or (self.tok().value == "@" and self.peek(1).value == "interface"):
            self.parse_type()
            return
        if self.tok().value in {"}", "eof"}:
            return
        self.parse_field_or_method(class_name)

    def parse_type(self) -> None:
        if self.tok().value == "@" and self.peek(1).value == "interface":
            self.adv()
        if self.tok().value not in TYPE_WORDS:
            self.error(f"ожидался тип, а встретилось {self.tok().value!r}")
            self.adv()
            return
        kind = self.tok().value
        self.adv()
        name = self.tok()
        if name.kind not in {"ident", "kw"}:
            self.error("у типа нет имени")
            return
        self.note("type", name.value, name.line)
        self.owners.append(name.value)
        try:
            self.adv()
            if self.tok().value == "<":
                nxt = self.skip_angles_from(self.i)
                if nxt is None:
                    self.error("не закрыты параметры типа")
                else:
                    self.i = nxt
            if kind == "record":
                while self.tok().value not in {"(", "{", "eof"}:
                    self.adv()
                if self.tok().value == "(":
                    self.parse_record_components()
                while self.tok().value not in {"{", "eof"}:
                    self.adv()
                if self.tok().value == "{":
                    self.parse_class_body(name.value)
                return
            while self.tok().value not in {"{", "eof"}:
                if self.tok().value == "<":
                    nxt = self.skip_angles_from(self.i)
                    if nxt is None:
                        self.adv()
                    else:
                        self.i = nxt
                else:
                    self.adv()
            if self.tok().value != "{":
                return
            if kind == "enum":
                self.parse_enum_body(name.value)
            else:
                self.parse_class_body(name.value)
        finally:
            self.owners.pop()

    def parse_record_components(self) -> None:
        end = self.skip_pairs_from(self.i)
        if end is None:
            self.error("не закрыт заголовок record")
            self.adv()
            return
        # Имя компонента — последний идентификатор куска между запятыми
        # на нулевой глубине углов и круглых скобок (кроме внешней).
        paren = 0
        angle = 0
        brack = 0
        last: Tok | None = None
        j = self.i
        while j < end:
            token = self.ts[j]
            if token.value == "(":
                paren += 1
            elif token.value == ")":
                paren -= 1
                if paren == 0 and angle == 0 and brack == 0 and last is not None and has_cyrillic(last.value):
                    self.note("field", last.value, last.line)
                    last = None
            elif token.value == "<":
                angle += 1
            elif token.value == ">" and angle > 0:
                angle -= 1
            elif token.value == "[":
                brack += 1
            elif token.value == "]" and brack > 0:
                brack -= 1
            elif token.value == "@" and paren == 1 and angle == 0:
                j += 1
                while j < end and self.ts[j].kind == "ident":
                    j += 1
                    if j < end and self.ts[j].value == ".":
                        j += 1
                        continue
                    break
                if j < end and self.ts[j].value == "(":
                    closed = self.skip_pairs_from(j)
                    j = closed if closed is not None else j + 1
                continue
            elif paren == 1 and angle == 0 and brack == 0 and token.kind == "ident":
                last = token
            elif paren == 1 and angle == 0 and brack == 0 and token.value in {",", ")"}:
                if last is not None and has_cyrillic(last.value):
                    self.note("field", last.value, last.line)
                last = None
            j += 1
        self.i = end

    def parse_enum_body(self, class_name: str) -> None:
        self.adv()  # {
        if self.tok().value == "}":
            self.adv()
            return
        while self.tok().value not in {";", "}", "eof"}:
            self.skip_modifiers_and_annotations()
            if self.tok().kind != "ident":
                self.error(f"константа enum: {self.tok().value!r}")
                if self.tok().value in {";", "}", "eof"}:
                    break
                self.adv()
                continue
            self.note("enum_constant", self.tok().value, self.tok().line)
            self.adv()
            if self.tok().value == "(":
                end = self.skip_pairs_from(self.i)
                if end is None:
                    self.error("не закрыт аргумент константы enum")
                    return
                self.i = end
            if self.tok().value == "{":
                self.parse_class_body(class_name)
            if self.tok().value == ",":
                self.adv()
        if self.tok().value == ";":
            self.adv()
            self.parse_body_innards(class_name)
        elif self.tok().value == "}":
            self.adv()

    def parse_class_body(self, class_name: str) -> None:
        if self.tok().value != "{":
            self.error("ожидалось тело класса")
            return
        self.adv()
        self.parse_body_innards(class_name)

    def parse_body_innards(self, class_name: str) -> None:
        while self.tok().value not in {"}", "eof"}:
            before = self.i
            self.parse_member(class_name)
            if self.i == before:
                self.error(f"член класса не разобран: {self.tok().value!r}")
                self.adv()
        if self.tok().value == "}":
            self.adv()

    def parse_field_or_method(self, class_name: str) -> None:
        paren = angle = brack = 0
        ident_before_paren: Tok | None = None
        saw_paren = False
        last: Tok | None = None
        declarators: list[Tok] = []
        while self.tok().kind != "eof":
            token = self.tok()
            if paren == 0 and angle == 0 and brack == 0 and token.value in {";", "{", "="}:
                break
            if token.value == "(":
                if paren == 0 and angle == 0 and brack == 0:
                    saw_paren = True
                    ident_before_paren = last
                paren += 1
            elif token.value == ")":
                paren = max(0, paren - 1)
            elif token.value == "<":
                angle += 1
            elif token.value == ">" and angle > 0:
                angle -= 1
            elif token.value == "[":
                brack += 1
            elif token.value == "]" and brack > 0:
                brack -= 1
            elif paren == 0 and angle == 0 and brack == 0 and token.value == ",":
                if last is not None:
                    declarators.append(last)
                last = None
            elif paren == 0 and angle == 0 and brack == 0 and token.kind == "ident":
                last = token
            self.adv()
        if saw_paren and ident_before_paren is not None and self.tok().value in {"{", ";", "eof"}:
            name = ident_before_paren.value
            if name != class_name and name not in {"if", "for", "while", "switch", "catch", "synchronized"}:
                self.note("method", name, ident_before_paren.line)
            if self.tok().value == "{":
                self.scan_block()
            elif self.tok().value == ";":
                self.adv()
            return
        if last is not None:
            declarators.append(last)
        for decl in declarators:
            if decl.value != class_name and decl.value not in PRIMITIVES:
                self.note("field", decl.value, decl.line)
        if self.tok().value == "=":
            self.adv()
            self.skip_initializer()
        elif self.tok().value == ";":
            self.adv()
        elif self.tok().value == "{":
            self.scan_block()

    def skip_initializer(self) -> None:
        paren = brace = brack = 0
        while self.tok().kind != "eof":
            token = self.tok()
            if paren == 0 and brace == 0 and brack == 0 and token.value in {";", ","}:
                if token.value == ";":
                    self.adv()
                return
            if token.value == "new":
                body = self.anonymous_body_at(self.i)
                if body is not None:
                    self.i = body
                    self.parse_class_body("<anon>")
                    continue
            if token.value in TYPE_WORDS and self._previous_value() != ".":
                self.parse_type()
                continue
            if token.value == "{":
                brace += 1
            elif token.value == "}":
                brace = max(0, brace - 1)
            elif token.value == "(":
                paren += 1
            elif token.value == ")":
                paren = max(0, paren - 1)
            elif token.value == "[":
                brack += 1
            elif token.value == "]":
                brack = max(0, brack - 1)
            self.adv()

    def _previous_value(self) -> str:
        if self.i == 0:
            return ""
        return self.ts[self.i - 1].value

    def scan_block(self) -> None:
        if self.tok().value != "{":
            self.error("ожидался блок")
            return
        self.adv()
        while self.tok().value not in {"}", "eof"}:
            before = self.i
            self.scan_one()
            if self.i == before:
                self.adv()
        if self.tok().value == "}":
            self.adv()

    def scan_one(self) -> None:
        token = self.tok()
        if token.value == "{":
            self.scan_block()
            return
        if token.value in TYPE_WORDS and self._previous_value() != ".":
            self.parse_type()
            return
        if token.value == "@" and self.peek(1).value == "interface":
            self.parse_type()
            return
        if token.value in MODIFIERS or token.value == "non-sealed":
            look = 1
            while self.peek(look).value in MODIFIERS or self.peek(look).value == "non-sealed":
                look += 1
            if self.peek(look).value == "@":
                self.adv()
                return
            if self.peek(look).value in TYPE_WORDS:
                self.skip_modifiers_and_annotations()
                self.parse_type()
                return
            self.adv()
            return
        if token.value == "new":
            body = self.anonymous_body_at(self.i)
            if body is not None:
                self.i = body
                self.parse_class_body("<anon>")
                return
        if token.value == "@":
            self.skip_annotation()
            return
        self.adv()


def java_files(root: Path) -> list[Path]:
    found: list[Path] = []
    if not root.exists():
        return found
    for path in root.rglob("*.java"):
        if any(part in SKIP_DIRS for part in path.parts):
            continue
        found.append(path)
    return found


def cyrillic_path_names() -> tuple[list[str], list[str]]:
    """Имена файлов и каталогов с кириллицей. Содержимое .java тут ни при чём:
    файл может называться по-русски и при этом не содержать идентификаторов.
    """
    files: set[str] = set()
    dirs: set[str] = set()
    for _target, roots in TARGETS:
        for root in roots:
            if not root.exists():
                continue
            for path in root.rglob("*"):
                if any(part in SKIP_DIRS for part in path.parts):
                    continue
                if not has_cyrillic(path.name):
                    continue
                if path.is_dir():
                    dirs.add(path.name)
                elif path.is_file():
                    files.add(path.name)
    return sorted(files), sorted(dirs)


def cyrillic_file_names() -> list[str]:
    files, _dirs = cyrillic_path_names()
    return files


def has_leftovers(data: dict) -> bool:
    return bool(data["occurrences"] or data["file_names"] or data.get("dir_names"))


def analyze() -> dict:
    per_target: dict[str, dict] = {}
    occurrences: dict[str, set[str]] = defaultdict(set)
    occurrence_count: dict[str, dict[str, int]] = defaultdict(lambda: defaultdict(int))
    declared: dict[str, set[str]] = defaultdict(set)
    declared_at: dict[str, set[str]] = defaultdict(set)
    packages: dict[str, set[str]] = defaultdict(set)
    errors: list[str] = []
    files_scanned = 0
    for target, roots in TARGETS:
        files = []
        for root in roots:
            files.extend(java_files(root))
        files_with = 0
        ident_count = 0
        for path in files:
            files_scanned += 1
            text = path.read_text(encoding="utf-8")
            tokens = lex(text)
            idents = [tok for tok in tokens if tok.kind == "ident" and has_cyrillic(tok.value)]
            if idents:
                files_with += 1
            ident_count += len(idents)
            for tok in idents:
                occurrences[tok.value].add(target)
                occurrence_count[tok.value][target] += 1
            parser = Parser(tokens, str(path.relative_to(ROOT)))
            parser.parse_file()
            errors.extend(parser.errors)
            package = _package_of(tokens)
            for kind, name, _line, _owner in parser.decls:
                if not has_cyrillic(name):
                    continue
                declared[name].add(kind)
                declared_at[name].add(target)
                if kind == "type" and package:
                    packages[name].add(package)
        per_target[target] = {
            "files": len(files),
            "files_with_identifiers": files_with,
            "identifier_occurrences": ident_count,
            "unique_spellings": len({tok for tok, targets in occurrences.items() if target in targets}),
        }
    # unique_spellings above is wrong because occurrences accumulates across targets.
    # Recompute from occurrence_count.
    for target, _roots in TARGETS:
        spellings = sum(1 for counts in occurrence_count.values() if target in counts)
        per_target[target]["unique_spellings"] = spellings
    files, dirs = cyrillic_path_names()
    return {
        "files_scanned": files_scanned,
        "targets": per_target,
        "occurrences": {name: sorted(targets) for name, targets in occurrences.items()},
        "occurrence_count": {name: dict(counts) for name, counts in occurrence_count.items()},
        "declared": {name: sorted(kinds) for name, kinds in declared.items()},
        "declared_at": {name: sorted(targets) for name, targets in declared_at.items()},
        "packages": {name: sorted(pkgs) for name, pkgs in packages.items()},
        "file_names": files,
        "dir_names": dirs,
        "errors": errors,
    }


def _package_of(tokens: list[Tok]) -> str:
    for index, token in enumerate(tokens):
        if token.kind == "eof":
            break
        if token.value == "package":
            parts: list[str] = []
            j = index + 1
            while j < len(tokens) and tokens[j].value != ";":
                if tokens[j].kind == "ident":
                    parts.append(tokens[j].value)
                j += 1
            return ".".join(parts)
        if token.value in TYPE_WORDS:
            break
    return ""


def stable_strings() -> dict:
    """Строки, которые нельзя менять вместе с идентификаторами: ключи сохранений,
    id пакетов и каналов, ключи конфигов и переводов, id ресурсов.
    """
    nbt: dict[str, set[str]] = defaultdict(set)
    saved: dict[str, set[str]] = defaultdict(set)
    resources: dict[str, set[str]] = defaultdict(set)
    translations: dict[str, set[str]] = defaultdict(set)
    config_files: dict[str, set[str]] = defaultdict(set)
    json_keys: dict[str, set[str]] = defaultdict(set)
    tags: dict[str, set[str]] = defaultdict(set)
    for target, roots in TARGETS:
        for root in roots:
            for path in java_files(root):
                rel = str(path.relative_to(ROOT))
                tokens = lex(path.read_text(encoding="utf-8"))
                _collect_stable(tokens, target, rel, nbt, saved, resources, translations, config_files, json_keys, tags)
    return {
        "nbt": _pack(nbt),
        "saved_data_and_tickets": _pack(saved),
        "scoreboard_tags": _pack(tags),
        "resources": _pack(resources),
        "translations": _pack(translations),
        "config_files": _pack(config_files),
        "json_keys": _pack(json_keys),
    }


def _pack(groups: dict[str, set[str]]) -> list[dict]:
    rows = []
    for key in sorted(groups):
        rows.append({"key": key, "targets": sorted(groups[key])})
    return rows


def _collect_stable(tokens, target, rel, nbt, saved, resources, translations, config_files, json_keys, tags) -> None:
    for index, token in enumerate(tokens):
        if token.kind != "ident":
            continue
        nxt = tokens[index + 1] if index + 1 < len(tokens) else None
        if nxt is None or nxt.value != "(":
            continue
        args = _arg_strings(tokens, index + 1)
        name = token.value
        if name in NBT_METHODS and args:
            nbt[args[0]].add(target)
        elif name in NBT_AMBIGUOUS and args and _looks_like_nbt_key(args[0], tokens, index):
            nbt[args[0]].add(target)
        elif name == "computeIfAbsent" and len(args) >= 1:
            # SavedData: последний строковый аргумент — id хранилища.
            # Обычный Map.computeIfAbsent тоже попадает сюда, отсекаем по виду ключа.
            key = args[-1]
            if key.startswith("mcfriend"):
                saved[key].add(target)
        elif name in {"id"} and _receiver_is(tokens, index, "McFriend") and args:
            resources["mcfriend:" + args[0]].add(target)
        elif name in {"fromNamespaceAndPath", "parse"} and args:
            if len(args) >= 2 and args[0] == "mcfriend":
                resources["mcfriend:" + args[1]].add(target)
            elif args[0].startswith("mcfriend:"):
                resources[args[0]].add(target)
        elif name in {"translatable", "keybind", "translatableEscape"} and args and _is_translation_key(args[0]):
            translations[args[0]].add(target)
        elif name == "KeyMapping" and args and _is_translation_key(args[0]):
            translations[args[0]].add(target)
        elif name in {"get", "getAsJsonArray", "getAsJsonObject"} and args and _cyrillic_or_asset_key(args[0]):
            if _json_call(tokens, index):
                json_keys[args[0]].add(target)
        elif name in {"addTag", "removeTag"} and args:
            tags[args[0]].add(target)
        elif name == "contains" and args and args[0].startswith("mcfriend"):
            tags[args[0]].add(target)
        elif name == "create" and args and args[0].startswith("mcfriend"):
            saved[args[0]].add(target)
    # Литералы ResourceLocation / Identifier и пути конфигов — отдельные конструкторы.
    for index, token in enumerate(tokens):
        if token.kind != "ident" or token.value not in {"ResourceLocation", "Identifier"}:
            continue
        if index + 1 < len(tokens) and tokens[index + 1].value == "(":
            args = _arg_strings(tokens, index + 1)
            if len(args) >= 2 and args[0] == "mcfriend":
                resources["mcfriend:" + args[1]].add(target)
            elif args and args[0].startswith("mcfriend:"):
                resources[args[0]].add(target)
    for index, token in enumerate(tokens):
        if token.kind == "ident" and token.value == "resolve" and index + 1 < len(tokens) and tokens[index + 1].value == "(":
            args = _arg_strings(tokens, index + 1)
            for arg in args:
                if arg in {"mcfriend.json", "borya-glow.json"}:
                    config_files[arg].add(target)


def _arg_strings(tokens: list[Tok], paren_at: int) -> list[str]:
    end = None
    stack: list[str] = []
    j = paren_at
    while j < len(tokens):
        value = tokens[j].value
        if value in OPEN_TO_CLOSE:
            stack.append(OPEN_TO_CLOSE[value])
        elif value in CLOSES:
            if not stack or value != stack[-1]:
                break
            stack.pop()
            if not stack:
                end = j
                break
        j += 1
    if end is None:
        return []
    strings: list[str] = []
    depth = 0
    for token in tokens[paren_at + 1 : end]:
        if token.kind == "sym" and token.value in "([{":
            depth += 1
        elif token.kind == "sym" and token.value in ")]}":
            depth = max(0, depth - 1)
        elif depth == 0 and token.kind == "str":
            strings.append(token.literal)
    return strings


def _receiver_is(tokens: list[Tok], ident_at: int, name: str) -> bool:
    return ident_at >= 2 and tokens[ident_at - 1].value == "." and tokens[ident_at - 2].value == name


def _looks_like_nbt_key(key: str, tokens: list[Tok], ident_at: int) -> bool:
    if key.startswith("mcfriend") or has_cyrillic(key):
        return True
    # Короткое ASCII-имя рядом с CompoundTag/NbtCompound в том же вызове не угадываем:
    # слишком много Map.put. Кириллица и префикс mcfriend покрывают ключи мода.
    return False


def _is_translation_key(key: str) -> bool:
    if " " in key or has_cyrillic(key):
        return False
    return "." in key or key.startswith("mcfriend")


def _cyrillic_or_asset_key(key: str) -> bool:
    return has_cyrillic(key) or key in {"fps", "x", "y", "w", "h", "кадров", "удар", "меч", "эффекты", "кадры", "под", "лица"}


def _json_call(tokens: list[Tok], ident_at: int) -> bool:
    # Вызов вида объект.get("ключ") — не Item.get и не Map.get с кириллическим ключом
    # словаря переводов. Оставляем ключи, в которых есть кириллица: ими читаются json ассетов.
    if ident_at >= 1 and tokens[ident_at - 1].value == ".":
        return True
    return False


def summary_text(data: dict) -> str:
    lines = [f"файлов .java: {data['files_scanned']}"]
    total = 0
    for target, _roots in TARGETS:
        info = data["targets"][target]
        total += info["identifier_occurrences"]
        lines.append(
            f"{target}: файлов {info['files']}, с идентификаторами {info['files_with_identifiers']}, "
            f"вхождений {info['identifier_occurrences']}, разных имён {info['unique_spellings']}"
        )
    lines.append(f"вхождений всего: {total}")
    lines.append(f"разных имён всего: {len(data['occurrences'])}")
    lines.append(f"кириллических имён файлов: {len(data['file_names'])}")
    for name in data["file_names"]:
        lines.append(f"  файл {name}")
    dirs = data.get("dir_names") or []
    lines.append(f"кириллических имён каталогов: {len(dirs)}")
    for name in dirs:
        lines.append(f"  каталог {name}")
    packages = [name for name, kinds in data["declared"].items() if "package" in kinds]
    lines.append(f"кириллических сегментов пакетов: {len(packages)}")
    types = [name for name, kinds in data["declared"].items() if "type" in kinds]
    lines.append(f"кириллических имён типов: {len(types)}")
    if data["errors"]:
        lines.append(f"ошибок разбора: {len(data['errors'])}")
        lines.extend(data["errors"][:30])
    return "\n".join(lines)


def self_test() -> int:
    samples = {
        "comment": """
            package net.donila.friend.talk;
            /** {@link ЯзыкИгрока} и строка "Боря" */
            public final class Язык {
                private static String код = "язык";
                public static void установить(String язык) {}
                public static String т(String русский) { return русский; }
                public static boolean английский(String код) { return false; }
            }
        """,
        "enum": """
            package a;
            class Outer {
                private enum Шаг { ГЛЯДИТ("глядит"), ПЯТИТСЯ("пятится"); final String словами; Шаг(String словами) { this.словами = словами; } }
            }
        """,
        "record": """
            package a;
            public record WheelShow(String вопрос, List<WheelShow.Ответ> ответы) {
                public record Ответ(String текст, String папка) {}
            }
        """,
        "anon": """
            package a;
            class Holder {
                Runnable r = new Runnable() { public void бежать() {} };
                void m() { Object o = new Object() { void внутри() {} }; }
                Class<?> c = Язык.class;
            }
        """,
        "lambda": """
            package a;
            class Diary {
                private Supplier<Обстановка> обстановка = () -> Обстановка.НЕ_ЗНАЕМ;
            }
        """,
        "string-brace": """
            package a;
            class Box {
                void read() {
                    String json = "}";
                    String word = "class";
                    send();
                }
                void edit() {}
                void send() {}
            }
        """,
    }
    expected = {
        "comment": {("type", "Язык"), ("field", "код"), ("method", "установить"), ("method", "т"), ("method", "английский")},
        "enum": {("type", "Шаг"), ("enum_constant", "ГЛЯДИТ"), ("enum_constant", "ПЯТИТСЯ"), ("field", "словами")},
        "record": {("field", "вопрос"), ("field", "ответы"), ("type", "Ответ"), ("field", "текст"), ("field", "папка")},
        "anon": {("method", "бежать"), ("method", "внутри")},
        "lambda": {("field", "обстановка")},
        "string-brace": set(),
    }
    failed = 0
    for name, source in samples.items():
        tokens = lex(source)
        parser = Parser(tokens, name)
        parser.parse_file()
        got = {(kind, ident) for kind, ident, _line, _owner in parser.decls if has_cyrillic(ident)}
        if name == "string-brace":
            methods = {ident for kind, ident, _line, _owner in parser.decls if kind == "method"}
            if methods != {"read", "edit", "send"} or parser.errors:
                print(f"FAIL string-brace methods={methods} errors={parser.errors}")
                failed += 1
            else:
                print("ok string-brace")
            continue
        # Локальные параметры в sample «comment» не объявления членов, их быть не должно.
        if "язык" in {ident for _kind, ident in got} or "русский" in {ident for _kind, ident in got}:
            print(f"FAIL {name}: параметр попал в объявления {got}")
            failed += 1
            continue
        missing = expected[name] - got
        extra_types = {item for item in got if item[0] == "type"} - {item for item in expected[name] if item[0] == "type"}
        if missing or extra_types or parser.errors:
            print(f"FAIL {name}: missing={missing} extra_types={extra_types} errors={parser.errors} got={got}")
            failed += 1
        else:
            print(f"ok {name}")
        # Строка и комментарий не дают идентификаторов.
        if name == "comment":
            idents = {tok.value for tok in tokens if tok.kind == "ident" and has_cyrillic(tok.value)}
            if "ЯзыкИгрока" in idents or "Боря" in idents:
                print(f"FAIL comment leaked string/comment: {idents}")
                failed += 1
    if not has_leftovers({"occurrences": {}, "file_names": ["Язык.java"]}):
        print("FAIL filename-only leftover was ignored")
        failed += 1
    elif has_leftovers({"occurrences": {}, "file_names": [], "dir_names": []}):
        print("FAIL empty tree reported leftovers")
        failed += 1
    elif not has_leftovers({"occurrences": {}, "file_names": [], "dir_names": ["разговор"]}):
        print("FAIL cyrillic directory was ignored")
        failed += 1
    else:
        print("ok filename-only")
    return failed


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description="Найти кириллические идентификаторы Java")
    parser.add_argument("--json", action="store_true", help="полный разбор объявлений в JSON")
    parser.add_argument("--list", action="store_true", help="печать каждого имени и целей")
    parser.add_argument("--stable-json", action="store_true", help="ключи сохранений, ресурсов, переводов и конфигов")
    parser.add_argument("--self-test", action="store_true", help="проверить лексер и разбор на образцах")
    args = parser.parse_args(argv)
    if args.self_test:
        return 1 if self_test() else 0
    if args.stable_json:
        json.dump(stable_strings(), sys.stdout, ensure_ascii=False, indent=2)
        sys.stdout.write("\n")
        return 0
    data = analyze()
    if args.json:
        json.dump(data, sys.stdout, ensure_ascii=False, indent=2)
        sys.stdout.write("\n")
    elif args.list:
        print(summary_text(data))
        for name in sorted(data["occurrences"]):
            kinds = ",".join(data["declared"].get(name, ["use"]))
            targets = ",".join(data["occurrences"][name])
            print(f"{name}\t{kinds}\t{targets}")
    else:
        print(summary_text(data))
    if data["errors"] and args.json:
        return 2
    return 1 if has_leftovers(data) else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
