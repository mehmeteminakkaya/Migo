package com.example.migo.ui.main

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.migo.data.model.CareerSession
import com.example.migo.data.model.CvAnalysis
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayButton
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.components.ClayTones
import com.example.migo.ui.components.MascotSays
import com.example.migo.ui.theme.ClayInk
import com.example.migo.ui.theme.ClayMint
import com.example.migo.ui.theme.ClayOrange
import com.example.migo.ui.theme.ClayOrangeSoft
import com.example.migo.ui.theme.ClayRed
import com.example.migo.ui.theme.ClayRedSoft
import com.example.migo.ui.theme.ClaySky
import com.example.migo.ui.theme.ClaySkySoft
import com.example.migo.ui.theme.ClaySun
import com.example.migo.ui.theme.ClaySunSoft
import com.example.migo.ui.theme.ClayViolet
import com.example.migo.ui.theme.ClayVioletShade

@Composable
fun CareerToolsScreen(
    session: CareerSession,
    cvText: String,
    result: CvAnalysis?,
    isAnalyzing: Boolean,
    isReadingPdf: Boolean,
    pdfFileName: String?,
    errorMessage: String?,
    cvTasksAdded: Boolean,
    onCvTextChange: (String) -> Unit,
    onPickPdf: () -> Unit,
    onAnalyze: () -> Unit,
    onAddCvTasks: () -> Unit
) {
    var showPlusDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kariyer Stüdyosu", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Başvuru materyallerini ölç, geliştir, prova et.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ClayImage(ClayArt.tabTools, 64.dp)
        }

        Spacer(Modifier.height(18.dp))
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClayImage(ClayArt.laptop, 64.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("AI CV analizi", style = MaterialTheme.typography.titleLarge)
                    Text(
                        session.targetCareer,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
                ReadyBadge()
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "PDF CV'ni seç veya metni yapıştır; güçlü yönleri, eksik anahtar kelimeleri ve daha etkili cümleleri gör.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            ClayButton(
                text = if (isReadingPdf) "PDF okunuyor…" else "PDF CV seç",
                onClick = onPickPdf,
                enabled = !isAnalyzing && !isReadingPdf,
                tone = ClayTones.neutral(),
                outlined = true,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth()
            )
            pdfFileName?.let { selectedFile ->
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ClayOrangeSoft)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClayImage(ClayArt.tabTools, 28.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(selectedFile, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = ClayInk)
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = cvText,
                onValueChange = { onCvTextChange(it.take(12_000)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("CV metnini buraya yapıştır…") },
                supportingText = {
                    Text(
                        if (cvText.length < 80) "En az 80 karakter • ${cvText.length}/12.000"
                        else "${cvText.length}/12.000 karakter"
                    )
                },
                minLines = 5,
                maxLines = 10,
                enabled = !isAnalyzing && !isReadingPdf,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = ClaySky,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "PDF cihazda okunur; analiz için yalnızca çıkarılan metin Migo AI'a gönderilir",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            ClayButton(
                text = if (isAnalyzing) "Migo inceliyor…" else "CV'yi analiz et",
                onClick = onAnalyze,
                enabled = cvText.trim().length >= 80 && !isAnalyzing,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (isAnalyzing) {
            Spacer(Modifier.height(16.dp))
            MascotSays("CV'ni satır satır okuyorum, birkaç saniye…", pose = ClayArt.mascotThink, mascotSize = 80.dp)
        }

        errorMessage?.let { message ->
            Spacer(Modifier.height(16.dp))
            ClayCard(modifier = Modifier.fillMaxWidth(), color = ClayRedSoft, borderColor = ClayRed.copy(alpha = 0.5f)) {
                Text("Analiz tamamlanamadı", style = MaterialTheme.typography.titleMedium, color = Color(0xFF6B120B))
                Spacer(Modifier.height(4.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B120B))
                TextButton(onClick = onAnalyze, enabled = !isAnalyzing) {
                    Text("Tekrar dene", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        result?.let { analysis ->
            Spacer(Modifier.height(18.dp))
            AiCvResultCard(analysis, tasksAdded = cvTasksAdded, onAddTasks = onAddCvTasks)
        }

        Spacer(Modifier.height(24.dp))
        Text("Sıradaki araçlar", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        LockedToolCard(
            art = ClayArt.laptop,
            title = "İlan uyumluluk analizi",
            description = "İlan ile CV'ni karşılaştır, eksik becerileri ve eşleşme puanını gör."
        )
        Spacer(Modifier.height(12.dp))
        LockedToolCard(
            art = ClayArt.mic,
            title = "AI mülakat provası",
            description = "Hedef role özel sorularla pratik yap ve cevap puanını öğren."
        )
        Spacer(Modifier.height(18.dp))
        PlusCard(onClick = { showPlusDialog = true })
        Spacer(Modifier.height(24.dp))
    }

    if (showPlusDialog) {
        AlertDialog(
            onDismissRequest = { showPlusDialog = false },
            icon = { ClayImage(ClayArt.xp, 56.dp) },
            title = { Text("Migo Plus hazırlanıyor") },
            text = {
                Text(
                    "Dinamik plan, ilan eşleştirme ve mülakat provası Plus paketinde olacak. " +
                        "Satın alma açılmadan önce bu ekran Google Play Billing'e bağlanacak."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPlusDialog = false }) { Text("Anladım") }
            }
        )
    }
}

@Composable
private fun ReadyBadge() {
    Row(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ClayMint.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(ClayMint))
        Spacer(Modifier.width(6.dp))
        Text("Hazır", style = MaterialTheme.typography.labelMedium, color = ClayMint)
    }
}

@Composable
private fun PlusCard(onClick: () -> Unit) {
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        color = ClayViolet,
        borderColor = ClayViolet,
        lipColor = ClayVioletShade,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClayImage(ClayArt.xp, 56.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Migo Plus", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    "Tüm AI araçlarını tek pakette aç",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Text("YAKINDA", style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiCvResultCard(result: CvAnalysis, tasksAdded: Boolean, onAddTasks: () -> Unit) {
    val scoreColor = when {
        result.score >= 70 -> ClayMint
        result.score >= 50 -> ClaySun
        else -> ClayOrange
    }
    ClayCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(96.dp)) {
                CircularProgressIndicator(
                    progress = { result.score / 100f },
                    modifier = Modifier.fillMaxSize(),
                    color = scoreColor,
                    strokeWidth = 12.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(result.score.toString(), style = MaterialTheme.typography.headlineMedium)
                    Text("/100", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("AI CV puanın", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(scoreLabel(result.score), style = MaterialTheme.typography.titleLarge)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(result.summary, style = MaterialTheme.typography.bodyLarge)

        AnalysisList(title = "Güçlü yönler", items = result.strengths, dot = ClayMint, soft = Color(0xFFD2F7EC))
        AnalysisList(title = "Öncelikli geliştirmeler", items = result.improvements, dot = ClayOrange, soft = ClayOrangeSoft)
        if (result.improvements.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            ClayButton(
                text = if (tasksAdded) "Planına eklendi" else "İlk 3 geliştirmeyi planıma ekle",
                onClick = onAddTasks,
                enabled = !tasksAdded,
                tone = ClayTones.Success,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (result.missingKeywords.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("Eksik olabilecek anahtar kelimeler", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                result.missingKeywords.forEach { keyword ->
                    Text(
                        keyword,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF0B2F5E),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ClaySkySoft)
                            .border(2.dp, ClaySky.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (result.rewrittenBullets.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("Daha güçlü ifade örnekleri", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            result.rewrittenBullets.forEachIndexed { index, bullet ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ClaySunSoft)
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(ClaySun),
                        contentAlignment = Alignment.Center
                    ) {
                        Text((index + 1).toString(), style = MaterialTheme.typography.labelLarge, color = ClayInk)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(bullet, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = ClayInk)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "AI önerisidir. Başvurudan önce tüm bilgileri doğrula.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ReportAiContentButton(
            aiText = listOf(result.summary)
                .plus(result.improvements)
                .plus(result.rewrittenBullets)
                .filter { it.isNotBlank() }
                .joinToString("\n\n")
        )
    }
}

@Composable
private fun AnalysisList(title: String, items: List<String>, dot: Color, soft: Color) {
    if (items.isEmpty()) return
    Spacer(Modifier.height(18.dp))
    Text(title, style = MaterialTheme.typography.titleMedium)
    items.forEach { item ->
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .padding(top = 3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(soft)
                    .border(3.dp, dot, CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            Text(item, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LockedToolCard(@DrawableRes art: Int, title: String, description: String) {
    ClayCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClayImage(art, 56.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            ClayImage(ClayArt.nodeLocked, 40.dp, contentDescription = "Yakında")
        }
    }
}

private fun scoreLabel(score: Int): String = when {
    score >= 85 -> "Başvuruya güçlü hazırlanmış"
    score >= 70 -> "İyi bir temel var"
    score >= 50 -> "Geliştirmeye açık"
    else -> "Önce temel yapıyı güçlendir"
}
