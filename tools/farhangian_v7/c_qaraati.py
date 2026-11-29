"""Qaraati «مهارت معلمی» — chapters 1–3 (folder 2). Each chapter lives in its own module."""
import importlib
lessons = []
for _m in ('c_q1', 'c_q2', 'c_q3'):
    try:
        lessons += importlib.import_module(_m).lessons
    except ModuleNotFoundError as e:
        if e.name != _m:
            raise
