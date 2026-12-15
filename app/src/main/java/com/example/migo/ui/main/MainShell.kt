package com.example.migo.ui.main

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.theme.ClaySky
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.migo.data.local.PdfCvExtractor
import com.example.migo.data.model.CareerAnalysis
import com.example.migo.data.model.CareerRecommendation
import com.example.migo.data.model.CareerSession
import com.example.migo.data.model.CareerTask
import com.example.migo.data.model.CareerTaskPlanner
import com.example.migo.data.model.CoachMessage
import com.example.migo.data.model.CvAnalysis
import com.example.migo.data.model.UserProfile
import com.example.migo.data.remote.NvidiaCareerService
import com.example.migo.ui.theme.MigoTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MainShell(
    session: CareerSession,
    onSessionChange: (CareerSession) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    val latestSession by rememberUpdatedState(session)
    val shellScope = rememberCoroutineScope()
    val context = LocalContext.current
    val coachGreeting = remember(session.profile.fullName, session.targetCareer) {
        val firstName = session.profile.fullName.substringBefore(" ")
        "Merhaba $firstName! ${session.targetCareer} hedefin için buradayım. " +
            "Bugün birlikte net ve uygulanabilir bir adım atalım."
    }
    val coachMessages = remember(session.targetCareer) {
        mutableStateListOf<CoachMessage>().apply {
            addAll(
                session.coachMessages.ifEmpty {
                    listOf(CoachMessage(coachGreeting, isFromUser = false))
                }
            )
        }
    }
    var coachIsLoading by remember { mutableStateOf(false) }
    var coachFailure by remember { mutableStateOf<CoachFailure?>(null) }
    var planIsLoading by remember { mutableStateOf(false) }
    var planError by remember { mutableStateOf<String?>(null) }
    var insightIsLoading by remember { mutableStateOf(false) }
    var cvText by rememberSaveable { mutableStateOf("") }
    var cvFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var cvAnalysis by remember { mutableStateOf<CvAnalysis?>(null) }
    var cvError by remember { mutableStateOf<String?>(null) }
    var cvIsLoading by remember { mutableStateOf(false) }
    var cvIsReading by remember { mutableStateOf(false) }
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        cvIsReading = true
        cvError = null
        shellScope.launch {
            PdfCvExtractor.extract(context, uri)
                .onSuccess { extracted ->
                    cvText = extracted.text
                    cvFileName = "${extracted.fileName} • ${extracted.pageCount} sayfa"
                    cvAnalysis = null
                }
                .onFailure { error ->
                    cvError = error.message ?: "PDF dosyası okunamadı."
                }
            cvIsReading = false
        }
    }

    val persistCoachMessages: () -> Unit = {
        onSessionChange(
            latestSession.copy(coachMessages = coachMessages.takeLast(MAX_SAVED_COACH_MESSAGES))
        )
    }
    val askCoach: (String) -> Unit = ask@{ rawQuestion ->
        val question = rawQuestion.trim()
        if (question.isEmpty() || coachIsLoading) return@ask
        val previousHistory = coachMessages.toList()
        coachFailure = null
        coachMessages.add(CoachMessage(question, isFromUser = true))
        persistCoachMessages()
        coachIsLoading = true
        shellScope.launch {
            NvidiaCareerService.askCoach(latestSession, previousHistory, question)
                .onSuccess { answer ->
                    coachMessages.add(CoachMessage(answer, isFromUser = false))
                }
                .onFailure { error ->
                    // Keep the thread clean: a failed turn is not history, so the question is pulled back
                    // out (never persisted or synced) and offered for retry instead.
                    coachMessages.removeLastOrNull()
                    coachFailure = CoachFailure(
                        question = question,
                        message = error.message ?: "Şu an yanıt veremiyorum."
                    )
                }
            coachIsLoading = false
            persistCoachMessages()
        }
    }
    val analyzeCv: () -> Unit = analyze@{
        val text = cvText.trim()
        if (text.length < 80 || cvIsLoading) return@analyze
        cvIsLoading = true
        cvError = null
        shellScope.launch {
            NvidiaCareerService.analyzeCv(latestSession, text)
                .onSuccess { cvAnalysis = it }
                .onFailure { error ->
                    cvError = error.message ?: "CV şu anda analiz edilemedi. Lütfen tekrar dene."
                }
            cvIsLoading = false
        }
    }

    val cvTasks = remember(cvAnalysis) {
        cvAnalysis?.let { CareerTaskPlanner.fromCvImprovements(it.improvements) }.orEmpty()
    }
    val cvTasksAdded = cvTasks.isNotEmpty() && cvTasks.all { cvTask -> session.tasks.any { it.id == cvTask.id } }
    val addCvTasks: () -> Unit = {
        if (cvTasks.isNotEmpty()) {
            onSessionChange(latestSession.copy(tasks = (latestSession.effectiveTasks() + cvTasks).distinctBy { it.id }))
        }
    }

    val createActionPlan: () -> Unit = createPlan@{
        if (planIsLoading) return@createPlan
        planIsLoading = true
        planError = null
        shellScope.launch {
            NvidiaCareerService.createActionPlan(latestSession)
                .onSuccess { plan ->
                    onSessionChange(latestSession.copy(actionPlan = plan))
                    selectedTab = MainTab.PLAN
                }
                .onFailure { error ->
                    planError = error.message ?: "30 günlük plan şu anda hazırlanamadı."
                }
            planIsLoading = false
        }
    }

    val today = remember { dateKey(Calendar.getInstance()) }
    LaunchedEffect(session.targetCareer, session.dailyInsight?.dateKey, today) {
        if (session.dailyInsight?.dateKey == today || insightIsLoading) return@LaunchedEffect
        insightIsLoading = true
        NvidiaCareerService.createDailyInsight(session, today)
            .onSuccess { insight ->
                onSessionChange(latestSession.copy(dailyInsight = insight))
            }
        insightIsLoading = false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { MigoFloatingNavBar(selectedTab = selectedTab, onTabSelected = { selectedTab = it }) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainTab.HOME -> HomeScreen(
                    session = session,
                    onToggleTask = { taskId ->
                        onSessionChange(session.toggleTask(taskId))
                    },
                    onOpenPlan = { selectedTab = MainTab.PLAN },
                    onOpenTools = { selectedTab = MainTab.TOOLS },
                    onOpenCoach = { selectedTab = MainTab.COACH },
                    isPlanLoading = planIsLoading,
                    planError = planError,
                    insightIsLoading = insightIsLoading,
                    onCreatePlan = createActionPlan,
                    onAskCoach = { question ->
                        selectedTab = MainTab.COACH
                        askCoach(question)
                    }
                )
                MainTab.PLAN -> RoadmapScreen(
                    session = session,
                    isPlanLoading = planIsLoading,
                    errorMessage = planError,
                    onGeneratePlan = createActionPlan,
                    onToggleTask = { taskId ->
                        onSessionChange(session.toggleTask(taskId))
                    }
                )
                MainTab.TOOLS -> CareerToolsScreen(
                    session = session,
                    cvText = cvText,
                    result = cvAnalysis,
                    isAnalyzing = cvIsLoading,
                    isReadingPdf = cvIsReading,
                    pdfFileName = cvFileName,
                    errorMessage = cvError,
                    cvTasksAdded = cvTasksAdded,
                    onCvTextChange = { updatedText ->
                        cvText = updatedText
                        cvAnalysis = null
                        cvError = null
                    },
                    onPickPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
                    onAnalyze = analyzeCv,
                    onAddCvTasks = addCvTasks
                )
                MainTab.COACH -> CoachScreen(
                    session = session,
                    messages = coachMessages,
                    isLoading = coachIsLoading,
                    failure = coachFailure,
                    onDismissFailure = { coachFailure = null },
                    onQuestion = askCoach,
                    onNewConversation = {
                        if (!coachIsLoading) {
                            coachFailure = null
                            coachMessages.clear()
                            coachMessages.add(CoachMessage(coachGreeting, isFromUser = false))
                            persistCoachMessages()
                        }
                    }
                )
                MainTab.PROFILE -> if (settingsOpen) {
                    SettingsScreen(onBack = { settingsOpen = false }, onReset = onReset)
                } else {
                    ProfileOverviewScreen(session = session, onOpenSettings = { settingsOpen = true })
                }
            }
        }
    }
}

