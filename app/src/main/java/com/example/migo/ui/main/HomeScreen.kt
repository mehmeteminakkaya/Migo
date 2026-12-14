package com.example.migo.ui.main

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.migo.data.model.CareerRecommendation
import com.example.migo.data.model.CareerSession
import com.example.migo.data.model.CareerTask
import com.example.migo.data.model.DailyCareerInsight
import com.example.migo.ui.components.BobbingClayImage
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.dropIn
import com.example.migo.ui.components.popIn
import com.example.migo.ui.components.ClayBanner
import com.example.migo.ui.components.ClayButton
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.components.ClayPathNode
import com.example.migo.ui.components.ClayProgressBar
import com.example.migo.ui.components.ClayStat
import com.example.migo.ui.components.ClayTones
import com.example.migo.ui.components.PathNodeState
import com.example.migo.ui.theme.ClayMint
import com.example.migo.ui.theme.ClayMintSoft
import com.example.migo.ui.theme.ClayOrange
import com.example.migo.ui.theme.ClaySun
import com.example.migo.ui.theme.ClaySunSoft
import com.example.migo.ui.theme.ClayViolet
import com.example.migo.ui.theme.ClayVioletSoft
import java.util.Calendar
import java.util.Locale

/** Patikada her kaç görevden sonra bir sandık durağı gelir. */
private const val TASKS_PER_CHEST = 4
private val RowHeight = 104.dp
private val NodeSize = 82.dp

/** Patikanın yatay kıvrımı: düğüm merkezinin ortadan sapması (dp). */
private val Wiggle = floatArrayOf(0f, 0.55f, 0.85f, 0.55f, 0f, -0.55f, -0.85f, -0.55f)

private sealed interface PathStop {
    data class Task(val task: CareerTask, val index: Int) : PathStop
    data class Chest(val afterIndex: Int) : PathStop
}

