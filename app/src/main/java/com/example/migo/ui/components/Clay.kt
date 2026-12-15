package com.example.migo.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.migo.R
import com.example.migo.ui.theme.ClayInk
import com.example.migo.ui.theme.ClayLineShade
import com.example.migo.ui.theme.ClayMint
import com.example.migo.ui.theme.ClayMintShade
import com.example.migo.ui.theme.ClayNightLine
import com.example.migo.ui.theme.ClayNightSurface
import com.example.migo.ui.theme.ClayOrange
import com.example.migo.ui.theme.ClayOrangeShade
import com.example.migo.ui.theme.ClayPaper
import com.example.migo.ui.theme.ClayStone
import com.example.migo.ui.theme.ClayStoneShade
import com.example.migo.ui.theme.ClaySun
import com.example.migo.ui.theme.ClaySky
import com.example.migo.ui.theme.ClaySkyShade
import com.example.migo.ui.theme.ClayViolet
import com.example.migo.ui.theme.ClayVioletShade
import com.example.migo.ui.theme.ClaySunShade
import com.example.migo.ui.theme.MigoOutfit

/*
 * "Kil" tasarım sistemi bileşenleri.
 *
 * Kurallar:
 * - Basılabilir her şey "kalın"dır: altında koyu bir dudak (Shade) vardır; basınca yüzey o
 *   dudağın üstüne iner. Gölge (elevation) yoktur.
 * - Köşeler yuvarlak (14–26 dp), kenarlıklar 2 dp.
 * - Simgeler emoji değil, Blender'da üretilmiş kil görselleridir (res/drawable-nodpi/clay_*.webp).
 */

/** Kil görsel setindeki tüm resimler. Ekranlar doğrudan R.drawable.clay_* yerine bunu kullanır. */
object ClayArt {
    @DrawableRes val mascot = R.drawable.clay_migo_mascot
    @DrawableRes val mascotWave = R.drawable.clay_migo_mascot_wave
    @DrawableRes val mascotThink = R.drawable.clay_migo_mascot_think
    @DrawableRes val nodeDone = R.drawable.clay_node_done
    @DrawableRes val nodeCurrent = R.drawable.clay_node_current
    @DrawableRes val nodeLocked = R.drawable.clay_node_locked
    @DrawableRes val chest = R.drawable.clay_node_chest
    @DrawableRes val streak = R.drawable.clay_stat_streak
    @DrawableRes val xp = R.drawable.clay_stat_xp
    @DrawableRes val heart = R.drawable.clay_stat_heart
    @DrawableRes val tabHome = R.drawable.clay_tab_home
    @DrawableRes val tabPlan = R.drawable.clay_tab_plan
    @DrawableRes val tabTools = R.drawable.clay_tab_tools
    @DrawableRes val tabCoach = R.drawable.clay_tab_coach
    @DrawableRes val tabProfile = R.drawable.clay_tab_profile
    @DrawableRes val laptop = R.drawable.clay_obj_laptop
    @DrawableRes val mic = R.drawable.clay_obj_mic
}

/** Kil resmi. Dekoratifse contentDescription = null bırakın. */
@Composable
fun ClayImage(
    @DrawableRes res: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(res),
        contentDescription = contentDescription,
        modifier = modifier.size(size)
    )
}

/** Yukarı-aşağı hafifçe süzülen kil resmi (maskot, sıradaki durak). */
@Composable
fun BobbingClayImage(
    @DrawableRes res: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    amplitude: Dp = 6.dp
) {
    val t = rememberInfiniteTransition(label = "bob")
    val y by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "bobY"
    )
    ClayImage(res, size, modifier.offset(y = -amplitude * y), contentDescription)
}

/** Buton renk çifti: yüzey + alt dudak + yazı. */
data class ClayTone(val face: Color, val shade: Color, val content: Color)

object ClayTones {
    val Primary = ClayTone(ClayOrange, ClayOrangeShade, Color.White)
    val Success = ClayTone(ClayMint, ClayMintShade, Color.White)
    val Gold = ClayTone(ClaySun, ClaySunShade, ClayInk)
    val Sky = ClayTone(ClaySky, ClaySkyShade, Color.White)
    val Violet = ClayTone(ClayViolet, ClayVioletShade, Color.White)

    /** Hafta/bölüm sırasına göre dönen renkler. */
    fun cycle(index: Int): ClayTone = listOf(Primary, Success, Sky, Violet)[Math.floorMod(index, 4)]
    val Disabled = ClayTone(ClayStone, ClayStoneShade, Color(0xFF8C8273))

