#!/usr/bin/env python3
"""Deterministic post-fixes for the Java 8 copy of the shared sources.

After the generic record/switch passes a few constructs still need
site-specific rewriting:

  * Java 16 `instanceof` pattern variables (6 sites)
  * switch expressions used as a call argument / inside a parenthesised
    assignment (3 sites)

Each entry is an exact (old, new) pair so the fix is auditable and re-runs
produce the same file.  Nothing here touches the original sources.
"""

import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import transpile_switch as T

ROOT = Path(__file__).resolve().parent.parent / "forge" / "build" / "src8"

SITES = [
    (
        "net/donila/friend/okno/WindowParticles.java",
        """        if (!(player.currentScreenHandler instanceof BoryaWindow window)) {
            return false;
        }
""",
        """        if (!(player.currentScreenHandler instanceof BoryaWindow)) {
            return false;
        }
        BoryaWindow window = (BoryaWindow) player.currentScreenHandler;
""",
    ),
    (
        "net/donila/friend/okno/BoryaDoll.java",
        '        return was instanceof ItemStack a && arrived instanceof ItemStack b ? ItemStack.areEqual(a, b) : Objects.equals(was, arrived);',
        '        return was instanceof ItemStack && arrived instanceof ItemStack ? ItemStack.areEqual((ItemStack) was, (ItemStack) arrived) : Objects.equals(was, arrived);',
    ),
    (
        "net/donila/friend/okno/WorldAroundBorya.java",
        """        if (!(borya.getEntityWorld() instanceof ServerWorld world3)) {
            return null;
        } else {
""",
        """        if (!(borya.getEntityWorld() instanceof ServerWorld)) {
            return null;
        } else {
            ServerWorld world3 = (ServerWorld) borya.getEntityWorld();
""",
    ),
    (
        "net/donila/friend/okno/BoryaWindowBeings.java",
        """        if (e instanceof LivingEntity alive) {
            return tookOffAlive(alive);
""",
        """        if (e instanceof LivingEntity) {
            LivingEntity alive = (LivingEntity) e;
            return tookOffAlive(alive);
""",
    ),
    (
        "net/donila/friend/okno/BoryaWindowBeings.java",
        """        if (e instanceof FallingBlockEntity falls) {
            return Block.getRawIdFromState(falls.getBlockState());
        } else if (e instanceof AbstractDecorationEntity hangs) {
            return hangs.getHorizontalFacing().getId();
        } else {
            return e instanceof ExperienceOrbEntity bead ? bead.getExperienceAmount() : 0;
        }
""",
        """        if (e instanceof FallingBlockEntity) {
            FallingBlockEntity falls = (FallingBlockEntity) e;
            return Block.getRawIdFromState(falls.getBlockState());
        } else if (e instanceof AbstractDecorationEntity) {
            AbstractDecorationEntity hangs = (AbstractDecorationEntity) e;
            return hangs.getHorizontalFacing().getId();
        } else {
            return e instanceof ExperienceOrbEntity ? ((ExperienceOrbEntity) e).getExperienceAmount() : 0;
        }
""",
    ),
    (
        "net/donila/friend/client/skills/SkillHover.java",
        """        SkillSounds.sound(switch (with.soundSword() == null ? "weak" : with.soundSword()) {
            case "strong" -> SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
            case "sweep" -> SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP;
            default -> SoundEvents.ENTITY_PLAYER_ATTACK_WEAK;
        }, this.n2.thunderIcon(), 1.0);
""",
        """        String soundKind = with.soundSword() == null ? "weak" : with.soundSword();
        SkillSounds.sound("strong".equals(soundKind) ? SoundEvents.ENTITY_PLAYER_ATTACK_STRONG
                : "sweep".equals(soundKind) ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP
                : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, this.n2.thunderIcon(), 1.0);
""",
    ),
    (
        "net/donila/friend/place/Book.java",
        """        out.append(switch (note.whose.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "твой";
            case 1 -> "чужой";
            case 2 -> "чей — не знаю";
        });
""",
        """        String ownership;
        switch (note.whose.ordinal()) {
            case 0:
                ownership = "твой";
                break;
            case 1:
                ownership = "чужой";
                break;
            case 2:
                ownership = "чей — не знаю";
                break;
            default:
                throw new IllegalStateException(null, null);
        }
        out.append(ownership);
""",
    ),
    (
        "net/donila/friend/okno/TaskLine.java",
        '        ItemStack what = b.tasks().current() instanceof Crafts m ? m.master() : ItemStack.EMPTY;',
        '        ItemStack what = b.tasks().current() instanceof Crafts ? ((Crafts) b.tasks().current()).master() : ItemStack.EMPTY;',
    ),
    (
        "net/donila/friend/okno/BoryaWindowBeings.java",
        'e instanceof PlayerEntity player ? player.getGameProfile() : null,',
        'e instanceof PlayerEntity ? ((PlayerEntity) e).getGameProfile() : null,',
    ),
    (
        "net/donila/friend/face/FacePanel.java",
        'exchange.getRequestBody().readNBytes(0x100001)',
        'net.donila.friend.J8.readNBytes(exchange.getRequestBody(), 0x100001)',
    ),
    (
        "net/donila/friend/talk/Lines.java",
        'text.append(text.isEmpty() ? "" : " ")',
        'text.append(text.length() == 0 ? "" : " ")',
    ),
    (
        "net/donila/friend/entity/BoryaEntity.java",
        'this.getSleepingPosition().isEmpty()',
        '!this.getSleepingPosition().isPresent()',
    ),
]

