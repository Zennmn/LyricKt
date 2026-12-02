package io.github.kid141252010.fantastic.lyrics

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
    /** Preserves the typography constructor used by older AAR consumers. */
    public constructor(
        mainTextSizeSp: Float? = null,
        backgroundTextSizeSp: Float? = null,
        translationTextSizeSp: Float? = null,
        pronunciationTextSizeSp: Float? = null,
        lineSpacingDp: Float? = null,
        leftContentInsetDp: Float? = null,
        rightContentInsetDp: Float? = null,
        backgroundTranslationTextSizeSp: Float? = null,
        backgroundPronunciationTextSizeSp: Float? = null,
    ) : this(
        mainTextSizeSp = mainTextSizeSp,
        backgroundTextSizeSp = backgroundTextSizeSp,
        translationTextSizeSp = translationTextSizeSp,
        pronunciationTextSizeSp = pronunciationTextSizeSp,
        lineSpacingDp = lineSpacingDp,
        leftContentInsetDp = leftContentInsetDp,
        rightContentInsetDp = rightContentInsetDp,
        backgroundTranslationTextSizeSp = backgroundTranslationTextSizeSp,
        backgroundPronunciationTextSizeSp = backgroundPronunciationTextSizeSp,
        inlinePronunciationLayout = InlinePronunciationLayout.CENTERED,
    )

    /** Preserves the original copy signature while retaining the current layout. */
    public fun copy(
        mainTextSizeSp: Float? = this.mainTextSizeSp,
        backgroundTextSizeSp: Float? = this.backgroundTextSizeSp,
        translationTextSizeSp: Float? = this.translationTextSizeSp,
        pronunciationTextSizeSp: Float? = this.pronunciationTextSizeSp,
        lineSpacingDp: Float? = this.lineSpacingDp,
        leftContentInsetDp: Float? = this.leftContentInsetDp,
        rightContentInsetDp: Float? = this.rightContentInsetDp,
        backgroundTranslationTextSizeSp: Float? = this.backgroundTranslationTextSizeSp,
        backgroundPronunciationTextSizeSp: Float? = this.backgroundPronunciationTextSizeSp,
    ): LyricTypography = copy(
        mainTextSizeSp = mainTextSizeSp,
        backgroundTextSizeSp = backgroundTextSizeSp,
        translationTextSizeSp = translationTextSizeSp,
        pronunciationTextSizeSp = pronunciationTextSizeSp,
        lineSpacingDp = lineSpacingDp,
        leftContentInsetDp = leftContentInsetDp,
        rightContentInsetDp = rightContentInsetDp,
        backgroundTranslationTextSizeSp = backgroundTranslationTextSizeSp,
        backgroundPronunciationTextSizeSp = backgroundPronunciationTextSizeSp,
        inlinePronunciationLayout = inlinePronunciationLayout,
    )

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
