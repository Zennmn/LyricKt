package io.github.zennmn.lyrickt

import android.util.DisplayMetrics
import android.util.TypedValue

/** Horizontal placement within a word column when timed pronunciation is shown. */
public enum class InlinePronunciationLayout {
    /** Centers the original text and its pronunciation within the column. */
    CENTERED,

    /** Aligns to the column's start and keeps Ruby centered over its base. */
    AMLL,
}

/**
 * Optional host dimensions for [NativeLyricsView]. Null values use the built-in layout
 * for the current lyric type. Font sizes are in sp. Spacing and physical left/right
 * insets are in dp. Set annotation sizes for both voices, or override the backing voice.
 * [inlinePronunciationLayout] applies to timed pronunciation in both voices.
 */
public data class LyricTypography(
    val mainTextSizeSp: Float? = null,
    val backgroundTextSizeSp: Float? = null,
    val translationTextSizeSp: Float? = null,
    val pronunciationTextSizeSp: Float? = null,
    val lineSpacingDp: Float? = null,
    val leftContentInsetDp: Float? = null,
    val rightContentInsetDp: Float? = null,
    val backgroundTranslationTextSizeSp: Float? = null,
    val backgroundPronunciationTextSizeSp: Float? = null,
    val inlinePronunciationLayout: InlinePronunciationLayout = InlinePronunciationLayout.CENTERED,
) {
    init {
        require(listOfNotNull(mainTextSizeSp, backgroundTextSizeSp, translationTextSizeSp,
            pronunciationTextSizeSp, backgroundTranslationTextSizeSp, backgroundPronunciationTextSizeSp)
            .all { it.isFinite() && it > 0f }) { "Lyric text sizes must be finite and positive" }
        require(listOfNotNull(lineSpacingDp, leftContentInsetDp, rightContentInsetDp)
            .all { it.isFinite() && it >= 0f }) { "Lyric spacing and insets must be finite and nonnegative" }
    }
}

internal fun LyricTypography.timedMainTextPx(metrics: DisplayMetrics): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
        (mainTextSizeSp ?: LyricMotion.karaokeMainSp).coerceAtLeast(1f), metrics)
