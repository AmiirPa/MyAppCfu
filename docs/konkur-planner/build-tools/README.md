# tools/

Python scripts used by the research ("books-analysis") step that produced `app/data/books.json`
(page counts from the official chap.sch.ir PDFs, lesson/section boundaries, validation).

| file | purpose |
|---|---|
| `build.py` | builds `books.json` from downloaded PDFs + curated table of contents (counts PDF pages, maps printed↔PDF page offset, lesson sections, minutes per level) |
| `curated.py` | hand-curated lesson lists / exclusions per book (source: book introductions on chap.sch.ir) |
| `report.py` | produces `books_report.md` and sanity checks (page ranges, overlaps, totals) |
| `meta.json` | chap.sch.ir book metadata (codes, URLs, editions) used by `build.py` |

These scripts were written for the research sandbox (they reference `/workspace/work/...` paths for the
downloaded PDFs); they are included for transparency and reproducibility, not needed to build the app.

Data flow: `/workspace/konkur/data/*.json` → copied to `app/data/` (bundled) → at build time the Gradle task
`prepareKonkurAssets` copies `app/data/*` and overlays any newer `../data/*.json`, into the APK assets under `data/`.
The app's loader (`engine/.../StudyData.kt`) is tolerant to missing/null fields.
