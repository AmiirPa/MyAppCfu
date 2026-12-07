package ir.konkur.planner.data

/**
 * v14 Room migration 5 → 6 as plain SQL (no Android types, so the pure-JUnit harness runs it on a real SQLite file —
 * V14MigrationTest: a v5 database with rows → these statements → every old row intact and every new table identical to the
 * schema Room exported for version 6, schemas/…/6.json). Additive only: eight new tables + indices, no old table touched.
 */
object V14Schema {
    val MIGRATION_5_6: List<String> = listOf(
        "CREATE TABLE IF NOT EXISTS `test_reports` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `epochDay` INTEGER NOT NULL, `title` TEXT NOT NULL, `kind` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `note` TEXT)",
        "CREATE INDEX IF NOT EXISTS `index_test_reports_epochDay` ON `test_reports` (`epochDay`)",
        "CREATE TABLE IF NOT EXISTS `test_report_rows` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `reportId` INTEGER NOT NULL, `subject` TEXT NOT NULL, `correct` INTEGER NOT NULL, `wrong` INTEGER NOT NULL, `blank` INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS `index_test_report_rows_reportId` ON `test_report_rows` (`reportId`)",
        "CREATE TABLE IF NOT EXISTS `wrong_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `subject` TEXT NOT NULL, `lesson` TEXT, `text` TEXT, `photoPath` TEXT, `reason` TEXT NOT NULL, `baseDay` INTEGER NOT NULL, `stage` INTEGER NOT NULL DEFAULT 0, `nextDue` INTEGER, `mastered` INTEGER NOT NULL DEFAULT 0, `lastReviewDay` INTEGER, `reportId` INTEGER)",
        "CREATE INDEX IF NOT EXISTS `index_wrong_items_nextDue` ON `wrong_items` (`nextDue`)",
        "CREATE TABLE IF NOT EXISTS `doubts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `text` TEXT, `photoPath` TEXT, `subject` TEXT, `lessonId` TEXT, `lessonTitle` TEXT, `blockId` INTEGER, `resolved` INTEGER NOT NULL DEFAULT 0, `resolvedAt` INTEGER, `answer` TEXT)",
        "CREATE TABLE IF NOT EXISTS `flash_cards` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subject` TEXT NOT NULL, `front` TEXT NOT NULL, `back` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `state` INTEGER NOT NULL DEFAULT 1, `step` INTEGER, `stability` REAL, `difficulty` REAL, `due` INTEGER NOT NULL, `lastReview` INTEGER, `reps` INTEGER NOT NULL DEFAULT 0, `lapses` INTEGER NOT NULL DEFAULT 0)",
        "CREATE INDEX IF NOT EXISTS `index_flash_cards_subject` ON `flash_cards` (`subject`)",
        "CREATE INDEX IF NOT EXISTS `index_flash_cards_due` ON `flash_cards` (`due`)",
        "CREATE TABLE IF NOT EXISTS `flash_reviews` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cardId` INTEGER NOT NULL, `time` INTEGER NOT NULL, `rating` INTEGER NOT NULL, `stateBefore` INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS `index_flash_reviews_cardId` ON `flash_reviews` (`cardId`)",
        "CREATE TABLE IF NOT EXISTS `voice_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `path` TEXT NOT NULL, `durationMs` INTEGER NOT NULL, `subject` TEXT, `title` TEXT, `blockId` INTEGER)",
        "CREATE TABLE IF NOT EXISTS `answer_sets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `subject` TEXT NOT NULL, `count` INTEGER NOT NULL, `secPerQ` INTEGER NOT NULL, `answers` TEXT NOT NULL, `keyText` TEXT, `timesText` TEXT, `usedSec` INTEGER NOT NULL, `reportId` INTEGER)"
    )
    val NEW_TABLES = listOf("test_reports", "test_report_rows", "wrong_items", "doubts", "flash_cards", "flash_reviews", "voice_notes", "answer_sets")
}
