package com.example.migo.ui.theme

import androidx.compose.ui.graphics.Color

// ─── "Kil" (clay) kimliği ─────────────────────────────────────────────────────
// Canlı, hamur dokulu bir dünya: krem zemin, doygun ama sıcak vurgu renkleri.
// Her vurgu renginin bir "Shade" eşi vardır: kalın 3B butonların ve kartların alt
// kenarında (basılabilir his) kullanılır. Beyaz yazı yalnızca kalın/büyük metinde
// bu vurguların üstüne gelir (ClayOrange üzerinde ≈3.4:1, büyük-kalın metin için yeterli).

val ClayCream        = Color(0xFFFFF8EC)   // ekran zemini
val ClayCreamDeep    = Color(0xFFFFF0DA)   // ikinci zemin tonu, pasif alanlar
val ClayPaper        = Color(0xFFFFFFFF)   // kart yüzeyi
val ClayLine         = Color(0xFFF1E3C8)   // kenarlıklar
val ClayLineShade    = Color(0xFFE2CFAC)   // kart alt dudağı
val ClayInk          = Color(0xFF2B2340)   // başlık/gövde metni
val ClayMuted        = Color(0xFF6B6280)   // ikincil metin (krem üzerinde ≈5.6:1)

val ClayOrange       = Color(0xFFF25C1F)
val ClayOrangeShade  = Color(0xFFC2410C)
val ClayOrangeSoft   = Color(0xFFFFE3D3)
val ClaySun          = Color(0xFFFFC43D)
val ClaySunShade     = Color(0xFFD99B10)
val ClaySunSoft      = Color(0xFFFFF1C7)
val ClayMint         = Color(0xFF12A383)
val ClayMintShade    = Color(0xFF0B7A61)
val ClayMintSoft     = Color(0xFFD2F7EC)
val ClaySky          = Color(0xFF3B8EF0)
val ClaySkyShade     = Color(0xFF2565B8)
val ClaySkySoft      = Color(0xFFDCEBFF)
val ClayViolet       = Color(0xFF8B68F5)
val ClayVioletShade  = Color(0xFF6243CF)
val ClayVioletSoft   = Color(0xFFECE5FF)
val ClayPink         = Color(0xFFFF7AA8)
val ClayRed          = Color(0xFFE5483D)
val ClayRedShade     = Color(0xFFB02E25)
val ClayRedSoft      = Color(0xFFFFE1DE)
val ClayStone        = Color(0xFFE9E1D2)   // kilitli/pasif durak
val ClayStoneShade   = Color(0xFFCFC4AF)

// Koyu tema
val ClayNight        = Color(0xFF1D1A2E)
val ClayNightSurface = Color(0xFF27233D)
val ClayNightAlt     = Color(0xFF322D4D)
val ClayNightLine    = Color(0xFF3D3760)
val ClayNightInk     = Color(0xFFF5F1FF)
val ClayNightMuted   = Color(0xFFB6AECF)

// ─── Eski adlar ───────────────────────────────────────────────────────────────
// Ekranlar yeni bileşenlere taşınırken derlenmeye devam etsinler diye eski token adları
// yeni paletle eşlenir. Yeni kodda Clay* adlarını kullanın.
val MigoViolet            = ClayViolet
val MigoVioletDark        = ClayVioletShade
val MigoVioletDeep        = ClayVioletShade
val MigoCyan              = ClayMint
val MigoCyanSoft          = ClayMintSoft
val MigoCoralAccent       = ClayRed
val MigoGold              = ClaySun

val MigoLightBackground   = ClayCream
val MigoLightSurface      = ClayPaper
val MigoLightSurfaceAlt   = ClayCreamDeep
val MigoLightOutline      = ClayLine
val MigoLightInk          = ClayInk
val MigoLightMuted        = ClayMuted
val MigoVioletContainer   = ClayOrangeSoft

val MigoDarkBg            = ClayNight
val MigoDarkSurface       = ClayNightSurface
val MigoDarkSurfaceAlt    = ClayNightAlt
val MigoDarkSurface3      = ClayNightAlt
val MigoDarkOutline       = ClayNightLine
val MigoDarkMuted         = ClayNightMuted

val MigoAccent            = ClayOrange
val MigoAccentDark        = Color(0xFFFF7A45)
val MigoAccentDeep        = ClayOrangeShade

val MigoSuccess           = ClayMint
val MigoSuccessLight      = ClayMintSoft
val MigoError             = ClayRed
val MigoErrorLight        = ClayRedSoft
val MigoWarning           = ClaySun
val MigoWarningLight      = ClaySunSoft

val GradientVioletStart   = ClayViolet
val GradientVioletEnd     = ClayVioletShade
val GradientHeroStart     = ClayOrangeShade
val GradientHeroMid       = ClayOrange
val GradientHeroEnd       = ClaySun
val GradientCyanStart     = ClayMint
val GradientCyanEnd       = ClayMintShade
val GradientSunrise       = ClayOrange