@Composable
internal fun HomeScreen(
    session: CareerSession,
    onToggleTask: (String) -> Unit,
    onOpenPlan: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenCoach: () -> Unit,
    isPlanLoading: Boolean,
    planError: String?,
    insightIsLoading: Boolean,
    onCreatePlan: () -> Unit,
    onAskCoach: (String) -> Unit
) {
    val tasks = session.effectiveTasks()
    val completedTaskIds = session.effectiveCompletedTaskIds()
    val totalSteps = tasks.size.coerceAtLeast(1)
    val doneCount = tasks.count { it.id in completedTaskIds }
    val progress = (doneCount.toFloat() / totalSteps).coerceIn(0f, 1f)
    val nextTask = tasks.firstOrNull { it.id !in completedTaskIds }
    var selectedTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    val focusTask = tasks.firstOrNull { it.id == selectedTaskId } ?: nextTask

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 6  -> "İyi geceler"
        hour < 12 -> "Günaydın"
        hour < 18 -> "İyi günler"
        else      -> "İyi akşamlar"
    }
    val firstName = session.profile.fullName.substringBefore(" ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        HomeTopBar(streak = session.currentStreak(), xp = doneCount * 10, progress = progress)

        Spacer(Modifier.height(16.dp))
        Text(
            "$greeting, $firstName",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Bugün tek bir anlamlı adım yeter.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))
        ClayBanner(
            eyebrow = "Rotan · ${session.profile.classLevel}",
            title = session.targetCareer,
            trailing = {
                Text(
                    "%${(progress * 100).toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
            }
        )
        Spacer(Modifier.height(10.dp))
        ClayProgressBar(progress)

        if (session.actionPlan == null) {
            Spacer(Modifier.height(16.dp))
            ClayButton(
                text = if (isPlanLoading) "Plan hazırlanıyor…" else "30 günlük planı oluştur",
                onClick = onCreatePlan,
                enabled = !isPlanLoading,
                tone = ClayTones.Success,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (!planError.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(planError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(20.dp))
        if (focusTask != null) {
            FocusCard(
                task = focusTask,
                isDone = focusTask.id in completedTaskIds,
                isNext = focusTask.id == nextTask?.id,
                onToggle = {
                    onToggleTask(focusTask.id)
                    selectedTaskId = null
                },
                onOpenPlan = onOpenPlan
            )
        } else {
            HomeCompletedCard()
        }

        Spacer(Modifier.height(20.dp))
        CareerPath(
            tasks = tasks,
            completedTaskIds = completedTaskIds,
            currentId = nextTask?.id,
            selectedId = focusTask?.id,
            onSelect = { selectedTaskId = it }
        )

        Spacer(Modifier.height(12.dp))
        InsightCard(
            insight = session.dailyInsight,
            isLoading = insightIsLoading,
            fallbackAction = nextTask?.title.orEmpty(),
            onAskCoach = onAskCoach
        )

        val outlookCareer = session.activeCareerRecommendation()
        if (outlookCareer != null &&
            (outlookCareer.hiringOutlook.isNotBlank() || outlookCareer.salaryRange.isNotBlank())
        ) {
            Spacer(Modifier.height(20.dp))
            CareerOutlookRow(outlookCareer)
        }

        Spacer(Modifier.height(20.dp))
        HomeQuickActions(onOpenPlan = onOpenPlan, onOpenCoach = onOpenCoach, onOpenTools = onOpenTools)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun HomeTopBar(streak: Int, xp: Int, progress: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClayImage(ClayArt.mascot, 48.dp)
        Spacer(Modifier.weight(1f))
        ClayStat(ClayArt.streak, "$streak", contentDescription = "$streak günlük seri", valueColor = ClayOrange)
        ClayStat(ClayArt.xp, "$xp", contentDescription = "$xp puan")
        ClayStat(ClayArt.nodeDone, "%${(progress * 100).toInt()}", contentDescription = "Plan ilerlemesi yüzde ${(progress * 100).toInt()}")
    }
}

@Composable
private fun FocusCard(
    task: CareerTask,
    isDone: Boolean,
    isNext: Boolean,
    onToggle: () -> Unit,
    onOpenPlan: () -> Unit
) {
    ClayCard(modifier = Modifier.fillMaxWidth()) {
        val label = when {
            isDone -> "TAMAMLANDI"
            isNext -> "BUGÜNÜN ODAĞI"
            else -> "SIRADAKİ DURAK"
        }
        Text(
            "$label · ${task.durationMinutes} DK",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
            color = if (isDone) ClayMint else ClayOrange
        )
        Spacer(Modifier.height(6.dp))
        Text(task.title, style = MaterialTheme.typography.titleLarge)
        if (task.description.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClayButton(
                text = if (isDone) "Geri al" else "Tamamladım",
                onClick = onToggle,
                tone = if (isDone) ClayTones.neutral() else ClayTones.Primary,
                modifier = Modifier.weight(1f),
                height = 48.dp
            )
            Spacer(Modifier.width(10.dp))
            TextButton(onClick = onOpenPlan) {
                Text("Ayrıntı", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Patika giriş animasyonu uygulama süreci başına bir kez oynar; sekmeler arası dönüşte tekrarlanmaz. */
private var pathIntroShown = false

/**
 * Kıvrımlı patika: görevler düğüm, her [TASKS_PER_CHEST] görevde bir sandık.
 * Düğümler arası kalın kesikli kil yolu Canvas ile çizilir.
 */
@Composable
private fun CareerPath(
    tasks: List<CareerTask>,
    completedTaskIds: Set<String>,
    currentId: String?,
    selectedId: String?,
    onSelect: (String) -> Unit
) {
    val stops = buildList<PathStop> {
        tasks.forEachIndexed { i, task ->
            add(PathStop.Task(task, i))
            if ((i + 1) % TASKS_PER_CHEST == 0 && i != tasks.lastIndex) add(PathStop.Chest(i))
        }
        if (tasks.isNotEmpty()) add(PathStop.Chest(tasks.lastIndex))
    }
    if (stops.isEmpty()) return
    val currentIndex = tasks.indexOfFirst { it.id == currentId }.let { if (it < 0) tasks.size else it }
    val trackColor = MaterialTheme.colorScheme.outline
    val doneColor = ClaySun

    BoxWithConstraints(Modifier.fillMaxWidth().height(RowHeight * stops.size)) {
        val amplitude: Dp = (maxWidth - NodeSize) / 2 * 0.75f
        val centers = stops.indices.map { row ->
            val x = maxWidth / 2 + amplitude * Wiggle[row % Wiggle.size]
            val y = RowHeight * row + RowHeight / 2
            x to y
        }
        // Tamamlanan kısmın bittiği satır (o satıra kadar yol sarı)
        val doneRows = stops.indexOfFirst { it is PathStop.Task && it.index >= currentIndex }
            .let { if (it < 0) stops.size else it }

        Canvas(Modifier.matchParentSize()) {
            fun pathThrough(from: Int, to: Int): Path = Path().apply {
                val (x0, y0) = centers[from]
                moveTo(x0.toPx(), y0.toPx())
                for (r in from + 1..to) {
                    val (px, py) = centers[r - 1]
                    val (cx, cy) = centers[r]
                    val midY = (py.toPx() + cy.toPx()) / 2
                    cubicTo(px.toPx(), midY, cx.toPx(), midY, cx.toPx(), cy.toPx())
                }
            }
            val width = 14.dp.toPx()
            drawPath(
                pathThrough(0, stops.lastIndex),
                color = trackColor,
                style = Stroke(width, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 26f)))
            )
            if (doneRows > 0) {
                drawPath(
                    pathThrough(0, doneRows.coerceAtMost(stops.lastIndex)),
                    color = doneColor,
                    style = Stroke(width, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 26f)))
                )
            }
        }

        val animateIntro = remember { !pathIntroShown.also { pathIntroShown = true } }
        stops.forEachIndexed { row, stop ->
            val (cx, cy) = centers[row]
            // Duraklar ilk açılışta yukarıdan aşağı sırayla "pıt pıt" yerine oturur.
            val nodeModifier = Modifier
                .offset(x = cx - NodeSize / 2, y = cy - NodeSize / 2)
                .popIn(delayMillis = 180 + row.coerceAtMost(10) * 70, enabled = animateIntro)
            when (stop) {
                is PathStop.Task -> {
                    val done = stop.task.id in completedTaskIds
                    val state = when {
                        done -> PathNodeState.Done
                        stop.task.id == currentId -> PathNodeState.Current
                        else -> PathNodeState.Locked
                    }
                    val stateLabel = when (state) {
                        PathNodeState.Done -> "tamamlandı"
                        PathNodeState.Current -> "bugünün odağı"
                        else -> "sırada"
                    }
                    Box(nodeModifier) {
                        if (stop.task.id == selectedId && state != PathNodeState.Current) {
                            Box(
                                Modifier
                                    .size(NodeSize)
                                    .clip(RoundedCornerShape(50))
                                    .border(3.dp, ClayOrange.copy(alpha = 0.6f), RoundedCornerShape(50))
                            )
                        }
                        ClayPathNode(
                            state = state,
                            label = "${stop.index + 1}. adım: ${stop.task.title}, $stateLabel",
                            onClick = { onSelect(stop.task.id) },
                            size = NodeSize
                        )
                    }
                    if (state == PathNodeState.Current) {
                        val mascotOnLeft = Wiggle[row % Wiggle.size] >= 0f
                        val mx = if (mascotOnLeft) cx - NodeSize - 40.dp else cx + NodeSize / 2 + 6.dp
                        BobbingClayImage(
                            ClayArt.mascotWave,
                            size = 86.dp,
                            modifier = Modifier
                                .offset(x = mx.coerceAtLeast(0.dp), y = cy - 48.dp)
                                .dropIn(delayMillis = 260 + row.coerceAtMost(10) * 70, enabled = animateIntro, from = 140.dp)
                        )
                    }
                }
                is PathStop.Chest -> {
                    val opened = stop.afterIndex < currentIndex
                    Box(nodeModifier.size(NodeSize), contentAlignment = Alignment.Center) {
                        ClayImage(
                            ClayArt.chest,
                            size = if (opened) NodeSize else NodeSize * 0.86f,
                            contentDescription = if (opened) "Ödül durağı açıldı" else "Ödül durağı"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCompletedCard() {
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        color = ClayMintSoft,
        borderColor = ClayMint
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClayImage(ClayArt.mascotWave, 72.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("BUGÜNÜN ODAĞI · TAMAM", style = MaterialTheme.typography.labelMedium, color = ClayMint)
                Text("Tüm adımlar tamamlandı!", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Yeni bir 30 günlük plan için koçtan bir sonraki hedefi iste.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InsightCard(
    insight: DailyCareerInsight?,
    isLoading: Boolean,
    fallbackAction: String,
    onAskCoach: (String) -> Unit
) {
    val prompt = insight?.coachPrompt.orEmpty()
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        color = ClayVioletSoft,
        borderColor = ClayViolet.copy(alpha = 0.45f),
        onClick = if (prompt.isNotBlank()) ({ onAskCoach(prompt) }) else null
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                if (isLoading && insight == null) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = ClayViolet, strokeWidth = 3.dp)
                } else {
                    ClayImage(ClayArt.mascotThink, 64.dp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    insight?.title ?: "Migo AI kısa notu",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF2B2340)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    insight?.message ?: fallbackAction.ifBlank {
                        "Bölümün ve hedefin için bugünün önerisi hazırlanıyor."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF4A4263),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (prompt.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("AI koçla aç →", style = MaterialTheme.typography.labelLarge, color = ClayViolet)
                }
                if (insight != null) {
                    ReportAiContentButton(
                        aiText = listOf(insight.title, insight.message).filter { it.isNotBlank() }.joinToString("\n\n")
                    )
                }
            }
        }
    }
}

@Composable
private fun CareerOutlookRow(career: CareerRecommendation) {
    Column {
        Text(
            "KARİYER GÖRÜNÜMÜ",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (career.hiringOutlook.isNotBlank()) {
                OutlookMetricCard(
                    label = "İşe alım sinyali",
                    value = career.hiringOutlook,
                    color = ClayMintSoft,
                    border = ClayMint,
                    modifier = Modifier.weight(1f)
                )
            }
            if (career.salaryRange.isNotBlank()) {
                OutlookMetricCard(
                    label = "Tahmini maaş (yapay zekâ)",
                    value = compactHomeSalary(career.salaryRange),
                    color = ClaySunSoft,
                    border = ClaySun,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (career.salaryRange.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Maaş aralığı yapay zekâ tahminidir; garanti değildir. Şehre, sektöre ve işverene göre değişir, güncel iş ilanlarından kontrol et.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OutlookMetricCard(
    label: String,
    value: String,
    color: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    ClayCard(modifier = modifier, color = color, borderColor = border.copy(alpha = 0.6f), contentPadding = PaddingValues(14.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF4A4263))
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF2B2340),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeQuickActions(
    onOpenPlan: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenTools: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeQuickActionButton(ClayArt.tabPlan, "Yol haritan", onOpenPlan, Modifier.weight(1f))
        HomeQuickActionButton(ClayArt.tabCoach, "AI koç", onOpenCoach, Modifier.weight(1f))
        HomeQuickActionButton(ClayArt.tabTools, "CV analizi", onOpenTools, Modifier.weight(1f))
    }
}

@Composable
private fun HomeQuickActionButton(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ClayImage(icon, 52.dp)
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

internal fun CareerSession.activeCareerRecommendation(): CareerRecommendation? {
    val locale = Locale.forLanguageTag("tr-TR")
    val normalizedTarget = targetCareer.trim().lowercase(locale)
    return analysis.careers.firstOrNull { career ->
        val title = career.title.trim().lowercase(locale)
        title == normalizedTarget || title.contains(normalizedTarget) || normalizedTarget.contains(title) ||
            career.roles.any { role -> role.trim().lowercase(locale) == normalizedTarget }
    } ?: analysis.careers.firstOrNull()
}

private fun compactHomeSalary(value: String): String = value
    .replace("Aylık brüt yaklaşık", "", ignoreCase = true)
    .replace("Aylık yaklaşık", "", ignoreCase = true)
    .replace("Yaklaşık", "", ignoreCase = true)
    .trim()
    .ifBlank { "Veri sınırlı" }
