#!/usr/bin/env python3
"""Проверка переводов мода «Боря» (common/, 1.21.1, и свои файлы версий).

Исходный язык — русский: ключи словарей и реплики lines/*.md. Переводы лежат рядом по коду языка
мода (en, fr, pt, de, zh, ja…): lang/ui_<код>.json, lines_<код>/*.md и lang/<локаль>.json
(en_us, fr_fr, pt_br…). Язык считается найденным, если есть хотя бы один его файл.

Что проверяет:
  1. lang/<локаль>.json (ключи Minecraft: предметы, сущности, клавиши): валидный JSON, ни одного пустого
     значения. en_us.json и ru_ru.json — одинаковые наборы ключей (иначе ошибка), и каждый ключ, который код
     передаёт в Component.translatable(...) или KeyMapping(...), есть в en_us.json. У остальных локалей
     недостающие и лишние по сравнению с ru_ru ключи — предупреждение.
  2. lang/ui_<код>.json (строки интерфейса из кода): валидный JSON, значения не пустые, плейсхолдеры
     (%s, %d, %.1f) совпадают с ключом. Ключ, которого нет в коде как строки-литерала, — предупреждение
     («мёртвый перевод»). Для языков кроме en: строка из ui_en.json без перевода — предупреждение
     (покажется английская).
  3. В русском наборе с репликами должно быть не меньше трёх вариантов. Для lines_<код>/*.md:
     у каждого файла есть русский двойник в lines/, совпадают число пронумерованных реплик,
     метки в квадратных скобках и метки подстановки ({где} → {where}) у каждой реплики, а также служебные
     строки («взгляд …», «голос …»). Русский файл без перевода — предупреждение (покажется английский или
     русский). Папка lines_<код> для языка, которого нет в Language.LANGUAGES, — ошибка: сервер её не прочитает.
  4. versions/*/common: свои lines/, lines_<код>/, lang/ версии (перекрывают общие из common/, #70) —
     валидный JSON, у lines_<код> есть русский двойник; точная копия общего файла — предупреждение.

Запуск из корня репозитория:
  python3 tools/check_lang.py             все языки
  python3 tools/check_lang.py --lang fr   только французский (и общие проверки ru/en, на которые он опирается)
Код возврата 1, если есть ошибки; предупреждения его не меняют.
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
COMMON = ROOT / "common" / "src" / "main"
PORTS = sorted((ROOT / "versions").glob("*/common/src/main"))
RES = COMMON / "resources" / "assets" / "mcfriend"
LANG = RES / "lang"
SOURCE, FALLBACK = "ru", "en"
errors, warnings = [], []

parser = argparse.ArgumentParser(description="Проверка переводов мода «Боря»")
parser.add_argument("--lang", help="код языка мода (en, fr, pt, de, zh, ja…): проверить только его")
parser.add_argument("--quiet-dead", action="store_true", help="не печатать предупреждения о мёртвых ключах ui_*.json")
args = parser.parse_args()
only = args.lang.strip().lower() if args.lang else None


def load(path):
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except Exception as e:  # noqa: BLE001
        errors.append(f"{path.relative_to(ROOT)}: не JSON — {e}")
        return {}
    if not isinstance(data, dict):
        errors.append(f"{path.relative_to(ROOT)}: ожидался объект {{\"ключ\": \"значение\"}}")
        return {}
    return data


def java_unescape(s):
    return s.encode("utf-8").decode("unicode_escape", errors="ignore") if "\\u" in s else s.replace('\\"', '"').replace("\\\\", "\\").replace("\\n", "\n").replace("\\t", "\t")


def lang_of(locale):
    return locale.split("_", 1)[0]


code = "\n".join(p.read_text(encoding="utf-8") for p in (COMMON / "java").rglob("*.java"))
ui_code = "\n".join(
    p.read_text(encoding="utf-8")
    for root in [*(port / "java" for port in PORTS), ROOT / "modules"]
    for p in root.rglob("*.java")
)
literals = {java_unescape(m) for m in re.findall(r'"((?:[^"\\\n]|\\.)*)"', code + "\n" + ui_code)}
declared = re.search(r"LANGUAGES\s*=\s*List\.of\(([^)]*)\)", (COMMON / "java" / "net" / "donila" / "friend" / "talk" / "Language.java").read_text(encoding="utf-8"))
LANGUAGES = re.findall(r'"([a-z]+)"', declared.group(1)) if declared else []
if not LANGUAGES:
    errors.append("talk/Language.java: не нашёлся список LANGUAGES")

# Какие языки есть в ресурсах: по ui_<код>.json, lines_<код>/ и lang/<локаль>.json.
locales = {p.stem: p for p in LANG.glob("*.json") if not p.stem.startswith("ui_") and re.fullmatch(r"[a-z]{2,3}_[a-z0-9]{2,}", p.stem)}
found = {FALLBACK}
found |= {m.group(1) for p in LANG.glob("ui_*.json") if (m := re.fullmatch(r"ui_([a-z]{2,3})", p.stem))}
found |= {m.group(1) for p in RES.glob("lines_*") if p.is_dir() and (m := re.fullmatch(r"lines_([a-z]{2,3})", p.name))}
found |= {lang_of(loc) for loc in locales}
found.discard(SOURCE)
if only:
    if only == SOURCE:
        sys.exit("ru — исходный язык, его переводы не проверяются; укажите код перевода (en, fr, pt…)")
    found = {only}
languages = sorted(found, key=lambda c: (c != FALLBACK, c))

# 1. lang/<локаль>.json — ключи Minecraft.
ru = load(LANG / "ru_ru.json")
en = load(LANG / "en_us.json") if (LANG / "en_us.json").is_file() else {}
for name, d in (("ru_ru", ru), ("en_us", en)):
    for k, v in d.items():
        if not str(v).strip():
            errors.append(f"lang/{name}.json: пустое значение у {k}")
if only in (None, FALLBACK):
    for k in sorted(set(en) ^ set(ru)):
        errors.append(f"lang: ключ {k} есть не в обоих файлах (en_us/ru_ru)")
    used = set()
    for call in re.findall(r"(?:translatable|KeyMapping)\(([^;]*?)\)", code):
        used.update(re.findall(r'"((?:entity|item|key|category|screen|block)?\.?mcfriend[a-z0-9_.]*)"', call))
    for k in sorted(used):
        if k not in en:
            errors.append(f"lang: ключ {k} используется в коде, но его нет в en_us.json")

ph = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[sdfxXn%]")
tag = re.compile(r"\[[^\]]+\]")
num = re.compile(r"^\d+\.")
# Метки подстановки в русских репликах и их имена в переводах (см. Lines.АНГЛ_МЕТКИ).
PLACEHOLDERS = {"где": "where", "вещь": "item", "руда": "ore", "кирка": "pickaxe"}
ru_dir = RES / "lines"
ru_files = {p.name for p in ru_dir.glob("*.md")}
ui_en = load(LANG / "ui_en.json") if (LANG / "ui_en.json").is_file() else {}
ui_keys = set(ui_en)
for port in PORTS:
    fallback = port / "resources" / "assets" / "mcfriend" / "lang" / "ui_en.json"
    if fallback.is_file():
        ui_keys.update(load(fallback))

for name in sorted(ru_files):
    phrases = sum(bool(num.match(line)) for line in (ru_dir / name).read_text(encoding="utf-8").splitlines())
    if 0 < phrases < 3:
        errors.append(f"lines/{name}: реплик {phrases}, нужно не меньше 3")


def check_ui(lang, ui, rel):
    for k, v in ui.items():
        if not str(v).strip():
            errors.append(f"{rel}: пустой перевод у «{k}»")
        elif sorted(ph.findall(k)) != sorted(ph.findall(str(v))):
            errors.append(f"{rel}: плейсхолдеры не совпадают: «{k}» → «{v}»")
        if k not in literals and not args.quiet_dead:
            warnings.append(f"{rel}: ключ «{k}» не найден в коде как литерал (мёртвый перевод)")
    if lang != FALLBACK:
        missing = sorted(ui_keys - ui.keys())
        if missing:
            warnings.append(f"{rel}: нет перевода у {len(missing)} строк из ui_en.json (покажутся по-английски), например «{missing[0]}»")


def check_lines(lang, rel_dir):
    tr_dir = RES / rel_dir
    tr_files = {p.name for p in tr_dir.glob("*.md")}
    for n in sorted(tr_files - ru_files):
        errors.append(f"{rel_dir}/{n}: нет русского двойника в lines/")
    missing = sorted(ru_files - tr_files)
    if lang == FALLBACK:
        for n in missing:
            warnings.append(f"lines/{n}: нет английского перевода (останется русский)")
    elif missing:
        warnings.append(f"{rel_dir}: нет перевода у {len(missing)} из {len(ru_files)} файлов (покажется английский), например {missing[0]}")
    for n in sorted(ru_files & tr_files):
        a = (ru_dir / n).read_text(encoding="utf-8").splitlines()
        b = (tr_dir / n).read_text(encoding="utf-8").splitlines()
        ra = [l for l in a if num.match(l)]
        rb = [l for l in b if num.match(l)]
        if len(ra) != len(rb):
            errors.append(f"{rel_dir}/{n}: реплик {len(rb)}, в русском {len(ra)}")
            continue
        for i, (x, y) in enumerate(zip(ra, rb), 1):
            if tag.findall(x) != tag.findall(y):
                errors.append(f"{rel_dir}/{n}: у реплики {i} другие метки: {tag.findall(x)} / {tag.findall(y)}")
            pa = [PLACEHOLDERS.get(x, x) for x in re.findall(r"\{([^}]*)\}", x)]
            pb = re.findall(r"\{([^}]*)\}", y)
            if pa != pb:
                errors.append(f"{rel_dir}/{n}: у реплики {i} другие метки подстановки: {pa} / {pb}")
        ha = [l for l in a[1:] if l.strip() and not num.match(l)]
        hb = [l for l in b[1:] if l.strip() and not num.match(l)]
        if ha != hb:
            errors.append(f"{rel_dir}/{n}: служебные строки отличаются: {ha} / {hb}")
    return len(tr_files & ru_files)


summary = []
for lang in languages:
    parts = []
    # 1. lang/<локаль>.json этого языка (кроме en_us, он проверен выше вместе с ru_ru).
    for loc in sorted(l for l in locales if lang_of(l) == lang and l != "en_us"):
        d = load(locales[loc])
        for k, v in d.items():
            if not str(v).strip():
                errors.append(f"lang/{loc}.json: пустое значение у {k}")
        miss = sorted(set(ru) - set(d))
        extra = sorted(set(d) - set(ru))
        if miss:
            warnings.append(f"lang/{loc}.json: нет {len(miss)} ключей из ru_ru.json (покажутся по-английски), например {miss[0]}")
        for k in extra:
            warnings.append(f"lang/{loc}.json: ключа {k} нет в ru_ru.json (лишний или опечатка)")
        parts.append(f"lang/{loc}: {len(set(d) & set(ru))}/{len(ru)} ключей")
    if lang == FALLBACK:
        parts.insert(0, f"lang/en_us: {len(en)}/{len(ru)} ключей")
    elif not any(lang_of(l) == lang for l in locales):
        warnings.append(f"{lang}: нет lang/{lang}_*.json — названия предметов и клавиш покажутся по-английски")
    # 2. ui_<код>.json
    ui_path = LANG / f"ui_{lang}.json"
    if ui_path.is_file():
        ui = load(ui_path)
        check_ui(lang, ui, f"ui_{lang}.json")
        parts.append(f"ui_{lang}: {len(ui_keys)} строк с учётом портов" if lang == FALLBACK else f"ui_{lang}: {len(ui_keys & ui.keys())}/{len(ui_keys)} строк")
    elif lang == FALLBACK:
        errors.append("lang/ui_en.json: нет файла")
    else:
        warnings.append(f"{lang}: нет lang/ui_{lang}.json — интерфейс покажется по-английски")
    # 3. lines_<код>/
    rel_dir = f"lines_{lang}"
    if (RES / rel_dir).is_dir():
        if lang not in LANGUAGES:
            errors.append(f"{rel_dir}/: языка {lang} нет в Language.LANGUAGES (talk/Language.java) — сервер не прочитает эти реплики")
        done = check_lines(lang, rel_dir)
        parts.append(f"{rel_dir}: {done} из {len(ru_files)} файлов")
    else:
        if lang == FALLBACK:
            errors.append("lines_en/: нет папки")
        else:
            warnings.append(f"{lang}: нет lines_{lang}/ — реплики Бори покажутся по-английски")
    summary.append(f"{lang}: " + "; ".join(parts))

# 4. Оверлеи версий (#70). forge-1.20.1 и 1.16.5 при сборке берут lines/, lines_<код>/ и lang/ из корневого
# common/; в versions/*/common остаются только свои отличия, и они перекрывают общий файл.
overlays = 0
for ver in sorted((ROOT / "versions").glob("*/common/src/main/resources/assets/mcfriend")):
    for sub in sorted(x for x in ver.iterdir() if x.is_dir() and (x.name == "lang" or x.name.startswith("lines"))):
        d = sub.name
        for p in sorted(x for x in sub.iterdir() if x.is_file()):
            overlays += 1
            rel = p.relative_to(ROOT)
            shared = RES / d / p.name
            if shared.is_file() and shared.read_bytes() == p.read_bytes():
                warnings.append(f"{rel}: точная копия общего файла из common/, её можно удалить")
            if p.suffix == ".json":
                load(p)
            if d.startswith("lines_") and not (ver / "lines" / p.name).is_file() and not (RES / "lines" / p.name).is_file():
                errors.append(f"{rel}: нет русского двойника ни в версии, ни в common/")

print(f"исходник: lang/ru_ru {len(ru)} ключей, lines {len(ru_files)} файлов; языки в Language.LANGUAGES: {', '.join(LANGUAGES)}; своих файлов у версий: {overlays}")
for line in summary:
    print(line)
for w in warnings:
    print("предупреждение:", w)
for e in errors:
    print("ОШИБКА:", e)
sys.exit(1 if errors else 0)
