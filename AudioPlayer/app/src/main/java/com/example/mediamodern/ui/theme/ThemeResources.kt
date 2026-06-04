package com.example.mediamodern.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mediamodern.R

@Immutable
data class ShapeTokens(
    val card: Dp = 12.dp,
    val cardSmall: Dp = 8.dp,
    val cardLarge: Dp = 16.dp,
    val cardHero: Dp = 20.dp,
    val cardXLarge: Dp = 24.dp,
    val sheetTop: Dp = 24.dp,
    val dialog: Dp = 28.dp,
    val button: Dp = 12.dp,
    val buttonSmall: Dp = 8.dp,
    val buttonPill: Dp = 28.dp,
    val iconContainer: Dp = 14.dp,
    val input: Dp = 16.dp,
    val seekbar: Dp = 2.dp,
    val miniPlayer: Dp = 32.dp,
    val bottomBar: Dp = 32.dp,
    val albumArt: Dp = 32.dp,
    val sliderTrack: Dp = 14.dp,
    val tooltip: Dp = 8.dp,
    val section: Dp = 20.dp,
    val dropdown: Dp = 16.dp,
    val emptyState: Dp = 60.dp
) {
    fun cardShape() = RoundedCornerShape(card)
    fun cardSmallShape() = RoundedCornerShape(cardSmall)
    fun cardLargeShape() = RoundedCornerShape(cardLarge)
    fun cardHeroShape() = RoundedCornerShape(cardHero)
    fun cardXLargeShape() = RoundedCornerShape(cardXLarge)
    fun sheetShape() = RoundedCornerShape(topStart = sheetTop, topEnd = sheetTop)
    fun dialogShape() = RoundedCornerShape(dialog)
    fun buttonShape() = RoundedCornerShape(button)
    fun buttonSmallShape() = RoundedCornerShape(buttonSmall)
    fun buttonPillShape() = RoundedCornerShape(buttonPill)
    fun iconContainerShape() = RoundedCornerShape(iconContainer)
    fun inputShape() = RoundedCornerShape(input)
    fun seekbarShape() = RoundedCornerShape(seekbar)
    fun miniPlayerShape() = RoundedCornerShape(miniPlayer)
    fun bottomBarShape() = RoundedCornerShape(bottomBar)
    fun albumArtShape() = RoundedCornerShape(albumArt)
    fun sliderTrackShape() = RoundedCornerShape(sliderTrack)
    fun tooltipShape() = RoundedCornerShape(tooltip)
    fun sectionShape() = RoundedCornerShape(section)
    fun dropdownShape() = RoundedCornerShape(dropdown)
}

@Immutable
data class AnimTokens(
    val fast: Int = 200,
    val normal: Int = 400,
    val slow: Int = 600,
    val shimmer: Int = 1200,
    val wavePhase: Int = 4000,
    val meshPhase: Int = 12000,
    val pulse: Int = 2000,
    val discRotation: Int = 8000,
    val staggerDelay: Int = 40
)

@Immutable
data class ElevationTokens(
    val none: Dp = 0.dp,
    val flat: Dp = 1.dp,
    val low: Dp = 2.dp,
    val medium: Dp = 4.dp,
    val high: Dp = 8.dp,
    val extraHigh: Dp = 12.dp,
    val overlay: Dp = 16.dp,
    val modal: Dp = 24.dp,
    val hero: Dp = 32.dp
)

@Immutable
data class SpacingTokens(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val `2xl`: Dp = 24.dp,
    val `3xl`: Dp = 32.dp,
    val `4xl`: Dp = 40.dp,
    val `5xl`: Dp = 48.dp,
    val `6xl`: Dp = 64.dp,
    val `10`: Dp = 10.dp,
    val `28`: Dp = 28.dp
)

@Immutable
data class AppThemeTokens(
    val shapes: ShapeTokens = ShapeTokens(),
    val anims: AnimTokens = AnimTokens(),
    val elevations: ElevationTokens = ElevationTokens(),
    val spacings: SpacingTokens = SpacingTokens()
)

@Stable
val LocalAppTokens = staticCompositionLocalOf { AppThemeTokens() }