/**
 * Kullanıcının görev listesi; Ana sayfa patikası, Planım, profil sayıları ve hatırlatıcı hep bunu kullanır.
 * 30 günlük plan oluşturulduysa tek kaynak plandır (+ CV analizinden eklenen görevler); yoksa
 * sınıfa göre üretilen başlangıç adımları gösterilir.
 */
internal fun CareerSession.effectiveTasks(): List<CareerTask> {
    val trLocale = Locale.forLanguageTag("tr-TR")
    val planTasks = actionPlan?.weeks.orEmpty().flatMap { week ->
        week.actions.map { action ->
            CareerTask(
                id = action.id,
                title = action.title,
                category = week.focus.ifBlank { "Hafta ${week.number}" },
                durationMinutes = action.durationMinutes,
                description = action.description
            )
        }
    }
    if (planTasks.isNotEmpty()) {
        val planIds = planTasks.map { it.id }.toSet()
        // Plan oluşmadan önce tamamlanan başlangıç adımları kaybolmasın: yüzde ve puan geriye gitmesin diye
        // tamamlanmış olarak listenin başında kalırlar.
        val completedStarters = tasks.filter {
            it.id in completedTaskIds && it.id !in planIds && !it.id.startsWith(CV_TASK_ID_PREFIX)
        }.map(CareerTaskPlanner::normalize)
        val cvTasks = tasks.filter { it.id.startsWith(CV_TASK_ID_PREFIX) }.map(CareerTaskPlanner::normalize)
        return (completedStarters + planTasks + cvTasks)
            .distinctBy { it.id }
            .distinctBy { it.title.lowercase(trLocale) }
    }
    val planned = CareerTaskPlanner.build(
        targetCareer = targetCareer,
        nextSteps = analysis.nextSteps,
        recommendation = activeCareerRecommendation(),
        classLevel = profile.classLevel
    )
    return (planned + tasks.map(CareerTaskPlanner::normalize))
        .distinctBy { it.title.lowercase(Locale.forLanguageTag("tr-TR")) }
}

