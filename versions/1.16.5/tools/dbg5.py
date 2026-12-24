import inspect
import sys

sys.path.insert(0, "tools")
import transpile_switch as T

print(inspect.getsource(T.split_cases))
print("file:", T.__file__)
