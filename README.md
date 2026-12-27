# LyricKt

中文 | [English](README_EN.md)

Android 原生歌词组件，提供 `NativeLyricsView`、TTML 解析器和 `LyricSong` 数据模型，支持逐字扫光、焦点滚动、对唱、和声、间奏、Ruby 注音以及译文和音译。可作为 Gradle 模块或 AAR 接入。

## 环境要求

- `minSdk = 26`（距离模糊需要 Android 12 / API 31 及以上）
- `compileSdk = 35`
- JDK 17

## 构建 AAR

```powershell
.\gradlew.bat :lyrics:assembleRelease
```

macOS 和 Linux 运行 `./gradlew :lyrics:assembleRelease`。构建产物在 `lyrics/build/outputs/aar/lyrics-release.aar`。

## 接入方式

**按源码模块接入**

将 `lyrics/` 目录放入宿主工程，在 `settings.gradle.kts` 中加入 `include(":lyrics")`，再在宿主模块的 `build.gradle.kts` 添加依赖：

```kotlin
dependencies {
    implementation(project(":lyrics"))
}
```

**按 AAR 接入**

把 `lyrics-release.aar` 放到宿主模块的 `libs/` 目录。本地 AAR 不携带传递依赖，需要在宿主模块手动加上以下依赖：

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

## 歌词断行

ICU 判断可换行位置，BudouX 离线分析中文、日文和泰文短语。纯汉字片段参考 `LyricSong.language` 选择日文、简中或繁中模型。译文独立分词。

保留显式换行，优先减少行数，再兼顾词组完整和行宽，避免因标点留下过短的行。原文偏向均衡，翻译偏向保留短语，音译偏向空格。逐字歌词优先在词列间换行，同一句的不同唱法可按各自停顿选择断点。单列超宽时，正文和 Ruby 注音也可在列内折行，原有时码保持不变。

在后台线程调用 `NativeLyricsView.prepareSong(song)` 可提前准备断点。主线程直接设置歌曲时先按已有缓存或 ICU 排版，视图挂载后在后台完成短语分析并更新。模型无法加载时，受影响的语言沿用可用模型或 ICU。

可选调用 `lyricsView.setProtectedPhrases(listOf("周杰伦", "New York"))` 保护能放进一行的词组。按原文精确匹配，区分大小写。每次调用替换当前视图的词表，传入 `emptyList()` 清空。

## 基本用法

在后台线程解析并预处理歌词，回到主线程安装到 `NativeLyricsView`。播放状态或进度更新时调用 `syncPlayback(positionMs, playing)`，点击歌词时通过 `onSeek` 触发播放器跳转：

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

Jetpack Compose 页面可以通过 `AndroidView` 挂载同一个 `NativeLyricsView`。如果已有结构化歌词数据，也可以直接构造 `LyricSong` 传入，不经过 TTML 解析器。

完整的播放器同步协议、API 列表、自定义主题和排版参数见 [lyrics/README.md](lyrics/README.md)。

## 致谢

- [AMLL (Apple Music-like Lyrics)](https://github.com/amll-dev/applemusic-like-lyrics)：逐字动效、弹簧滚动、间奏点、行高亮规则和排版逻辑均移植自 AMLL Core。
- [bezier-easing](https://github.com/gre/bezier-easing)：`AmllWordMotion.kt` 中的三次贝塞尔曲线求解参考自该项目。
- [Fantastic-Android](https://github.com/kid141252010/Fantastic-Android)

## 开源许可

本项目以 GNU Affero General Public License v3.0（仅限第 3 版，`AGPL-3.0-only`）分发，完整协议见 [LICENSE](LICENSE)。AMLL 移植来源、修改说明及其他第三方组件许可见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

分发 AAR 时，请同时附带许可证、第三方声明以及该构建对应的完整源码。