    /** Beyaz yüzeyli ikincil buton (temaya göre). */
    @Composable
    fun neutral(): ClayTone = if (isSystemInDarkTheme()) {
        ClayTone(ClayNightSurface, ClayNightLine, MaterialTheme.colorScheme.onSurface)
    } else {
        ClayTone(ClayPaper, ClayLineShade, ClayInk)
    }
}

private val LipHeight = 5.dp

/**
 * Kalın, basılabilir 3B buton. Yükseklik dudak dahil [height] + 5 dp'dir. Metin olduğu gibi yazılır
 * (büyük harfe çevrilmez; ekran okuyucu ve testler aynı metni görür).
 * [leading] verilirse metnin soluna konur (ör. ClayImage).
 */
@Composable
fun ClayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ClayTone = ClayTones.Primary,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    outlined: Boolean = false,
    leading: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val t = if (enabled) tone else ClayTones.Disabled
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val drop by animateDpAsState(if (pressed && enabled) LipHeight else 0.dp, spring(), label = "press")
    // En az [height]; büyük yazı boyutunda metin iki satıra inip butonu uzatır (sabit yükseklik kesiyordu).
    Box(
        modifier = modifier
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = LipHeight)
                .clip(shape)
                .background(t.shade)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = LipHeight)
                .offset(y = drop)
                .heightIn(min = height)
                .clip(shape)
                .background(t.face)
                .then(if (outlined) Modifier.border(2.dp, t.shade, shape) else Modifier)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = t.content,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MigoOutfit, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Kil kart: yuvarlak köşe, 2 dp kenarlık ve altta 4 dp dudak. [onClick] verilirse basılabilir.
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    lipColor: Color = if (isSystemInDarkTheme()) ClayNightLine else ClayLineShade,
    corner: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val drop by animateDpAsState(if (pressed) 3.dp else 0.dp, spring(), label = "cardPress")
    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(lipColor)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = drop)
                .clip(shape)
                .background(color)
                .border(2.dp, borderColor, shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(source, indication = null, role = Role.Button, onClick = onClick)
                    } else Modifier
                )
                .padding(contentPadding),
            content = content
        )
    }
}

/** Üst çubuktaki sayaç: kil simgesi + sayı (seri, XP …). */
@Composable
fun ClayStat(
    @DrawableRes icon: Int,
    value: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 2.dp)
            .clearAndSetSemantics { this.contentDescription = contentDescription },
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClayImage(icon, 30.dp)
        Text(
            value,
            color = valueColor,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MigoOutfit, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(start = 2.dp)
        )
    }
}

/** Kalın, yuvarlak ilerleme çubuğu; üstünde hafif parlak şerit vardır. */
@Composable
fun ClayProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = ClaySun,
    track: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 16.dp
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900), label = "progress")
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height))
            .background(track)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(maxWidth * p)
                .clip(RoundedCornerShape(height))
                .background(color)
        ) {
            Box(
                Modifier
                    .padding(start = 8.dp, end = 8.dp, top = height * 0.22f)
                    .fillMaxWidth()
                    .height(height * 0.22f)
                    .clip(RoundedCornerShape(height))
                    .background(Color.White.copy(alpha = 0.38f))
            )
        }
    }
}

/** Seçilebilir kil çip (ilgi alanı, filtre…). */
@Composable
fun ClayChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedTone: ClayTone = ClayTones.Primary
) {
    val shape = RoundedCornerShape(14.dp)
    val face = if (selected) selectedTone.face.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
    val border = if (selected) selectedTone.face else MaterialTheme.colorScheme.outline
    val content = if (selected) selectedTone.shade else MaterialTheme.colorScheme.onSurface
    Box(
        modifier
            .clip(shape)
            .background(face)
            .border(2.dp, border, shape)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = content, style = MaterialTheme.typography.labelLarge)
    }
}

enum class PathNodeState { Done, Current, Locked, Reward }

/**
 * Patika durağı: kil düğme resmi. Sıradaki durak süzülür ve büyür.
 * [label] erişilebilirlik için okunur (ör. "Ürün özetini yaz, tamamlandı").
 */
