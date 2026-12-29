package ir.konkur.planner.ui

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.advisor.LlmAdvisor
import ir.konkur.planner.data.*
import ir.konkur.planner.focus.FocusController
import ir.konkur.planner.notify.AlarmScheduler
import ir.konkur.planner.widget.Widgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class MainViewModel(app: Application) : AndroidViewModel(app) {
    val repo: Repository = KonkurApp.repo
    private val ctx get() = getApplication<Application>()

    val profile: StateFlow<UserProfile?> = repo.prefs.profile.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val settings: StateFlow<PlanSettings> = repo.prefs.settings.stateIn(viewModelScope, SharingStarted.Eagerly, PlanSettings())
    val appPrefs: StateFlow<AppPrefs?> = repo.prefs.app.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val firstDay: StateFlow<Long?> = repo.db.blocks().observeFirstDay().stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val lastDay: StateFlow<Long?> = repo.db.blocks().observeLastDay().stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val blockedNotifications = repo.db.logs().observeNotifications()
    val unseen: StateFlow<Int> = repo.db.logs().observeUnseen().stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val blockedCalls = repo.db.logs().observeCalls()
    val allBlocks: StateFlow<List<BlockEntity>> = repo.db.blocks().observeAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    var busy by mutableStateOf(false); private set
    init {
        viewModelScope.launch { profile.collect { p -> if (p != null) ir.konkur.planner.data.Tips.levels = p.levels.mapValues { it.value.key } } }
        // a lesson finished (or unticked) in the host's «دروس» shows here at once: progress, today's list and the report re-read
        viewModelScope.launch {
            // speed: planVersion++ alone re-reads the dashboard (Home's LaunchedEffect(planVersion)); it used to run twice
            ir.konkur.planner.bridge.PlannerSync.changes.drop(1).collect { planVersion++; loadMeta(force = true) }
        }
    }
    var diff by mutableStateOf<PlanDiff?>(null)
    var message by mutableStateOf<String?>(null)
    /** v13 plan-capacity sheet (after a plan is built) */
    var capacity by mutableStateOf<ir.konkur.planner.data.CapacitySummary.Summary?>(null)
    /** opens the sheet again from anywhere (Home «وقتم کافیه؟») */
    fun showCapacity() = viewModelScope.launch {
        val m = withContext(Dispatchers.Default) { runCatching { repo.meta() }.getOrNull() } ?: return@launch
        capacity = ir.konkur.planner.data.CapacitySummary.of(m.stats, m.warnings)
    }
    /** v13.1 «اعمال»: the FitAll plan's extra minutes per study day go into the settings and the plan is built again */
    /* v14 (the user 2026-12-07): applyExtraMinutes («اعمال: روزی X بیشتر») removed — daily hours change only in Settings */
    var dashboard by mutableStateOf<Dashboard?>(null); private set
    var advice by mutableStateOf<List<Advice>>(emptyList()); private set
    var adviceSource by mutableStateOf("rules"); private set
    var planVersion by mutableStateOf(0); private set
    /** profile being edited in onboarding / settings */
    var draft by mutableStateOf<UserProfile?>(null)
    var draftMastery by mutableStateOf<Map<String, MasteryAnswers>>(emptyMap())

    val data: StudyData get() = repo.data

    /* ---- v12: plan files (meta, v5 summary) and the «نهایی و ترمیم» rows — computed off the main thread, once per plan
     * version, and handed to the screens as StateFlows (v11 decoded them inside composition: the screens froze) ---- */
    private val _meta = MutableStateFlow<PlanMeta?>(null)
    val meta: StateFlow<PlanMeta?> = _meta.asStateFlow()
    private val _v5 = MutableStateFlow<V5Summary?>(null)
    val v5: StateFlow<V5Summary?> = _v5.asStateFlow()
    @Volatile private var metaVersion = -1
    fun loadMeta(force: Boolean = false) {
        val v = planVersion
        if (!force && v == metaVersion && _meta.value != null) return
        metaVersion = v
        viewModelScope.launch {
            val (m, s) = withContext(Dispatchers.Default) { runCatching { repo.meta() }.getOrNull() to runCatching { repo.v5Summary() }.getOrNull() }
            _meta.value = m; _v5.value = s
        }
    }
    private val _nahaei = MutableStateFlow<ir.konkur.planner.ui.screens.NahaeiCalc.State?>(null)
    val nahaei: StateFlow<ir.konkur.planner.ui.screens.NahaeiCalc.State?> = _nahaei.asStateFlow()
    private var nahaeiKey: Any? = null
    private var nahaeiJob: kotlinx.coroutines.Job? = null
    fun loadNahaei() {
        val key = listOf(planVersion, settings.value, appPrefs.value?.examDates, repo.today())
        if (key == nahaeiKey && _nahaei.value != null) return
        nahaeiKey = key
        nahaeiJob?.cancel()
        val v = planVersion; val st = settings.value; val ex = appPrefs.value?.examDates.orEmpty()
        nahaeiJob = viewModelScope.launch {
            _nahaei.value = withContext(Dispatchers.Default) {
                runCatching { ir.konkur.planner.ui.screens.NahaeiCalc.compute(ctx, repo, st, ex, repo.today(), v) }.getOrNull()
            } ?: _nahaei.value
        }
    }
    val engine get() = repo.engine

    fun blocksOf(day: Long): Flow<List<BlockEntity>> = repo.db.blocks().observeDay(day)
    fun blocksRange(from: Long, to: Long): Flow<List<BlockEntity>> = repo.db.blocks().observeRange(from, to)
    fun block(id: Long): Flow<BlockEntity?> = repo.db.blocks().observeById(id)
    /** «حالت تمرکز»: the asked session, or (old / replaced id) today's running, current or next one; [FocusPick.None] when today has none */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun focusBlock(id: Long): Flow<FocusPick> = repo.db.blocks().observeById(id).flatMapLatest { b ->
        if (b != null) flowOf<FocusPick>(FocusPick.Found(b))
        else flow<FocusPick> {
            val t = repo.today()
            val alt = FocusPick.fallback(repo.db.blocks().range(t, t).map { FocusPick.row(it) }, repo.nowMinute())
            if (alt == null) emit(FocusPick.None)
            else emitAll(repo.db.blocks().observeById(alt).map<BlockEntity?, FocusPick> { x -> if (x != null) FocusPick.Found(x) else FocusPick.None })
        }
    }
    fun portions(b: BlockEntity) = repo.portions(b)
    fun today() = repo.today()
    /**
     * speed: called during composition, so it never reads plan_meta.json (the whole catalog) on the main thread. Until the
     * meta is in memory (warm-up reads it in the background) the one shared Konkur date stands in — the date the plan
     * is built to anyway.
     */
    fun konkurDay(): Long {
        val m = repo.metaIfLoaded()
        if (m == null) {
            loadMeta()
            return ir.konkur.planner.bridge.HostExamDates.konkurEpochDay(ctx)
        }
        return m.konkurDay.takeIf { it > 0 } ?: ir.konkur.planner.bridge.HostExamDates.konkurEpochDay(ctx)
    }
    fun phaseTitle(day: Long): String = repo.engine.phaseTitle(day, settings.value)
    fun subjectTitle(id: String?) = repo.subjectTitle(id)
    fun holidays(): Map<Long, String> = repo.engine.holidays()

    companion object {
        /** the user's own starting levels (he said: math, Arabic, English, عروض from zero; psychology & economy can reach 100%). */
        fun userDefault(key: String): Level = when (key) {
            "math", "arabic", "english", "aruz" -> Level.ZERO
            "psychology", "economy" -> Level.MEDIUM
            "literature", "philosophy_logic" -> Level.WEAK
            else -> Level.WEAK
        }
    }

    /** v3 defaults: goal fixed, ترمیم معدل on, سرباز معلم cycle, Qalamchi sync off — applied once, then editable. */
    /** v9 (audit «applyV3Defaults forces name, Target.BOTH, soldier»): a one-time switch of app-level defaults only;
     *  the student's own profile (target, ترمیم, zero topics, سرباز) is never touched */
    private suspend fun applyV3Defaults() {
        val a = repo.prefs.appNow()
        if (a.v3Defaults) return
        repo.prefs.updateApp { it.copy(v3Defaults = true, syncQalamchi = false) }
        repo.prefs.updateSettings { it.copy(alignInstitute = false, mockInstitute = null) }
    }

    init {
        viewModelScope.launch {
            runCatching { applyV3Defaults() }
            // M3: FocusState.mirror commits SharedPreferences synchronously (receivers read it at once): on IO, not Main
            repo.prefs.app.first().let { withContext(Dispatchers.IO) { FocusState.mirror(ctx, it) } }
            // v13.1 hotfix: on every app open the plan is rebuilt by itself when missing / stale / empty, and every alarm
            // of today + tomorrow is re-armed (no button); a failure is shown in one line instead of silence
            runCatching { withContext(Dispatchers.Default) { repo.ensurePlan() } }.onFailure { message = "خطا در چیدن برنامه: ${it.message ?: it.javaClass.simpleName}" }
            repo.lastPlanError?.let { message = "برنامه چیده نشد: $it" }
            // one system of each: what moved here from the app's old lists / widget is said once
            if (message == null) runCatching { ir.konkur.planner.bridge.PlannerSync.takeNotice(ctx) }.getOrNull()?.let { message = it }
            runCatching { AlarmScheduler.rescheduleAll(ctx) }.onFailure { message = "خطا در تنظیم زنگ‌ها: ${it.javaClass.simpleName}" }
            planVersion++
            refreshDashboard()
            launch { withContext(Dispatchers.IO) { runCatching { repo.syncUsage() } }; refreshDashboard() }
        }
    }

    private fun launchBusy(block: suspend () -> Unit) = viewModelScope.launch {
        busy = true
        // v13.1: never silent — the error is logged and shown in one line
        try { block() } catch (e: Exception) {
            android.util.Log.e("Konkur", "action failed", e)
            runCatching { repo.event("error", null, -9, extra = e.javaClass.simpleName + ":" + (e.message ?: "").take(80)) }
            message = "خطا: ${e.message ?: e.javaClass.simpleName}"
        } finally { busy = false }
    }

    /**
     * v15.2 (speed, the user: «کند شده»): edits in a row (each «ذخیره» of the profile / settings / «مدرسه غیرحضوری» ranges) each
     * started a full re-plan; now the re-plan waits [REPLAN_DEBOUNCE_MS] after the LAST edit and runs once. The edit itself
     * is saved at once; only the re-plan is merged.
     */
    private var pendingReplan: kotlinx.coroutines.Job? = null
    private fun replanSoon(showDiff: Boolean) {
        pendingReplan?.cancel()
        pendingReplan = viewModelScope.launch {
            kotlinx.coroutines.delay(ReplanDebounce.WINDOW_MS)
            busy = true
            try { afterPlanChange(repo.regenerate(), showDiff) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) {
                android.util.Log.e("Konkur", "replan failed", e)
                message = "خطا: ${e.message ?: e.javaClass.simpleName}"
            } finally { busy = false }
        }
    }

    private suspend fun afterPlanChange(r: Repository.ReplanResult?, showDiff: Boolean) {
        AlarmScheduler.rescheduleAll(ctx)
        // v13.1 hotfix: an empty result is said, never silent
        if (r != null) runCatching {
            val t = repo.today()
            val n = repo.db.blocks().range(t, t + 1).count { it.status == ir.konkur.planner.data.BlockStatus.PENDING && !it.optional }
            if (n == 0) message = "برنامه‌ای برای امروز و فردا چیده نشد. " + (ir.konkur.planner.data.NoHoursPush.clean(r.warnings).firstOrNull() ?: "")
        }
        Widgets.updateAll(ctx)
        refreshDashboard()
        planVersion++
        loadMeta(force = true)
        if (showDiff && r != null && !r.diff.isEmpty && ir.konkur.planner.data.AutoPopups.mayOpen(appPrefs.value, ir.konkur.planner.data.AutoPopups.DIFF)) diff = r.diff
    }

    /* ---- v6 tools ---- */
    fun whereabouts(c: ir.konkur.engine.WhereChoice) = launchBusy { afterPlanChange(repo.whereabouts(c), false); message = "برنامه برای «${c.fa}» چیده شد." }
    fun booksAway(books: Set<String>) = launchBusy { afterPlanChange(repo.booksAway(books), false)
        message = if (books.isEmpty()) "کتاب‌ها برگشتند؛ برنامه دوباره چیده شد." else "تا آخر هفته کارهای بدون کتاب چیده شد؛ خواندن‌ها بعد برمی‌گردند." }
    fun freshStart() = launchBusy { afterPlanChange(repo.freshStart(), false); message = "برنامه از همین لحظه از اول چیده شد؛ ثبت‌های قبلی سر جایشان هستند." }
    fun confirmBag(b: ir.konkur.engine.BagSuggestion) = launchBusy { repo.confirmBag(b); afterPlanChange(null, false); message = "کیف این هفته ثبت شد." }
    fun moveSleepOverflow() = launchBusy { afterPlanChange(repo.moveSleepOverflow(), true); message = "بقیه رفت برای فردا؛ شب خوبی داشته باشی." }
    /** folded from the old Planner app: «روز سبک» (anti-panic) and «جلسه‌ی دستی» (replaces the separate daily-tasks list) */
    fun lightDay() = launchBusy { afterPlanChange(repo.lightDay(), false); message = "باقی امروز سبک شد: حدود دو جلسه‌ی کوتاه. بقیه به روزهای بعد رفت؛ چیزی پاک نشد." }
    fun addCustomSession(title: String, minutes: Int) = launchBusy {
        val id = repo.addCustomSession(title, minutes)
        afterPlanChange(null, false)
        val b = repo.db.blocks().byId(id)
        message = (if (b != null && b.epochDay != repo.today()) "امروز جا نداشت؛ «${b.title}» برای ${ir.konkur.engine.Fa.date(b.epochDay, false)} ساعت ${ir.konkur.engine.Fa.clock(b.start)} گذاشته شد."
            else "«${b?.title ?: title}» به برنامه‌ی امروز اضافه شد؛ بقیه‌ی جلسه‌ها دور آن چیده شدند.") + overlapNote(b?.epochDay)
    }

    /**
     * folded from the app's old Pomodoro timer: «۲۵ دقیقه تمرکز» — a 25-minute hand-added session from now with a 5-minute break
     * after it, started at once in the planner's one focus mode (same timer, same report). The rest of today is laid around it.
     */
    fun quickFocus(onStarted: (Long) -> Unit) = launchBusy {
        val id = repo.addCustomSession("تمرکز ۲۵ دقیقه", 25, start = repo.nowMinute(), breakAfter = 5)
        if (id <= 0) return@launchBusy
        repo.startBlock(id)
        val b = repo.db.blocks().byId(id)
        if (b != null && appPrefs.value?.focusEnabled == true) FocusController.start(ctx, id, System.currentTimeMillis() + b.minutes * 60_000L)
        afterPlanChange(null, false)
        overlapNote(repo.today()).takeIf { it.isNotEmpty() }?.let { message = it.trim() }
        onStarted(id)
    }

    /** a hand-added session that shares time with another one is said, never silent */
    private suspend fun overlapNote(day: Long?): String {
        if (day == null) return ""
        val o = runCatching { repo.customOverlaps(day) }.getOrDefault(emptyList()).firstOrNull() ?: return ""
        return " «${o.first.title}» با «${o.second.title}» (${ir.konkur.engine.Fa.clock(o.second.start)}) هم‌زمان است؛ یکی را جابه‌جا کن."
    }
    fun markUnfinished(id: Long) = launchBusy { repo.markUnfinishedNow(id); afterPlanChange(null, false) }

    private var dashJob: kotlinx.coroutines.Job? = null
    private var dashReading = false
    private var dashAgain = false

    /**
     * speed: calls that arrive together read the dashboard once; a call made while a read is under way runs exactly one
     * more read afterwards (it may carry a newer change). Main thread only, like every caller.
     */
    fun refreshDashboard() {
        if (dashJob?.isActive == true) { if (dashReading) dashAgain = true; return }
        dashJob = viewModelScope.launch {
            do {
                dashAgain = false
                dashReading = true
                val d = try { runCatching { repo.dashboard() }.getOrNull() } finally { dashReading = false }
                dashboard = d
            } while (dashAgain)
        }
    }

    suspend fun days(from: Long, to: Long) = repo.days(from, to)
    suspend fun subjectsAgg(from: Long, to: Long) = repo.subjectsAgg(from, to)

    /* ---------- onboarding / profile ---------- */

    fun finishOnboarding(p: UserProfile, s: PlanSettings, mastery: Map<String, MasteryAnswers>, onDone: () -> Unit) = launchBusy {
        val zero = p.zeroTopics
        val prof = repo.engine.applyMastery(p, mastery, zero).copy(onboardingDone = true)
        repo.prefs.setSettings(s)
        repo.prefs.updateApp { it.copy(mastery = mastery) }
        repo.prefs.setProfile(prof)
        val r = repo.regenerate()
        afterPlanChange(r, false)
        // v13: the capacity verdict as a short structured sheet (one model, no repeated paragraphs), not a wall of text
        if (r.warnings.isNotEmpty()) capacity = withContext(Dispatchers.Default) { ir.konkur.planner.data.CapacitySummary.of(runCatching { repo.meta().stats }.getOrNull(), r.warnings) }
        onDone()
    }

    fun saveMastery(mastery: Map<String, MasteryAnswers>, zeroTopics: Set<String>) = launchBusy {
        repo.prefs.updateApp { it.copy(mastery = mastery) }
        val p = repo.engine.applyMastery(repo.prefs.profileNow(), mastery, zeroTopics)
        repo.prefs.setProfile(p)
        if (p.onboardingDone) afterPlanChange(repo.regenerate(), true)
    }

    fun pausePlan(m: Int, onDone: (List<String>) -> Unit = {}) = launchBusy {
        val l = ir.konkur.planner.data.PlanPause.pause(ctx, m); afterPlanChange(null, false); ir.konkur.planner.notify.PauseNotif.show(ctx, l); onDone(l)
    }
    fun resumePlan() = launchBusy { ir.konkur.planner.data.PlanPause.resume(ctx); ir.konkur.planner.notify.Notifications.cancel(ctx, ir.konkur.planner.notify.PauseNotif.ID); afterPlanChange(null, false) }

    fun regenerate(showDiff: Boolean = true) = launchBusy { afterPlanChange(repo.regenerate(), showDiff) }

    fun saveProfile(p: UserProfile, regenerate: Boolean = true) = launchBusy {
        repo.prefs.setProfile(p)
        if (regenerate && p.onboardingDone) replanSoon(true)
    }

    fun saveSettings(s: PlanSettings, regenerate: Boolean = true) = launchBusy {
        repo.prefs.setSettings(s)
        if (regenerate) replanSoon(true)
    }

    fun updateApp(f: (AppPrefs) -> AppPrefs) = viewModelScope.launch {
        val digitsBefore = ir.konkur.engine.Fa.englishDigits
        repo.prefs.updateApp(f)
        AlarmScheduler.rescheduleAll(ctx)
        Widgets.updateAll(ctx)
        // v12: a font / size change shows on the notification on screen at once
        runCatching { ir.konkur.planner.notify.Notifications.repostShown(ctx) }
        // v9.2: «اعداد فارسی / انگلیسی» changed → the notification on screen follows at once (minute text ⇄ Chronometer)
        if (ir.konkur.planner.data.FocusState.app(ctx).englishDigits != digitsBefore) {
            ir.konkur.engine.Fa.englishDigits = false   // integration: Persian digits like the host app
            runCatching { ir.konkur.planner.notify.Notifications.onDigitsChanged(ctx) }
        }
    }

    /* ---------- blocks ---------- */

    fun start(id: Long, onStarted: (Int) -> Unit = {}) = launchBusy {
        val delay = repo.startBlock(id)
        val b = repo.db.blocks().byId(id)
        if (b != null && appPrefs.value?.focusEnabled == true) FocusController.start(ctx, id, System.currentTimeMillis() + b.minutes * 60_000L)
        // late start (or early) -> shift the rest of today (minute-level compensation)
        val r = if (kotlin.math.abs(delay) >= 3 && appPrefs.value?.autoRebalance != false) repo.replan() else null
        afterPlanChange(r, false)
        onStarted(delay)
    }

    /** v14 shortcut / tile: start the next session of today (null when there is none; the running one is just opened) */
    fun startNext(onId: (Long?) -> Unit) = viewModelScope.launch {
        val s = ir.konkur.planner.v14.V14Repo.sessions()
        val r = s.running
        if (r != null) { onId(r.id); return@launch }
        val n = s.next ?: run { message = "امروز جلسه‌ی دیگری نمانده."; onId(null); return@launch }
        start(n.id) { onId(n.id) }
    }

    fun stop(id: Long) = launchBusy {
        repo.stopBlock(id)
        if (FocusState.activeBlock(ctx) == id) FocusController.stop(ctx)
        afterPlanChange(null, false)
    }

    /** v9 row 43: block id whose «خواندم» was too early → the «ثبت مشکوک» sheet asks for the real minutes */
    var suspectFor by mutableStateOf<Long?>(null)
    /** v10 «پنجره‌های بازشو» off: the suspect block waits here and Home shows a card that opens the sheet on tap */
    var suspectPending by mutableStateOf<Long?>(null)

    fun answerSuspect(id: Long, realMin: Int) = launchBusy {
        repo.answerSuspect(id, realMin)
        suspectFor = null; if (suspectPending == id) suspectPending = null
        if (FocusState.activeBlock(ctx) == id) FocusController.stop(ctx)
        afterPlanChange(if (appPrefs.value?.autoRebalance != false) repo.replan() else null, false)
    }

    /** v13.1 deep link: the day the plan screen should open on (consumed by PlanScreen) */
    var planTarget by mutableStateOf<Long?>(null)
    /** v13.1 sleep-time suggestion (non-blocking; two equal choices on Home): null = not shown */
    var sleepSuggest by mutableStateOf<String?>(null)

    private fun nowMin() = java.time.LocalTime.now().let { it.hour * 60 + it.minute }
    private suspend fun tomorrowFirst(): Int? = repo.db.blocks().range(repo.today() + 1, repo.today() + 1).filter { !it.optional }.minOfOrNull { it.start }
    private suspend fun placedToday(now: Int): Int = repo.db.blocks().range(repo.today(), repo.today()).count { !it.optional && it.status == BlockStatus.PENDING && it.end > now }

    /** v13.1 «چیدن برنامه از الآن»: always a visible result; at sleep time only a suggestion (never forced) */
    fun fromNowTapped() = launchBusy {
        val p = repo.prefs.profileNow()
        val bed = ir.konkur.engine.SleepRules.bedtime(p); val now = nowMin()
        if (ir.konkur.planner.data.FromNow.decide(now, bed, p.wakeMinute) == ir.konkur.planner.data.FromNow.Kind.SLEEP_SUGGEST) {
            sleepSuggest = ir.konkur.planner.data.FromNow.suggestion(tomorrowFirst() ?: p.wakeMinute + 30); return@launchBusy
        }
        afterPlanChange(repo.startDayAt(now), false)
        message = ir.konkur.planner.data.FromNow.result(placedToday(now), tomorrowFirst())
    }
    /** «چیدن برای فردا» */
    fun planTomorrow() = launchBusy {
        sleepSuggest = null
        afterPlanChange(repo.replan(true), false)
        message = ir.konkur.planner.data.FromNow.result(0, tomorrowFirst())
    }
    /** «نه، همین الان بچین»: from now, past bedtime if needed, no further questions */
    fun buildNowAnyway() = launchBusy {
        sleepSuggest = null
        val now = nowMin()
        afterPlanChange(repo.startDayLate(now), false)
        message = ir.konkur.planner.data.FromNow.result(placedToday(now), tomorrowFirst())
    }

    /** v9 row 45: «از الان شروع کردم» — today from this minute until bedtime */
    fun startedNow() = launchBusy {
        // v14.1: at sleep time the same two equal choices as the empty-day card; otherwise build and say what really happened
        val p = repo.prefs.profileNow()
        val bed = ir.konkur.engine.SleepRules.bedtime(p); val now = nowMin()
        if (ir.konkur.planner.data.FromNow.decide(now, bed, p.wakeMinute) == ir.konkur.planner.data.FromNow.Kind.SLEEP_SUGGEST) {
            sleepSuggest = ir.konkur.planner.data.FromNow.suggestion(tomorrowFirst() ?: p.wakeMinute + 30); return@launchBusy
        }
        afterPlanChange(repo.replanFrom(), false)
        ir.konkur.planner.notify.Ongoing.update(ctx, force = true)
        message = ir.konkur.planner.data.FromNow.result(placedToday(now), tomorrowFirst())
    }

    fun log(id: Long, inp: LogInput) = launchBusy {
        if (repo.logChecked(id, inp, "app") != null) {
            if (ir.konkur.planner.data.AutoPopups.mayOpen(appPrefs.value, ir.konkur.planner.data.AutoPopups.SUSPECT)) suspectFor = id else suspectPending = id
            planVersion++; return@launchBusy }
        if (FocusState.activeBlock(ctx) == id) FocusController.stop(ctx)
        val b = repo.db.blocks().byId(id)
        val drift = b?.let { bb ->
            val end = bb.actualEnd ?: System.currentTimeMillis()
            kotlin.math.abs((end - repo.millis(bb.epochDay, bb.end)) / 60_000L) >= 5
        } ?: false
        val rebalance = appPrefs.value?.autoRebalance != false &&
                (b?.status == BlockStatus.MISSED || b?.status == BlockStatus.PARTIAL || drift || inp.wrong != null)
        afterPlanChange(if (rebalance) repo.replan() else null, rebalance)
    }

    fun setNotify(id: Long, on: Boolean) = viewModelScope.launch { repo.setNotify(id, on); AlarmScheduler.rescheduleAll(ctx) }

    fun lostTime(minutes: Int) = launchBusy { afterPlanChange(repo.adjustToday(-minutes), true) }
    fun cantStudyToday() = launchBusy { afterPlanChange(repo.adjustToday(cancel = true), true) }
    fun extraTime(minutes: Int) = launchBusy { afterPlanChange(repo.adjustToday(minutes), true) }
    fun resetToday() = launchBusy { afterPlanChange(repo.clearTodayOverride(), true) }
    fun rebalanceNow() = launchBusy { afterPlanChange(repo.replan(), true) }
    fun setDayOverride(day: Long, delta: Int, cancelled: Boolean) = launchBusy { afterPlanChange(repo.setDayOverride(day, delta, cancelled), true) }

    /* ---------- v3: day modes, check-ins ---------- */

    /** minute today's plan was re-laid from («از الان» / «شروع از ساعت…»), null = from the start of the day */
    suspend fun dayStartMinute(day: Long): Int? = repo.db.overrides().get(day)?.startMinute

    /** null = «از اول روز», -1 = «از الان», else minute of day */
    fun startDayAt(minute: Int?) = launchBusy {
        val m = if (minute == -1) java.time.LocalTime.now().let { it.hour * 60 + it.minute } else minute
        afterPlanChange(repo.startDayAt(m), false)
        message = when (minute) { null -> "برنامه‌ی امروز از اول روز چیده شد."; -1 -> "بقیه‌ی امروز از همین الان چیده شد."; else -> "برنامه از ساعت ${Fa.clock(m!!)} چیده شد." }
    }

    /** v9 row 50: one behaviour only («flex»); kept so old callers compile */
    fun setDayMode(@Suppress("UNUSED_PARAMETER") mode: String) = launchBusy {
        repo.prefs.updateApp { it.copy(dayMode = "flex") }
        afterPlanChange(repo.replan(), false)
    }

    fun arrangeDay(day: Long, order: List<Long>, minutes: Map<Long, Int>) = launchBusy {
        repo.arrangeDay(day, order, minutes)
        afterPlanChange(null, false)
    }

    fun checkIn(key: String, day: Long, value: String) = launchBusy {
        ir.konkur.planner.notify.CheckInActions.answer(ctx, key, day, value)
        afterPlanChange(null, false)
    }

    /** v15.1 «مدرسه غیرحضوری (شاد)»: store the weekly online classes and re-plan (the routine of school days changes) */
    /** v58.1 «پروفایل من»: name, goal, home city (prayer times), the prayer switch and «کلاس‌های شاد» in one save, one re-plan */
    fun saveMyProfile(p: UserProfile, prayerSlots: Boolean, online: ir.konkur.engine.OnlineSchool) = launchBusy {
        repo.prefs.updateProfile { it.copy(name = p.name, target = p.target, homeCity = p.homeCity) }
        repo.prefs.updateSettings { it.copy(prayerSlots = prayerSlots) }
        repo.prefs.updateApp { it.copy(onlineSchool = online) }
        if (repo.prefs.profileNow().onboardingDone) replanSoon(true)
    }

    fun saveOnlineSchool(o: ir.konkur.engine.OnlineSchool) = launchBusy {
        repo.prefs.updateApp { it.copy(onlineSchool = o) }
        replanSoon(true)
    }

    fun saveSoldier(s: SoldierSettings) = launchBusy {
        repo.prefs.updateApp { it.copy(soldier = s) }
        afterPlanChange(repo.regenerate(), true)
    }

    /** v6: the write is committed (DataStore + the synchronous mirror the widgets read) before any widget is re-rendered */
    private val styleLock = kotlinx.coroutines.sync.Mutex()
    fun setStyle(key: String, st: ir.konkur.planner.art.ArtStyle?) = viewModelScope.launch {
        styleLock.withLock { repo.prefs.updateApp { a -> a.copy(styles = if (st == null) a.styles - key else a.styles + (key to st)) } }
        ir.konkur.planner.widget.W4.updateAllNow(ctx)
        ir.konkur.planner.widget.Widgets.scheduleClockTick(ctx)
    }
    /** widget configuration screen: save, re-render every widget (this id included), then return */
    fun setStyleThen(key: String, st: ir.konkur.planner.art.ArtStyle?, done: () -> Unit) = viewModelScope.launch {
        styleLock.withLock { repo.prefs.updateApp { a -> a.copy(styles = if (st == null) a.styles - key else a.styles + (key to st)) } }
        ir.konkur.planner.widget.W4.updateAllNow(ctx)
        ir.konkur.planner.widget.Widgets.scheduleClockTick(ctx)
        done()
    }
    /** «اعمال دوباره‌ی ویجت‌ها»: drops the cached prefs and re-renders every widget of every provider */
    fun reapplyWidgets() = viewModelScope.launch {
        repo.prefs.appNow().let { withContext(Dispatchers.IO) { FocusState.mirror(ctx, it) } }
        ir.konkur.planner.widget.W4.updateAllNow(ctx)
        ir.konkur.planner.widget.Widgets.scheduleClockTick(ctx)
        android.widget.Toast.makeText(ctx, "ویجت‌ها دوباره ساخته شدند", android.widget.Toast.LENGTH_SHORT).show()
    }

    /** «اعمال برای همه»: the same style for every widget kind (or every notification type) */
    fun applyStyleToAll(group: String, st: ir.konkur.planner.art.ArtStyle) = viewModelScope.launch {
        repo.prefs.updateApp { a ->
            val keep = a.styles.filterKeys { !(it.startsWith("$group:") || (group == "w" && it.startsWith("wid:"))) }
            a.copy(styles = keep + ("$group:all" to st))
        }
        Widgets.updateAll(ctx)
    }

    /** pages read per lesson ("bookId:n") from the first-pass reading items and their progress */
    fun pagesProgress(prog: List<ProgressEntity>, meta: PlanMeta): Map<String, Int> {
        val done = prog.associate { it.itemId to it.done }
        val out = HashMap<String, Double>()
        for (it in meta.catalog) {
            if (it.pass != 1 || (it.kind != TaskKind.READ_TEXTBOOK && it.kind != TaskKind.READ_HELPER) || it.pages <= 0) continue
            val bl = ir.konkur.planner.ui.screens.bookLessonOf(repo.data, it.id) ?: continue
            val key = "${bl.first.id}:${bl.second ?: continue}"
            out[key] = (out[key] ?: 0.0) + it.pages * (done[it.id] ?: 0.0)
        }
        return out.mapValues { Math.round(it.value).toInt() }
    }

    /** test button: posts a real notification and says plainly why it could not appear, if it could not */
    suspend fun testNotification(kind: String) {
        val today = repo.today()
        val b = repo.db.blocks().range(today, today + 3).firstOrNull()
        val issues = ir.konkur.planner.ui.screens.Permissions.all(ctx).filter { !it.granted && it.important }.map { it.title }
        when {
            kind == "quote" -> ir.konkur.planner.notify.BlockNotifs.quote(ctx)
            b == null -> ir.konkur.planner.notify.Notifications.post(ctx, ir.konkur.planner.notify.NotifIds.TEST, "study", ir.konkur.planner.notify.Notifications.CH_STUDY,
                "اعلان آزمایشی", "اعلان‌ها درست کار می‌کنند", "home")
            kind == "start" -> ir.konkur.planner.notify.BlockNotifs.start(ctx, b.id)
            kind == "running" -> ir.konkur.planner.notify.BlockNotifs.running(ctx, b.id)
            else -> ir.konkur.planner.notify.BlockNotifs.end(ctx, b.id)
        }
        val err = ir.konkur.planner.notify.Notifications.lastError
        message = when {
            err != null -> "اعلان نشان داده نشد: $err" + if (issues.isNotEmpty()) "\nاز صفحه‌ی اجازه‌ها فعال کن: " + issues.joinToString("، ") else ""
            issues.isNotEmpty() -> "اعلان فرستاده شد. برای اطمینان این‌ها را هم فعال کن: " + issues.joinToString("، ")
            else -> null
        }
    }

    /* ---------- advisor ---------- */

    fun loadAdvice() = viewModelScope.launch {
        val ctxA = runCatching { repo.advisorContext() }.getOrNull() ?: return@launch
        val rules = repo.engine.advise(ctxA)
        advice = rules; adviceSource = "rules"
        val a = appPrefs.value ?: return@launch
        if (a.llmEnabled && a.llmEndpoint.isNotBlank()) {
            adviceSource = "loading"
            val online = runCatching { LlmAdvisor(ir.konkur.planner.advisor.Providers.of(a.llmProvider), a.llmEndpoint, ir.konkur.planner.advisor.Providers.currentModel(a.llmModel), ir.konkur.planner.advisor.SecureStore.keyOf(getApplication(), a.llmProvider)).advise(ctxA) }.getOrNull()
            if (!online.isNullOrEmpty()) { advice = online + rules.filter { it.action != null }; adviceSource = "llm" } else adviceSource = "rules_fallback"
        }
    }

    fun applyAdvice(a: AdviceAction) = launchBusy {
        when (a) {
            is AdviceAction.AdjustTests -> {
                repo.prefs.updateSettings { it.copy(testAdjust = it.testAdjust + (a.subjectId to a.multiplier)) }
                afterPlanChange(repo.regenerate(), true)
            }
            is AdviceAction.AddExtraTime -> afterPlanChange(repo.adjustToday(a.minutes), true)
            AdviceAction.Regenerate -> afterPlanChange(repo.regenerate(), true)
        }
        loadAdvice()
    }

    /* ---------- notifications log ---------- */
    fun markNotificationsSeen() = viewModelScope.launch { repo.db.logs().markAllSeen() }
    fun clearNotificationLog() = viewModelScope.launch { repo.db.logs().clearNotifications() }

    /* ---------- backup ---------- */
    fun exportTo(uri: Uri) = launchBusy {
        val txt = repo.exportJson()
        withContext(Dispatchers.IO) { SafBackup.writeUri(ctx, uri, txt) }
        message = "پشتیبان ذخیره شد."
    }

    fun importFrom(uri: Uri) = launchBusy {
        val txt = withContext(Dispatchers.IO) { SafBackup.readUri(ctx, uri) }
        repo.importJson(txt)
        afterPlanChange(null, false)
        message = "اطلاعات با موفقیت بازیابی شد."
    }

    fun restoreLocal(f: File) = launchBusy {
        repo.importJson(f.readText()); afterPlanChange(null, false); message = "پشتیبان ${Fa.text(f.name)} بازیابی شد."
    }

    fun backupNow() = launchBusy { repo.autoBackup(force = true)?.let { message = "پشتیبان محلی ساخته شد." } ?: run { message = "ابتدا برنامه را بساز." } }

    /* ---------- appearance ---------- */
    /** [activate] false = only add it to «فونت‌های خودم» (import from a widget's font picker; the app font stays) */
    fun importFont(uri: Uri, name: String?, activate: Boolean = true) = launchBusy {
        val ext = if ((name ?: "").lowercase().endsWith(".otf")) "otf" else "ttf"
        val dir = File(ir.konkur.planner.PlannerNs.files(ctx), "fonts").apply { mkdirs() }
        val f = File(dir, "custom_${System.currentTimeMillis()}_${System.nanoTime() % 100000}.$ext")
        withContext(Dispatchers.IO) {
            ctx.contentResolver.openInputStream(uri)?.use { inp -> f.outputStream().use { inp.copyTo(it) } } ?: error("cannot read file")
        }
        // v12: validated with Typeface.createFromFile (try/catch) and checked for Persian / Arabic glyphs
        val tf = runCatching { android.graphics.Typeface.createFromFile(f) }.getOrNull()
        val ok = tf != null && tf != android.graphics.Typeface.DEFAULT && f.length() > 1000
        if (!ok) { f.delete(); message = "این فایل فونت معتبر نیست؛ یک فایل ttf یا otf سالم انتخاب کن."; return@launchBusy }
        val persian = runCatching { android.graphics.Paint().apply { typeface = tf }.let { p -> p.hasGlyph("ب") && p.hasGlyph("پ") && p.hasGlyph("ی") } }.getOrDefault(false)
        val label = (name ?: f.name).substringBeforeLast('.')
        repo.prefs.updateApp { if (activate) it.copy(customFontPath = f.absolutePath, customFontName = label, customFonts = it.customFonts + (f.absolutePath to label))
            else it.copy(customFonts = it.customFonts + (f.absolutePath to label)) }
        ir.konkur.planner.art.Fonts.clear()
        ir.konkur.planner.widget.W4.updateAllNow(ctx)
        if (!activate) { message = "فونت «${label}» اضافه شد؛ حالا از همین فهرست انتخابش کن."; return@launchBusy }
        message = if (persian) "فونت «${name ?: f.name}» اعمال شد." else "فونت «${name ?: f.name}» اعمال شد، ولی حروف فارسی ندارد؛ متن‌ها ممکن است با فونت دیگری نمایش داده شوند."
    }

    /** v13: several custom fonts as chips — pick / rename / delete one */
    fun pickCustomFont(path: String) = viewModelScope.launch {
        repo.prefs.updateApp { it.copy(customFontPath = path, customFontName = it.customFonts[path]) }
        ir.konkur.planner.art.Fonts.clear(); ir.konkur.planner.widget.W4.updateAllNow(ctx)
    }
    fun renameCustomFont(path: String, name: String) = viewModelScope.launch {
        val n = name.trim().ifBlank { return@launch }
        repo.prefs.updateApp { it.copy(customFonts = it.customFonts + (path to n), customFontName = if (it.customFontPath == path) n else it.customFontName) }
    }
    fun deleteCustomFont(path: String) = viewModelScope.launch {
        runCatching { File(path).delete() }
        repo.prefs.updateApp { a ->
            val rest = a.customFonts - path
            if (a.customFontPath == path) a.copy(customFonts = rest, customFontPath = null, customFontName = null) else a.copy(customFonts = rest)
        }
        ir.konkur.planner.art.Fonts.clear(); ir.konkur.planner.widget.W4.updateAllNow(ctx)
    }

    fun resetFont() = viewModelScope.launch {
        File(ir.konkur.planner.PlannerNs.files(ctx), "fonts").listFiles()?.forEach { it.delete() }
        repo.prefs.updateApp { it.copy(customFontPath = null, customFontName = null, customFonts = emptyMap()) }
        ir.konkur.planner.art.Fonts.clear()
    }

    /** Launcher icon: auto (follows phone dark/light via resource qualifiers) or a fixed light/dark variant. */
    fun setIconStyle(style: String) = viewModelScope.launch {
        // integration (MyAppCfu): the host app owns the single launcher icon; the planner no longer swaps launcher aliases
        repo.prefs.updateApp { it.copy(iconStyle = style) }
    }
}