# The one switch expression that lives inside a parenthesised assignment in an
# `if` condition: `if (yes = (switch (condition = iterator.next()) { ... })) {`.
LINES_FILE = "net/donila/friend/talk/Lines.java"
LINES_PREFIX = "if (yes = (switch (condition = iterator.next()) {"


def apply_sites():
    changed = 0
    missing = []
    for rel, old, new in SITES:
        path = ROOT / rel
        text = path.read_text(encoding="utf-8")
        if old not in text:
            missing.append(rel)
            continue
        text = text.replace(old, new, 1)
        path.write_text(text, encoding="utf-8")
        changed += 1
    return changed, missing


def fix_lines():
    path = ROOT / LINES_FILE
    text = path.read_text(encoding="utf-8")
    idx = text.find(LINES_PREFIX)
    if idx < 0:
        return 0
    # Locate the switch body and its terminator `)) {`.
    sw = text.index("switch (", idx)
    par = T.find_matching(text, sw + len("switch "))
    brace = text.index("{", par)
    end = T.find_matching(text, brace)
    body = text[brace + 1:end]
    tail = text[end + 1:]
    m = tail.lstrip()
    if not m.startswith("))"):
        return 0
    used = len(tail) - len(m)
    rest = m[2:].lstrip()

    segments = T.split_cases(body)
    out = []
    for seg in segments:
        ai = T.arrow_index(seg)
        if ai < 0 or not T.case_is_arrow(seg):
            # Already a classic `case X:` segment.
            out.append(seg.rstrip())
            continue
        lab = T.labels(seg[:ai])
        out.append(T.emit_case(lab, seg[ai + 2:], lambda e: "yes = " + e + "; break;", "            "))

    selector = text[sw + len("switch ("):par]
    indent = "            "
    classic = ("switch (" + selector + ") {\n" + "\n".join(out) + "\n" + indent + "}")
    head = text[:idx]
    new = head + classic + "\n" + indent + "if (yes) " + rest
    path.write_text(new, encoding="utf-8")
    return 1


def fix_stackwalker():
    """`FromWhere` uses StackWalker (Java 9); Java 8 has Throwable#getStackTrace."""
    path = ROOT / "net/donila/friend/debug/FromWhere.java"
    text = path.read_text(encoding="utf-8")
    field = "    private static final StackWalker MOVE = StackWalker.getInstance();\n"
    if field not in text:
        return 0
    text = text.replace(field, "", 1)
    m = re.search(r"return MOVE\.walk\((.*?)\);\n", text, re.DOTALL)
    if not m:
        return 0
    body = m.group(1)
    open_idx = body.index("->") + 2
    chain = body[open_idx:].strip()
    # The lambda parameter (`frames.`) must go: we stream a StackTraceElement[].
    chain = re.sub(r'^[A-Za-z_]\w*\.', '', chain, count=1)
    replacement = ("return java.util.Arrays.stream(new Throwable().getStackTrace())\n"
                   "                ." + chain + ";\n")
    text = text[:m.start()] + replacement + text[m.end():]
    path.write_text(text, encoding="utf-8")
    return 1


def main():
    changed, missing = apply_sites()
    lines_fixed = fix_lines()
    stackwalker = fix_stackwalker()
    print("post-fix sites applied: %d, missing: %d, Lines switch: %d, stackwalker: %d"
          % (changed, len(missing), lines_fixed, stackwalker))
    for m in missing:
        print("  MISSING:", m)


if __name__ == "__main__":
    main()