@Composable
fun ClayPathNode(
    state: PathNodeState,
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val res = when (state) {
        PathNodeState.Done -> ClayArt.nodeDone
        PathNodeState.Current -> ClayArt.nodeCurrent
        PathNodeState.Locked -> ClayArt.nodeLocked
        PathNodeState.Reward -> ClayArt.chest
    }
    val t = rememberInfiniteTransition(label = "node")
    val pulse by t.animateFloat(1f, 1.07f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse")
    val scale = if (state == PathNodeState.Current) pulse else 1f
    Box(
        modifier
            .size(size)
            .scale(scale)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        ClayImage(res, size, contentDescription = label)
    }
}

/** Maskot + konuşma balonu. [pose]: ClayArt.mascot / mascotWave / mascotThink. */
@Composable
fun MascotSays(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes pose: Int = ClayArt.mascot,
    mascotSize: Dp = 96.dp,
    bob: Boolean = true
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (bob) BobbingClayImage(pose, mascotSize) else ClayImage(pose, mascotSize)
        Spacer(Modifier.width(8.dp))
        val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
        Box(
            Modifier
                .weight(1f)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(2.dp, MaterialTheme.colorScheme.outline, shape)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Bölüm başlığı bandı (patikadaki "BÖLÜM 1 · KEŞİF" gibi): renkli, kalın, dudaklı. */
@Composable
fun ClayBanner(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    tone: ClayTone = ClayTones.Primary,
    trailing: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier) {
        Box(Modifier.matchParentSize().offset(y = 5.dp).clip(shape).background(tone.shade))
        Row(
            Modifier.fillMaxWidth().clip(shape).background(tone.face).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    eyebrow.uppercase(java.util.Locale.forLanguageTag("tr")),
                    color = tone.content.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp)
                )
                Text(title, color = tone.content, style = MaterialTheme.typography.titleLarge)
            }
            if (trailing != null) trailing()
        }
    }
}

/** Büyük kil illüstrasyonlu boş durum / bilgi bloğu. */
@Composable
fun ClayEmptyState(
    @DrawableRes art: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        BobbingClayImage(art, 140.dp)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            action()
        }
    }
}

/** Görsel ayraç: kenarlık rengiyle 2 dp çizgi. */
@Composable
fun ClayDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outline))
}


/**
 * Kil parçasının yerine "pıt" diye oturması: aşağıdan gelir, hafifçe büyüyüp yerine yaylanır.
 * [enabled] false ise öğe doğrudan son hâlinde çizilir (ör. animasyon daha önce oynadıysa).
 * [play] false iken öğe gizli bekler; true olunca [delayMillis] sonra oynar (ör. açılış ekranı kalkınca).
 * Öğe animasyon sırasında da semantik ağaçta kalır; erişilebilirlik ve testler etkilenmez.
 */
fun Modifier.popIn(delayMillis: Int = 0, enabled: Boolean = true, rise: Dp = 28.dp, play: Boolean = true): Modifier = composed {
    val progress = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(enabled, play) {
        if (enabled) {
            if (!play) return@LaunchedEffect
            delay(delayMillis.toLong())
            progress.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
        } else {
            progress.snapTo(1f)
        }
    }
    val risePx = with(LocalDensity.current) { rise.toPx() }
    graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * risePx
        val sc = 0.86f + 0.14f * p
        scaleX = sc
        scaleY = sc
    }
}

/** Maskotun sahneye yukarıdan düşüp ezilerek konması (squash & stretch). */
fun Modifier.dropIn(delayMillis: Int = 0, enabled: Boolean = true, from: Dp = 220.dp, play: Boolean = true): Modifier = composed {
    val fall = remember { Animatable(if (enabled) 0f else 1f) }
    val squash = remember { Animatable(0f) }
    LaunchedEffect(enabled, play) {
        if (!enabled) { fall.snapTo(1f); return@LaunchedEffect }
        if (!play) return@LaunchedEffect
        delay(delayMillis.toLong())
        fall.animateTo(1f, tween(420, easing = androidx.compose.animation.core.FastOutLinearInEasing))
        squash.snapTo(1f)
        squash.animateTo(0f, spring(dampingRatio = 0.32f, stiffness = Spring.StiffnessLow))
    }
    val fromPx = with(LocalDensity.current) { from.toPx() }
    graphicsLayer {
        val f = fall.value
        alpha = (f * 3f).coerceIn(0f, 1f)
        translationY = -(1f - f) * fromPx
        val q = squash.value
        scaleX = 1f + 0.16f * q
        scaleY = 1f - 0.16f * q
        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
    }
}
