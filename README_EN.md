# LyricKt

[中文](README.md) | English

A native Android lyrics library providing `NativeLyricsView`, a TTML parser, and the `LyricSong` data model, with support for word-by-word sweep, focus scrolling, duets, background vocals, interludes, Ruby annotations, translations, and pronunciations. Available as a Gradle module or AAR.

## Requirements

- `minSdk = 26` (distance blur requires Android 12 / API 31+)
- `compileSdk = 35`
- JDK 17

## Building the AAR

```powershell
.\gradlew.bat :lyrics:assembleRelease
```

On macOS and Linux, run `./gradlew :lyrics:assembleRelease`. The output AAR is written to `lyrics/build/outputs/aar/lyrics-release.aar`.

## Integration

**As a Gradle module**

Copy `lyrics/` into your project, add `include(":lyrics")` to `settings.gradle.kts`, and depend on it from your app module:

```kotlin
dependencies {
    implementation(project(":lyrics"))
}
```

**As an AAR**

Place `lyrics-release.aar` under your app module's `libs/` directory. Local AAR files do not carry transitive dependencies, so declare the required dependencies in the same module:

```kotlin
dependencies {
    implementation(files("libs/lyrics-release.aar"))
    implementation("com.google.budoux:budoux:0.10.5")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}
```

## Line wrapping

ICU identifies line breaks and BudouX analyzes Chinese, Japanese and Thai phrases offline. For runs of Han characters without kana, `LyricSong.language` helps select the Japanese, Simplified Chinese or Traditional Chinese model. Translations are analyzed independently.

Wrapping preserves explicit breaks and minimizes the row count. Among those layouts, main lyrics favor balanced widths, translations favor intact phrases and readings favor spaces. Punctuation carries less weight beside a very short row. Timed lyrics can wrap at a different pause on each repeat. Oversized text and Ruby annotations can also wrap within a column while retaining their original timing.

Call `NativeLyricsView.prepareSong(song)` on a worker thread to prepare breaks before display. Songs set on the UI thread initially use cached breaks or ICU. Once attached, the view finishes phrase analysis in the background and refreshes the layout. If a model is unavailable, the remaining models or ICU handle that language.

Optionally call `lyricsView.setProtectedPhrases(listOf("周杰伦", "New York"))` to keep phrases together when they fit. Matching is exact and case-sensitive. Each call replaces the list for that view. Pass `emptyList()` to clear it.

## Basic Usage

Parse and prepare lyrics off the main thread, then attach the result to `NativeLyricsView` on the main thread. Report playback updates through `syncPlayback(positionMs, playing)` and wire `onSeek` back to your player:

```kotlin
val prepared = withContext(Dispatchers.Default) {
    val song = TtmlLyricsParser.parse(xml, preferredLanguage = "zh-Hans")
    NativeLyricsView.prepareSong(song)
}

val lyricsView = NativeLyricsView(context).apply {
    onSeek = { targetMs -> player.seekTo(targetMs) }
    setPreparedSong(prepared, player.currentPosition, player.isPlaying)
}
container.addView(lyricsView, LayoutParams(MATCH_PARENT, MATCH_PARENT))
```

In Jetpack Compose, host the same `NativeLyricsView` inside `AndroidView`. If your app already has structured lyrics, construct `LyricSong` directly without calling `TtmlLyricsParser`.

For playback synchronization details, the full API reference, theming, and custom typography options, see [lyrics/README_EN.md](lyrics/README_EN.md).

## Acknowledgements

- [AMLL (Apple Music-like Lyrics)](https://github.com/amll-dev/applemusic-like-lyrics): Per-word motion, spring scrolling, interlude dots, highlighting rules, and text layout behavior are adapted from AMLL Core.
- [bezier-easing](https://github.com/gre/bezier-easing): The cubic Bézier solver in `AmllWordMotion.kt` is adapted from bezier-easing.
- [Fantastic-Android](https://github.com/kid141252010/Fantastic-Android)

## License

LyricKt is distributed under the GNU Affero General Public License v3.0 only (`AGPL-3.0-only`). See [LICENSE](LICENSE) for the full text, and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for AMLL adaptation notes and third-party notices.

When distributing a compiled AAR, include the license, third-party notices, and the corresponding source code for that build.
