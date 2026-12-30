> 献给我最爱的人。
>
> Dedicated to the person I love most.

# 4Sunflower

[简体中文](#简体中文) · [English](#english)

## 简体中文

4Sunflower 是一款用来在 Android 手机上看 Markdown 文件的软件。

你现在看的这个文件就叫 `README.md`。如果你是在 GitHub 上看到它的，估计很少会想到，自己还需要专门装个软件来看这东西。

确实没什么必要。

不过，假如你把这个文件下载到手机上，过了几个月，又想找出其中的某一段话，你大概得先想想，当时把它放在哪儿了。

要是你下载了十几个 `README.md`，事情就更有意思了。

4Sunflower 有个书库。导入文章时，它会把文件复制一份，看看里面有没有标题，再把文章放进书库。原来的文件叫什么，放在哪儿，都不用改。以后想看，按标题或原来的文件名搜一下就行了。

至于写文章，用你喜欢的文本编辑器就好。4Sunflower 只负责读。

### 关于书库

回到书库，点右上角的「+」，选一个 `.md`、`.markdown` 或 `.mdx` 文件。你也可以从文件管理器里选择「打开方式」，或者直接把文件分享给 4Sunflower。

长按一篇文章，可以给它分个类，再加几个标签。一篇文章只能放进一个分类，标签倒是可以有好几个。删掉分类，里面的文章会回到「未分类」。

书库里可以按最近阅读、导入时间或标题排序。打开文章，目录里列的是正文里的标题。字号和行距可以自己调，读到哪里也会记下来。

有件事得说清楚。既然导入的是副本，你在别的地方改了原文，书库里的那一份自然也不会跟着变。再导入一次，改过的文章和原来那篇会同时留在书库里。反过来，如果只改了文件名，内容没动，打开的还是原来那篇。

源码版还可以把书库里的文章发给别人。长按文章，选「分享文章」，或者在阅读时点右上角的分享按钮。导入的是 Markdown，发出去的就是那份 Markdown。导入的是 ZIP，图片和包里的 `metadata.json` 也会一起发出去。后来在书库里改的分类和标签不会写回文件。

### 文章里有图片怎么办？

比如，正文里有这么一行：

```markdown
![图片](./xxx.jpg)
```

`./xxx.jpg` 的意思是，去这篇文章所在的目录里找一个叫 `xxx.jpg` 的文件。

问题在于，你用 Android 的文件选择器选中 `article.md`，交给阅读器的也就只有这个文件。至于它旁边的 `xxx.jpg`，阅读器并没有拿到。

所以，把它们一起压缩成一个 ZIP，再从书库里导入就行了。

```text
article.zip
├── article.md
├── xxx.jpg
└── metadata.json
```

要压缩的是这几个文件，不要把外面那层文件夹也压进去。正文放在根目录，文件名随意，只能有一篇。图片可以放在子目录里，比如 `images/xxx.jpg`，正文里对应写成 `![图片](./images/xxx.jpg)`。

至于 `metadata.json`，如果你觉得每次导入文章以后，还要在手机上一个一个地加标签很麻烦，可以把这些东西事先写好。

```json
{
  "title": "4Sunflower",
  "author": "PR1TEA",
  "tags": ["Markdown", "Android"]
}
```

这就是[内置文章](app/src/main/res/raw/sample_tech_stack.md)用的[元数据](app/src/main/res/raw/sample_metadata.json)。还可以写 `date` 和 `category`，两者都是字符串。作者和日期显示在正文开头，同名的分类和标签会直接复用。没写 `title`，就用正文里找到的第一个标题，再找不到就用文件名。

当然，整个 `metadata.json` 都可以不要。只想看一篇纯文字的文章，连 ZIP 也用不着。

几个具体的限制：

- 正文用 UTF-8，最多 10 MiB。ZIP 压缩前后都不能超过 64 MiB，最多 512 项。元数据最多 64 KiB，单篇最多导入 32 个标签。
- 图片支持 JPEG、PNG、WebP 和 GIF，按静态图片显示。只读压缩包内的相对路径，不去网上下载。找不到图片时显示替代文字。
- 去重时算的是整个文件的 SHA-256。重新压缩同一篇文章，得到的 ZIP 不一定和原来的一样。

### 关于备份

如果你打算换手机，记得先去「设置」里导出书库，把得到的 `.4sbackup` 文件带到新手机上，再从「设置」里恢复。

**恢复会替换现在的书库，不会把两个书库合在一起。** 如果新手机上也有想保留的文章，先另做一份备份。

文章用的 ZIP 和书库备份，里面装的东西不一样。前者是一篇文章和它用到的文件，后者还有整个书库的数据库，里面记着分类、标签以及它们和文章的关系。旧版导出的 ZIP 备份依然从「设置」里恢复。

4Sunflower 不申请网络权限。书库和数据库放在应用的私有目录里，也不参与 Android 的系统备份和设备迁移。卸载应用会清掉这些副本，不会动你原来的文件。

### 下载和安装

需要 Android 12 或更高版本。界面有简体中文、繁體中文、English 和日本語，可以跟随系统，也可以在设置里单独选。浅色和深色模式也一样。

**如果手机上还装着 v0.1.0，先别卸载。** 旧版的签名密钥丢失了。v0.2.0 沿用了原来的包名，但换了签名。Android 会拒绝覆盖安装，两个正式版也不能并存。安装被拒绝不会清掉旧书库，卸载旧版才会。

1. 在旧版「设置」里导出书库，把 ZIP 存到「下载」目录或电脑上。确认备份成功、文件可读，再卸载旧版。
2. 安装 [4Sunflower v0.2.0](releases/v0.2/4Sunflower-v0.2.0.apk)。第一次使用可以直接从这一步开始。
3. 要找回旧书库，进新版「设置」导入刚才的 ZIP。不要用书库里的「+」。恢复会替换整个书库，所以先恢复，再导入新文章。

旧备份包含文章、分类和标签，不含阅读位置、字号、行距、主题和应用内语言设置。卸载不会删除你自己保留的原始文件。详情见[发行说明](releases/v0.2/4Sunflower-v0.2.0-Release-Notes.md)和 [SHA-256 校验文件](releases/v0.2/SHA256SUMS.txt)。

```sh
adb install releases/v0.2/4Sunflower-v0.2.0.apk
```

### 如果你想改一改

比如，你想知道这篇文章里那些井号、星号和方括号到底是怎么变成标题、粗体和链接的，可以从 [markdown](app/src/main/java/dev/pr1tea/foursunflower/markdown) 看起。`BlockParser` 逐行处理标题、段落、列表、引用和代码块，`InlineParser` 再处理一段话里面的东西。两者都是纯 Kotlin，改完不用接手机就能跑解析测试。

如果你嫌标题太大，倒是用不着翻解析器的代码。负责把它们显示在屏幕上的是 [ui/markdown](app/src/main/java/dev/pr1tea/foursunflower/ui/markdown) 和 [ui/reader](app/src/main/java/dev/pr1tea/foursunflower/ui/reader)。这里用的是 Jetpack Compose 和 Material 3，没有 WebView。文章里的图片按显示尺寸从 ZIP 里读取，不另外解压一份。

再往下是 [data](app/src/main/java/dev/pr1tea/foursunflower/data)。文件副本放在 `filesDir/library/`，Room 管理文章、分类、标签和关联。导入看 `files/` 和 `repository/`，备份看 `backup/`。应用入口是 [MainActivity.kt](app/src/main/java/dev/pr1tea/foursunflower/MainActivity.kt)。

构建使用 JDK 25、Android SDK 37 和仓库自带的 Gradle 9.6.0 Wrapper。AGP、Kotlin、KSP、Room 等依赖的版本在 [libs.versions.toml](gradle/libs.versions.toml) 里。

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

Debug 和正式版的包名不同，可以同时安装。`assembleRelease` 生成的是未签名的 APK。要覆盖安装已发布的正式版，需要使用同一把发布密钥签名。

接上测试设备后，可以运行 `./gradlew :app:connectedDebugAndroidTest`。这条命令结束时会卸载测试用的应用。如果你在 Debug 版里也存了文章，先备份，或者手动运行：

```sh
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w dev.pr1tea.foursunflower.debug.test/androidx.test.runner.AndroidJUnitRunner
```

还有些东西目前读不了，比如 HTML 区块、表格、脚注、任务列表和缩进式嵌套列表。文件管理器如果没报对文件类型，分享菜单里也可能找不到 4Sunflower。这时候从书库里选文件就好。

## English

4Sunflower is a Markdown reader for Android.

The file you’re reading is called `README.md`. If you’re looking at it on GitHub, you’re probably wondering why you’d install an app just to read it.

You probably wouldn’t.

Download it to your phone, though, and try to find a particular paragraph a few months later. First you have to remember where you put the file. It gets a little more interesting if you have a dozen files called `README.md`.

4Sunflower keeps a library. It copies the file, looks for a heading and lets you search by title or original filename. You can leave the original where it is and carry on writing in whichever editor you like.

### Reading and organising articles

Tap **+** in the library to choose a `.md`, `.markdown` or `.mdx` file. You can also use **Open with** or **Share** in a file manager. If the app doesn’t appear there, try the library picker.

Long-press an article to give it one category and any number of tags. Deleting a category leaves its articles uncategorised. Sort the library by last read, import time or title. The reader builds a table of contents from headings, remembers your place and lets you adjust type size and line spacing.

The copy in your library won’t change when you edit the original. Import the edited file and you’ll have both versions. Rename it without changing a byte and you’ll get the existing one back.

In builds from source, long-press an article and choose **Share article**, or tap the share icon in the reader. Android shares the library copy in its original format. A ZIP includes its images and any `metadata.json` it came with. Changes to categories and tags in the library stay on your device.

### What about pictures?

`![Image](./xxx.jpg)` tells the reader to look for `xxx.jpg` next to the article. If you select just `article.md` in Android’s file picker, that’s the only file the reader gets.

Zip the files together and import the ZIP with **+**. Put exactly one UTF-8 Markdown file at the root, without a surrounding folder. Images can sit next to it or in subdirectories such as `images/`. Use `![Image](./images/xxx.jpg)` for the latter.

An optional `metadata.json` at the root can save you the trouble of typing tags on your phone. Here’s the [actual file](app/src/main/res/raw/sample_metadata.json) used by the [built-in article](app/src/main/res/raw/sample_tech_stack.md). All fields are optional. `title` falls back to the first heading, then the filename. `author` and `date` appear at the start of the article. `category` and `tags` reuse existing names.

- Markdown: 10 MiB. ZIP: 64 MiB both packed and unpacked, up to 512 entries. Metadata: 64 KiB and up to 32 tags per import.
- JPEG, PNG, WebP and GIF display as still images. Only relative paths inside the archive are read. Missing or unreadable images fall back to alternate text.
- The SHA-256 covers the whole file. Packing the same article twice can produce two different ZIPs.

### Moving to another phone

Export a `.4sbackup` file in Settings, copy it to the other phone and restore it in Settings. **Restoring replaces the library. It doesn’t merge two libraries.** Legacy ZIP backups also go through Settings, not the article picker.

The app doesn’t request network access. Its private library and database are excluded from Android backup and device transfer. Uninstalling removes the copies, not the originals.

### Installing and building

You’ll need Android 12 or later. The interface supports English, Simplified Chinese, Traditional Chinese and Japanese. Language and light or dark mode can follow the system or be set in the app.

**If you have v0.1.0, back up before uninstalling it.** The original signing key was lost. The package name is unchanged, so Android refuses an in-place update and the two releases cannot coexist. A rejected update leaves your library intact. Uninstalling deletes the private copy.

Export the old library in Settings. Save its ZIP in Downloads or on a computer and check that it opens before uninstalling v0.1.0. Install the signed [v0.2.0 APK](releases/v0.2/4Sunflower-v0.2.0.apk), then restore the ZIP in Settings, not with **+**. Do this before importing new articles: restore replaces the library. The backup includes articles, categories and tags, but not reading positions or preferences. New users can install the APK directly.

See the [release notes](releases/v0.2/4Sunflower-v0.2.0-Release-Notes.md) and [checksums](releases/v0.2/SHA256SUMS.txt). To build from source, use JDK 25, Android SDK 37 and the included Gradle wrapper.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:assembleRelease
```

The device test task uninstalls the debug app afterwards. Back up any debug library you want to keep. Debug and release builds have separate package names. The release build is unsigned.

If you want to change what counts as a heading, start in `markdown/`. If you just want headings to be smaller, look in `ui/markdown/` and `ui/reader/`. The parser is pure Kotlin. Jetpack Compose and Material 3 render the article without a WebView. `data/` handles imports, Room and backups. Dependencies are listed in [libs.versions.toml](gradle/libs.versions.toml).

HTML blocks, tables, footnotes, task lists and indented nested lists aren’t supported.

## 许可证 / License

Copyright (C) 2026 PR1TEA

4Sunflower 是自由软件，按 [GNU General Public License v3.0](LICENSE) 发布，不提供任何担保。

You may redistribute and modify 4Sunflower under the [GNU General Public License v3.0](LICENSE). It comes without warranty.

Kotlin, AndroidX, Jetpack Compose, Material 3, Room, Gradle, the Android Gradle Plugin and KSP remain under their respective Apache 2.0 licenses. The UI icons and built-in article are original to this project. The launcher icons are generated by [generate_launcher_icons.py](tools/generate_launcher_icons.py).

Android, Google Play and the Google Play logo are trademarks of Google LLC. This app is not affiliated with, endorsed by or sponsored by Google.