internal fun CareerSession.effectiveCompletedTaskIds(): Set<String> {
    if (completedTaskIds.isNotEmpty() || completedSteps.isEmpty()) return completedTaskIds
    val taskList = effectiveTasks()
    return completedSteps.mapNotNull { taskList.getOrNull(it)?.id }.toSet()
}

/**
 * Onay sonrası buluttan çekilen oturum yereli ancak şu durumlarda değiştirir: cihazda oturum yoksa
 * (yeni cihaz / yeniden kurulum) ya da bulutta daha fazla tamamlanmış adım varsa (başka cihazda ilerleme).
 * Aksi halde yerel ilerleme korunur ve bir sonraki push bulutu günceller.
 */
internal fun shouldRestoreFromCloud(local: CareerSession?, remote: CareerSession): Boolean {
    if (local == null) return true
    return remote.effectiveCompletedTaskIds().size > local.effectiveCompletedTaskIds().size
}

/** Kazanılan puan: tamamlanan her adım 10 puan; plan oluşturmak ya da listeyi değiştirmek puanı düşürmez. */
internal fun CareerSession.earnedPoints(): Int = effectiveCompletedTaskIds().size * 10

internal fun CareerSession.toggleTask(taskId: String): CareerSession {
    val taskList = effectiveTasks()
    val updated = effectiveCompletedTaskIds().toMutableSet()
    val wasCompleted = !updated.add(taskId)
    if (wasCompleted) updated.remove(taskId)

    val today = dateKey(Calendar.getInstance())
    val streak = if (!wasCompleted && lastCompletionDate != today) {
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        if (lastCompletionDate == dateKey(yesterday)) streakCount + 1 else 1
    } else streakCount

    return copy(
        tasks = taskList,
        completedTaskIds = updated,
        streakCount = streak,
        lastCompletionDate = if (!wasCompleted) today else lastCompletionDate
    )
}

/** The streak as the user should see it: it only counts while the last completion was today or yesterday. */
internal fun CareerSession.currentStreak(now: Calendar = Calendar.getInstance()): Int {
    val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return if (lastCompletionDate == dateKey(now) || lastCompletionDate == dateKey(yesterday)) streakCount else 0
}

internal fun dateKey(calendar: Calendar): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)

private const val MAX_SAVED_COACH_MESSAGES = 50

/** CV analizinden plana eklenen görevlerin kimlik öneki (bkz. CareerModels `cv_` id üretimi). */
internal const val CV_TASK_ID_PREFIX = "cv_"

private enum class MainTab(val label: String, @DrawableRes val icon: Int) {
    HOME("Ana Sayfa", ClayArt.tabHome),
    PLAN("Planım", ClayArt.tabPlan),
    TOOLS("Araçlar", ClayArt.tabTools),
    COACH("AI Koç", ClayArt.tabCoach),
    PROFILE("Profil", ClayArt.tabProfile)
}

@Composable
private fun MigoFloatingNavBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outline))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val shape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(if (selected) ClaySky.copy(alpha = 0.14f) else Color.Transparent)
                        .border(2.dp, if (selected) ClaySky else Color.Transparent, shape)
                        .clickable(role = Role.Tab) { onTabSelected(tab) }
                        .semantics { contentDescription = tab.label; this.selected = selected }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ClayImage(
                        tab.icon,
                        size = 42.dp,
                        modifier = Modifier.graphicsLayer { alpha = if (selected) 1f else 0.72f }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MainShellPreview() {
    MigoTheme {
        MainShell(
            session = CareerSession(
                profile = UserProfile("Deniz Yılmaz", "İstanbul Üniversitesi", "Bilgisayar Mühendisliği", "3. sınıf"),
                interests = listOf("Mobil geliştirme", "Veri ve yapay zekâ", "Siber güvenlik"),
                skills = listOf("Programlama temelleri", "Proje üretme", "Teknik İngilizce"),
                analysis = CareerAnalysis(
                    "Bilgisayar Mühendisliği program haritan",
                    "Bu harita bölümün ve sınıf seviyen temel alınarak hazırlandı.",
                    listOf("Temel algoritmalar", "İlk portföy", "Topluluk deneyimi"),
                    listOf(CareerRecommendation("Mobil Geliştirme", "Mobil ürünlerin yazılım geliştirme sürecine odaklanır.")),
                    listOf("Temel bir kursu tamamla.", "Portföy projesi oluştur.", "Bir profesyonelle görüş.", "CV'ni güncelle.")
                ),
                targetCareer = "Ürün Yöneticisi"
            ),
            onSessionChange = { },
            onReset = { }
        )
    }
}
