package com.example.migo.ui.main

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayDivider
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.theme.ClayMint
import com.example.migo.ui.theme.ClayOrange
import com.example.migo.ui.theme.ClayOrangeSoft
import com.example.migo.ui.theme.ClayRed
import com.example.migo.ui.theme.ClayRedSoft
import com.example.migo.ui.theme.ClaySky
import com.example.migo.ui.theme.ClaySkyShade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.migo.data.model.CareerSession
import com.example.migo.BuildConfig
import com.example.migo.data.remote.MigoLegalLinks

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileOverviewScreen(session: CareerSession, onOpenSettings: () -> Unit) {
    val tasks = session.effectiveTasks()
    val done = session.effectiveCompletedTaskIds().count { id -> tasks.any { it.id == id } }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Kariyer profilin", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Migo'nun sana özel çalıştığı merkez.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = "Ayarlar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            color = ClaySky,
            borderColor = ClaySky,
            lipColor = ClaySkyShade
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(84.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) { ClayImage(ClayArt.mascotWave, 80.dp) }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        session.profile.fullName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        session.profile.department,
                        color = Color.White.copy(alpha = 0.92f),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        session.profile.university,
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileStat(ClayArt.streak, "${session.currentStreak()}", "günlük seri", Modifier.weight(1f))
            ProfileStat(ClayArt.nodeDone, "$done", "tamamlanan adım", Modifier.weight(1f))
            ProfileStat(ClayArt.xp, "${session.earnedPoints()}", "puan", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileCompactInfo(ClayArt.tabPlan, "Hedef meslek", session.targetCareer, Modifier.weight(1f))
            ProfileCompactInfo(ClayArt.laptop, "Eğitim aşaması", session.profile.classLevel, Modifier.weight(1f))
        }

        if (session.interests.isNotEmpty()) {
            Spacer(modifier = Modifier.height(22.dp))
            Text("Bölümündeki branşlar", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                session.interests.forEach { ProfileTag(it) }
            }
        }

        if (session.skills.isNotEmpty()) {
            Spacer(modifier = Modifier.height(22.dp))
            Text("Bu aşamanın gelişim alanları", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            ClayCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 6.dp)) {
                session.skills.forEach { SkillProfileRow(it) }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        ClayCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenSettings, contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClayImage(ClayArt.nodeLocked, 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ayarlar", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Gizlilik, veri ve hesap",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ProfileStat(@DrawableRes art: Int, value: String, label: String, modifier: Modifier = Modifier) {
    ClayCard(modifier = modifier, contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ClayImage(art, 40.dp)
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ProfileCompactInfo(@DrawableRes art: Int, label: String, value: String, modifier: Modifier = Modifier) {
    ClayCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        ClayImage(art, 36.dp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun SettingsScreen(onBack: () -> Unit, onReset: () -> Unit) {
    var showResetDialog by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text("Ayarlar", style = MaterialTheme.typography.headlineSmall)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            Text(
                "BİLDİRİMLER",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            ReminderSettingsCard()
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                "GİZLİLİK VE VERİ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            ClayCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 6.dp)) {
                Column {
                    PrivacySummaryRow(
                        icon = Icons.Rounded.CloudDone,
                        text = "Profilin, ilerlemen ve son 50 AI koç mesajın anonim bulut kasasında eşitlenir."
                    )
                    PrivacySummaryRow(
                        icon = Icons.Rounded.PictureAsPdf,
                        text = "CV dosyan saklanmaz; cihazda çıkarılan metin yalnızca analiz için gönderilir."
                    )
                    PrivacySummaryRow(
                        icon = Icons.Rounded.PrivacyTip,
                        text = "Etkin olmayan bulut kasaları 180 gün sonra otomatik silinir."
                    )
                    ClayDivider(Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                    PrivacyLinkRow(
                        title = "Gizlilik Bildirimi",
                        subtitle = "Hangi verinin neden işlendiğini gör",
                        onClick = { uriHandler.openUri(MigoLegalLinks.privacy) }
                    )
                    PrivacyLinkRow(
                        title = "Kullanım Koşulları",
                        subtitle = "Migo'nun kullanım kapsamını incele",
                        onClick = { uriHandler.openUri(MigoLegalLinks.terms) }
                    )
                    PrivacyLinkRow(
                        title = "Destek",
                        subtitle = "Soru, hata ve veri talebi gönder",
                        onClick = { uriHandler.openUri(MigoLegalLinks.support) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))
            Text(
                "HESAP",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                color = ClayRedSoft,
                borderColor = ClayRed.copy(alpha = 0.5f),
                lipColor = ClayRed.copy(alpha = 0.35f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = { showResetDialog = true }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Tüm verilerimi sil",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            "Cihazdaki ve buluttaki Migo verilerini kaldır",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6B120B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))
            Text(
                "Migo • sürüm ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Tüm verilerini sil?") },
            text = {
                Text(
                    "Profilin, hedefin, ilerlemen ve koç konuşmaların bu cihazdan hemen silinecek. " +
                        "Bulut kasası için de silme isteği gönderilecek; çevrimdışıysan sonraki açılışta yeniden denenecek."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onReset()
                }) { Text("Verilerimi sil", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun PrivacySummaryRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = ClayMint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(11.dp))
        Text(
            text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PrivacyLinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClayImage(ClayArt.tabTools, 36.dp)
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "Tarayıcıda aç",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun ProfileTag(label: String) {
    val shape = RoundedCornerShape(14.dp)
    Text(
        label,
        modifier = Modifier
            .clip(shape)
            .background(ClayOrangeSoft)
            .border(2.dp, ClayOrange.copy(alpha = 0.4f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        color = Color(0xFF6B2200),
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
private fun SkillProfileRow(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClayImage(ClayArt.nodeDone, 28.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
