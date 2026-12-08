package com.example.justplanner.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.BookLocation
import com.example.justplanner.data.CurriculumCatalog
import com.example.justplanner.data.PlannerEngine
import com.example.justplanner.data.PlanningMode
import com.example.justplanner.model.DailyStudyTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class PdfExportScope(val persianLabel: String, val daysCount: Int) {
    DAILY("برنامه امروز (PDF)", 1),
    WEEKLY("برنامه کامل هفته (PDF)", 7),
    MONTHLY("برنامه کامل ماه (PDF)", 30)
}

object PdfAndBackupExporter {

    suspend fun exportSchedulePdfAndShare(
        context: Context,
        scope: PdfExportScope,
        startDateKey: String,
        existingTodayTasks: List<DailyStudyTask>,
        prefsStore: AppPreferencesStore
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = prefsStore.state.value
            val tf = FontRegistry.getTypeface(context, prefs.appFont, prefs.customFontPath)
            val doc = PdfDocument()
            val pageW = 595
            val pageH = 842

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = 16f
                color = Color.parseColor("#0B8A78")
                textAlign = Paint.Align.RIGHT
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = 11f
                color = Color.parseColor("#334155")
                textAlign = Paint.Align.RIGHT
            }
            val rowTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = 11.5f
                color = Color.parseColor("#0F172A")
                textAlign = Paint.Align.RIGHT
            }
            val rowMetaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = 9.5f
                color = Color.parseColor("#475569")
                textAlign = Paint.Align.RIGHT
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }

            var pageNumber = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNumber).create())
            var canvas = page.canvas
            var y = 46f

            fun drawPageHeader(title: String) {
                canvas.drawText(title, pageW - 32f, y, headerPaint)
                y += 18f
                canvas.drawText(
                    "داوطلب فرهنگیان ۱۴۰۶ • سطح: ${prefs.studentLevel.label} • موقعیت: ${prefs.currentLocation.shortLabel}",
                    pageW - 32f, y, subPaint
                )
                y += 12f
                canvas.drawLine(32f, y, pageW - 32f, y, linePaint)
                y += 18f
            }

            fun ensureSpace(needed: Float, title: String) {
                if (y + needed > pageH - 42f) {
                    doc.finishPage(page)
                    pageNumber++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNumber).create())
                    canvas = page.canvas
                    y = 46f
                    drawPageHeader(title)
                }
            }

            val docTitle = "یار فرهنگیان ۱۴۰۶ — ${scope.persianLabel}"
            drawPageHeader(docTitle)

            for (offset in 0 until scope.daysCount) {
                val jalali = JalaliCalendar.addDays(startDateKey, offset)
                ensureSpace(64f, docTitle)
                val dayHeading = "${jalali.formattedFull} ${jalali.holidayName?.let { "• $it" } ?: ""}"
                canvas.drawText(dayHeading, pageW - 32f, y, headerPaint)
                y += 18f

                val rows: List<Triple<String, String, String>> = if (offset == 0 && existingTodayTasks.isNotEmpty()) {
                    existingTodayTasks.map { t ->
                        val meta = "${t.timeSlot}  |  ${PersianUtils.toPersianDigits(t.durationMinutes)}د  |  تست: ${PersianUtils.toPersianDigits(t.testsTarget)}  |  تحلیل: ${PersianUtils.toPersianDigits(t.analysisMinutes)}د"
                        Triple(t.title, meta, t.detailPlan.orEmpty().replace("\n", " ").take(115))
                    }
                } else {
                    PlannerEngine.buildSchedule(jalali, prefs, prefsStore, PlanningMode.AUTO_SOLDIER).map { s ->
                        val meta = "${s.timeSlot}  |  ${PersianUtils.toPersianDigits(s.durationMinutes)}د  |  تست: ${PersianUtils.toPersianDigits(s.testsTarget)}  |  تحلیل: ${PersianUtils.toPersianDigits(s.analysisMinutes)}د"
                        Triple(s.title, meta, s.detailPlan.replace("\n", " ").take(115))
                    }
                }

                rows.forEach { (title, meta, detail) ->
                    ensureSpace(44f, docTitle)
                    canvas.drawText("• ${PersianUtils.toPersianDigits(title)}", pageW - 36f, y, rowTitlePaint)
                    y += 14f
                    canvas.drawText(PersianUtils.toPersianDigits(meta), pageW - 44f, y, rowMetaPaint)
                    y += 12f
                    if (detail.isNotBlank()) {
                        canvas.drawText(PersianUtils.toPersianDigits(detail), pageW - 44f, y, rowMetaPaint)
                        y += 12f
                    }
                    y += 4f
                }
                canvas.drawLine(32f, y, pageW - 32f, y, linePaint)
                y += 14f
            }

            doc.finishPage(page)

            val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(outDir, "yar_farhangian_${scope.name.lowercase()}_${startDateKey}.pdf")
            file.outputStream().use { doc.writeTo(it) }
            doc.close()

            shareFile(context, file, "application/pdf", scope.persianLabel)
            file
        }
    }

    suspend fun exportFullJsonBackupAndShare(
        context: Context,
        prefsStore: AppPreferencesStore,
        tasks: List<DailyStudyTask>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = prefsStore.state.value
            val root = JSONObject().apply {
                put("app", "YarFarhangian1406")
                put("version", 2)
                put("exportedAt", System.currentTimeMillis())
                put("studentLevel", prefs.studentLevel.key)
                put("currentLocation", prefs.currentLocation.key)
                put("palette", prefs.palette.key)
                put("widgetPresetId", prefs.widgetPresetId)
                put("holidayMaxHours", prefs.holidayMaxHours)
                put("wakeHour", prefs.wakeHour)
                put("sleepHour", prefs.sleepHour)
                put("widgetTodayLoggedMinutes", prefs.widgetTodayLoggedMinutes)
                put("widgetTodayTestsDone", prefs.widgetTodayTestsDone)

                val bookLocs = JSONObject()
                val pagesRead = JSONObject()
                CurriculumCatalog.subjects.forEach { s ->
                    bookLocs.put(s.id, prefsStore.getBookLocation(s.id, s.defaultBookLocation).key)
                    pagesRead.put(s.id, prefsStore.getPagesRead(s.id))
                }
                put("bookLocations", bookLocs)
                put("pagesRead", pagesRead)

                val nahayiDates = JSONObject()
                val nahayiRounds = JSONObject()
                CurriculumCatalog.nahayiExams1406.forEach { exam ->
                    nahayiDates.put(exam.id, prefsStore.getNahayiExamDate(exam.id, exam.defaultJalaliDate))
                    nahayiRounds.put(exam.id, prefsStore.getNahayiRoundsDone(exam.id))
                }
                put("nahayiDates", nahayiDates)
                put("nahayiRounds", nahayiRounds)

                val tasksArr = JSONArray()
                tasks.forEach { t ->
                    tasksArr.put(
                        JSONObject().apply {
                            put("title", t.title)
                            put("timeSlot", t.timeSlot)
                            put("subjectId", t.subjectId)
                            put("studyStatus", t.studyStatus)
                            put("testsDone", t.testsDone)
                            put("dateKey", t.dateKey)
                        }
                    )
                }
                put("tasksSnapshot", tasksArr)
            }

            val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(outDir, "yar_farhangian_backup_${PersianUtils.formatDateKey()}.json")
            file.writeText(root.toString(2))
            shareFile(context, file, "application/json", "بکاپ کامل یار فرهنگیان")
            file
        }
    }

    suspend fun restoreFromJsonUri(
        context: Context,
        uri: Uri,
        prefsStore: AppPreferencesStore
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("فایل بکاپ قابل خواندن نیست")
            val root = JSONObject(raw)
            require(root.optString("app") == "YarFarhangian1406") { "فایل انتخاب‌شده متعلق به یار فرهنگیان نیست" }

            prefsStore.update { cur ->
                cur.copy(
                    studentLevel = com.example.justplanner.data.StudentLevel.fromKey(root.optString("studentLevel", cur.studentLevel.key)),
                    currentLocation = com.example.justplanner.data.SoldierLocation.fromKey(root.optString("currentLocation", cur.currentLocation.key)),
                    widgetPresetId = root.optInt("widgetPresetId", cur.widgetPresetId),
                    holidayMaxHours = root.optInt("holidayMaxHours", cur.holidayMaxHours),
                    wakeHour = root.optInt("wakeHour", cur.wakeHour),
                    sleepHour = root.optInt("sleepHour", cur.sleepHour),
                    widgetTodayLoggedMinutes = root.optInt("widgetTodayLoggedMinutes", cur.widgetTodayLoggedMinutes),
                    widgetTodayTestsDone = root.optInt("widgetTodayTestsDone", cur.widgetTodayTestsDone)
                )
            }

            root.optJSONObject("bookLocations")?.let { obj ->
                obj.keys().forEach { k ->
                    prefsStore.setBookLocation(k, BookLocation.fromKey(obj.optString(k)))
                }
            }
            root.optJSONObject("pagesRead")?.let { obj ->
                obj.keys().forEach { k ->
                    prefsStore.setPagesRead(k, obj.optInt(k, 0))
                }
            }
            root.optJSONObject("nahayiDates")?.let { obj ->
                obj.keys().forEach { k ->
                    prefsStore.setNahayiExamDate(k, obj.optString(k))
                }
            }
            root.optJSONObject("nahayiRounds")?.let { obj ->
                obj.keys().forEach { k ->
                    prefsStore.setNahayiRoundsDone(k, obj.optInt(k, 0))
                }
            }
            "بکاپ کامل شما با موفقیت بازیابی شد!"
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.justplanner.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
