package com.example.migo.ui.legal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.ui.graphics.Color
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayButton
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.theme.ClayMint
import com.example.migo.ui.theme.ClayMintSoft
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.migo.data.remote.MigoLegalLinks

@Composable
fun PrivacyConsentScreen(
    onBack: () -> Unit,
    onAccept: () -> Unit,
    modifier: Modifier = Modifier
) {
    var accepted by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
        }
        Spacer(modifier = Modifier.height(10.dp))
        ClayImage(ClayArt.nodeLocked, 96.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Verilerin senin kontrolünde",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Migo'nun kişisel kariyer deneyimini nasıl oluşturduğunu başlamadan önce açıkça görelim.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        ConsentInfoCard(
            art = ClayArt.tabCoach,
            title = "Profil ve AI koçu",
            description = "Adın, eğitim bilgilerin, kariyer hedefin ve mesajların kişisel öneriler için Cloudflare üzerinden yurt dışındaki DeepSeek AI hizmetine (Çin) gönderilebilir."
        )
        Spacer(modifier = Modifier.height(10.dp))
        ConsentInfoCard(
            art = ClayArt.tabTools,
            title = "CV analizi",
            description = "PDF cihazında metne çevrilir. Dosyanın kendisi saklanmaz; yalnızca çıkarılan metin analiz isteğinde kullanılır."
        )
        Spacer(modifier = Modifier.height(10.dp))
        ConsentInfoCard(
            art = ClayArt.tabProfile,
            title = "Güvenli bulut kasası",
            description = "Profilin, ilerlemen ve son 50 koç mesajın şifreli bağlantıyla eşitlenir. Aktif olmayan anonim kasalar 180 gün sonra silinir."
        )

        Spacer(modifier = Modifier.height(18.dp))
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            color = if (accepted) ClayMintSoft else MaterialTheme.colorScheme.surface,
            borderColor = if (accepted) ClayMint else MaterialTheme.colorScheme.outline,
            contentPadding = PaddingValues(10.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it },
                    colors = CheckboxDefaults.colors(checkedColor = ClayMint),
                    modifier = Modifier.testTag("privacy_consent_checkbox")
                )
                Column(modifier = Modifier.padding(top = 10.dp, end = 6.dp)) {
                    Text(
                        "Gizlilik Bildirimi'ni ve Kullanım Koşulları'nı okudum; belirtilen veri işleme akışını kabul ediyorum.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (accepted) Color(0xFF00382B) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            LegalLink("Gizlilik", MigoLegalLinks.privacy) { uriHandler.openUri(it) }
            LegalLink("Koşullar", MigoLegalLinks.terms) { uriHandler.openUri(it) }
        }
        Spacer(modifier = Modifier.height(10.dp))
        ClayButton(
            text = "Onayla ve devam et",
            onClick = onAccept,
            enabled = accepted,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("privacy_consent_continue")
        )
        Spacer(modifier = Modifier.height(9.dp))
        Text(
            "Onay vermeden AI özellikleri başlatılmaz. Profil bölümünden verilerini istediğin zaman silebilirsin.",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(22.dp))
    }
}

@Composable
private fun ConsentInfoCard(@DrawableRes art: Int, title: String, description: String) {
    ClayCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            ClayImage(art, 52.dp)
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LegalLink(label: String, url: String, onOpen: (String) -> Unit) {
    TextButton(onClick = { onOpen(url) }) {
        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.size(5.dp))
        Text(label)
        Spacer(modifier = Modifier.size(3.dp))
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
    }
}
