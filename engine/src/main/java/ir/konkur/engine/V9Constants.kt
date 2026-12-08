package ir.konkur.engine

/**
 * v9 engine4 (main 2026-12-03 21:08, the user): the reading-need / capacity numbers are ASSUMPTIONS until the research worker
 * brings real benchmarks. They live HERE only, so a benchmark swaps one line (notes/v9_constants.md lists each with its
 * source / derivation). The per-subject textbook pace itself (′ per page by level) is data: data/standards.json
 * «minutesPerPage» → Standards.mpp (fallback Standards.DEFAULT_MPP).
 */
object ReadingConstants {
    /** ASSUMPTION: a page is never read in less than this (any pass), minutes */
    @JvmField var PAGE_FLOOR_MIN = 0.8
    /** ASSUMPTION: share of a day's minutes (budget + in-class) the passes may use; reviews, weekly reviews, drills take the rest */
    @JvmField var PASS_CAPACITY_SHARE = 0.70
    /** ASSUMPTION: share of the pass capacity pass 1 may fill before «خواندن سریع» deferral (slack for rounding / prerequisite waits) */
    @JvmField var PASS1_ROOM_SHARE = 0.92
    /** v3 assumption: a «خواندن سریع» lesson keeps this share of its reading / test time */
    @JvmField var FAST_PASS_KEEP = 0.6
    /** ASSUMPTION: textbook pace with the lesson's video watched first (× the no-video pace) */
    @JvmField var VIDEO_READ_FACTOR = 0.8
    /** ASSUMPTION: pace change per difficulty step away from 3 (difficulty 1..5) */
    @JvmField var DIFFICULTY_STEP = 0.08
    /** ASSUMPTION: weak lesson («درس‌های ضعیف») reading × */
    @JvmField var WEAK_LESSON_READ = 1.15
    /** ASSUMPTION: minutes of a lesson whose pages are not in the data (lesson minutesByLevel missing) */
    @JvmField var UNKNOWN_LESSON_MIN = 50.0
    /** ASSUMPTION: one quick «آشنایی» skim of a lesson (titles, key points, end questions), minutes */
    @JvmField var SKIM_MIN_PER_LESSON = 12
    /** standard length of a reading / test sitting after the ramp weeks, minutes (v2 user feedback «standard block lengths»;
     *  notes/v9_constants.md «block length after the ramp ≥ 40′, ≤ 90′»; PlannerV2Test.blockLengthsAreStandard) */
    @JvmField var MAIN_BLOCK_MIN = 40
    /** HEURISTIC (v11, the user 2026-12-06): pass-1 session = textbook → short helper-book درسنامه → tests. The researched
     *  minutes/page (standards.json reading_rates_v9) price the TEXTBOOK page only, so the درسنامه is added on top:
     *  skill subjects (ریاضی، عربی، علوم و فنون ادبی) read the درسنامه alongside the book: +30 % (range 25–35 %) */
    @JvmField var DARSNAME_SKILL = 0.30
    /** HEURISTIC (v11): memorization subjects (جامعه‌شناسی، فلسفه، منطق، تاریخ، جغرافیا، روان‌شناسی، اقتصاد) read a short
     *  درسنامه after the textbook: +12 % (range 10–15 %) */
    @JvmField var DARSNAME_MEMO = 0.12
}
