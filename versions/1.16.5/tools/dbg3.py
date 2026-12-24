import sys
sys.path.insert(0, "tools")
import transpile_switch as T
body = """
                default -> throw new IllegalStateException(null, null);
                case WALK -> "шаг     ";
                case DIAGONAL -> "наискось";
            """
segs = T.split_cases(body)
print("segments:", len(segs))
for s in segs:
    print("  ", repr(s[:60]), "arrow=", T.case_is_arrow(s))
