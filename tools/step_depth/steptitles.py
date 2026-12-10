"""کمک‌ماژول کتاب‌های عمق: عنوان گام‌ها را به ترتیب از فایل درس می‌خواند تا هر بلوک دقیقاً به گام هم‌جای خودش برسد.
کتاب (نه ماژول BOOKS): gen.py آن را بارگذاری نمی‌کند؛ کتاب‌ها با lesson(D, lid, blocks) از آن استفاده می‌کنند."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
if HERE not in sys.path:
    sys.path.insert(0, HERE)
import scan19
_L = None
def steps(lid):
    global _L
    if _L is None:
        _L = scan19.lessons()
    return _L[lid]['steps']
def lesson(D, lid, blocks):
    """blocks: برای هر گام درس، به ترتیب، (explain, steps, tip, q, a)."""
    ts = steps(lid)
    assert len(ts) == len(blocks), (lid, len(ts), len(blocks))
    for t, b in zip(ts, blocks):
        explain, st, tip, q, a = b
        D.append(dict(lid=lid, prefix=t, explain=explain, steps=st, tip=tip, q=q, a=a))