@Composable
fun provideShapeTokens(): ShapeTokens {
    val res = LocalContext.current.resources
    val density = LocalDensity.current
    return with(density) {
        ShapeTokens(
            card = res.getDimension(R.dimen.shape_card).toDp(),
            cardSmall = res.getDimension(R.dimen.shape_card_small).toDp(),
            cardLarge = res.getDimension(R.dimen.shape_card_large).toDp(),
            cardHero = res.getDimension(R.dimen.shape_card_hero).toDp(),
            cardXLarge = res.getDimension(R.dimen.shape_card_xlarge).toDp(),
            sheetTop = res.getDimension(R.dimen.shape_sheet_top).toDp(),
            dialog = res.getDimension(R.dimen.shape_dialog).toDp(),
            button = res.getDimension(R.dimen.shape_button).toDp(),
            buttonSmall = res.getDimension(R.dimen.shape_button_small).toDp(),
            buttonPill = res.getDimension(R.dimen.shape_button_pill).toDp(),
            iconContainer = res.getDimension(R.dimen.shape_icon_container).toDp(),
            input = res.getDimension(R.dimen.shape_input).toDp(),
            seekbar = res.getDimension(R.dimen.shape_seekbar).toDp(),
            miniPlayer = res.getDimension(R.dimen.shape_mini_player).toDp(),
            bottomBar = res.getDimension(R.dimen.shape_bottom_bar).toDp(),
            albumArt = res.getDimension(R.dimen.shape_album_art).toDp(),
            sliderTrack = res.getDimension(R.dimen.shape_slider_track).toDp(),
            tooltip = res.getDimension(R.dimen.shape_tooltip).toDp(),
            section = res.getDimension(R.dimen.shape_section).toDp(),
            dropdown = res.getDimension(R.dimen.shape_dropdown).toDp(),
            emptyState = res.getDimension(R.dimen.shape_empty_state).toDp()
        )
    }
}

@Composable
fun provideAnimTokens(): AnimTokens {
    val res = LocalContext.current.resources
    return AnimTokens(
        fast = res.getInteger(R.integer.anim_duration_fast),
        normal = res.getInteger(R.integer.anim_duration_normal),
        slow = res.getInteger(R.integer.anim_duration_slow),
        shimmer = res.getInteger(R.integer.anim_duration_shimmer),
        wavePhase = res.getInteger(R.integer.anim_duration_wave_phase),
        meshPhase = res.getInteger(R.integer.anim_duration_mesh_phase),
        pulse = res.getInteger(R.integer.anim_duration_pulse),
        discRotation = res.getInteger(R.integer.anim_duration_disc_rotation),
        staggerDelay = res.getInteger(R.integer.anim_duration_stagger_delay)
    )
}

@Composable
fun provideElevationTokens(): ElevationTokens {
    val res = LocalContext.current.resources
    val density = LocalDensity.current
    return with(density) {
        ElevationTokens(
            none = res.getDimension(R.dimen.elevation_none).toDp(),
            flat = res.getDimension(R.dimen.elevation_flat).toDp(),
            low = res.getDimension(R.dimen.elevation_low).toDp(),
            medium = res.getDimension(R.dimen.elevation_medium).toDp(),
            high = res.getDimension(R.dimen.elevation_high).toDp(),
            extraHigh = res.getDimension(R.dimen.elevation_extra_high).toDp(),
            overlay = res.getDimension(R.dimen.elevation_overlay).toDp(),
            modal = res.getDimension(R.dimen.elevation_modal).toDp(),
            hero = res.getDimension(R.dimen.elevation_hero).toDp()
        )
    }
}

@Composable
fun provideSpacingTokens(): SpacingTokens {
    val res = LocalContext.current.resources
    val density = LocalDensity.current
    return with(density) {
        SpacingTokens(
            xs = res.getDimension(R.dimen.spacing_xs).toDp(),
            sm = res.getDimension(R.dimen.spacing_sm).toDp(),
            md = res.getDimension(R.dimen.spacing_md).toDp(),
            lg = res.getDimension(R.dimen.spacing_lg).toDp(),
            xl = res.getDimension(R.dimen.spacing_xl).toDp(),
            `2xl` = res.getDimension(R.dimen.spacing_2xl).toDp(),
            `3xl` = res.getDimension(R.dimen.spacing_3xl).toDp(),
            `4xl` = res.getDimension(R.dimen.spacing_4xl).toDp(),
            `5xl` = res.getDimension(R.dimen.spacing_5xl).toDp(),
            `6xl` = res.getDimension(R.dimen.spacing_6xl).toDp(),
            `10` = res.getDimension(R.dimen.spacing_10).toDp(),
            `28` = res.getDimension(R.dimen.spacing_28).toDp()
        )
    }
}
