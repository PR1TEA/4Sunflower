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

至于写文章，用你喜欢的文本编辑器就好。批注可以直接写在 4Sunflower 里。

### 下载和安装

[下载 4Sunflower](https://github.com/PR1TEA/4Sunflower/releases)

需要 Android 12 或更高版本。第一次用，或者已经装了 v0.2.0，直接安装就行。

**还在用 v0.1.0 的话，先别卸载。** 那一版的签名密钥丢了，没法直接升级。先在「设置」里导出书库，把 ZIP 存到「下载」目录或电脑上。确认备份能打开、文章都在，再卸载旧版，安装新版，从「设置」里导入备份。

界面支持简体中文、繁體中文、English 和日本語。语言和明暗主题可以跟随系统，也可以自己选。

### 关于书库

点书库右上角的「+」，选一个 `.md`、`.markdown` 或 `.mdx` 文件。也可以从文件管理器里选「打开方式」，或者把文件分享给 4Sunflower。

长按文章，可以给它分个类，加几个标签。书库按最近阅读、导入时间或标题排序。阅读时可以看目录、调字号和行距，读到哪里也会记下来。

书库里放的是副本。你在别处改了原文，书库里那份不会跟着变。再导入一次，两篇都会留下。要是只改了文件名，打开的还是原来那篇。

目前还不支持表格、脚注、任务列表、HTML 区块和缩进式嵌套列表。

### 批注和分享

点阅读器右上角的铅笔，选「标注文字」，再点一段正文。默认选中整段，长按可以在段内调整范围。留空点「高亮」，写了批注就点「保存」。想给整篇文章写点东西，选「全文笔记」。

再点铅笔，可以查看、修改或删除批注，点「定位」回到原文。底部「批注」页能看到所有文章的批注。

**删了文章，批注和引文还在。** 导入同一份文件，批注就会回到原处。认的是整个文件的 SHA-256，改名没关系，多敲一个回车或重新打包 ZIP，倒可能认不出来了。

- **发文章**，长按文章选「分享文章」，或点阅读器右上角的分享按钮。导入的是什么文件，发出去的就是什么文件，不会附带你写的批注。
- **发批注**，在批注列表点「导出」，勾选要发的条目，点「分享批注」。对方在「批注」页点「导入 .4snote」，没有原文也能看。重复导入同一条批注时保留本地版本。
- **存阅读笔记**，导出时选 Markdown。以后还想导回去，就选 `.4snote`。它是明文 JSON，含引文、笔记和署名。每份限一篇文章、10,000 条记录、8 MiB。

### 文章里有图片怎么办？

正文里写了 `![图片](./xxx.jpg)`，你却只选了 `article.md`，旁边的 `xxx.jpg` 自然不会跟着过来。把它们一起压成 ZIP，再从书库导入就行了。

```text
article.zip
├── article.md
├── xxx.jpg
└── metadata.json
```

根目录只能放一篇 Markdown，别把外面那层文件夹也压进去。图片可以放在子目录里，比如 `images/xxx.jpg`，正文里就写 `![图片](./images/xxx.jpg)`。

`metadata.json` 可以不要。要是嫌在手机上加标签麻烦，可以像[内置文章](app/src/main/res/raw/sample_tech_stack.md)那样，事先把[这几行](app/src/main/res/raw/sample_metadata.json)写好。

```json
{
  "title": "4Sunflower",
  "author": "PR1TEA",
  "tags": ["Markdown", "Android"]
}
```

还可以写 `date` 和 `category`。作者和日期显示在正文开头。同名的分类和标签会直接复用。没写 `title` 就用正文里的第一个标题，再找不到就用文件名。

- 正文用 UTF-8，最多 10 MiB。ZIP 压缩前后均不得超过 64 MiB，最多 512 项。元数据最多 64 KiB，单篇最多导入 32 个标签。
- JPEG、PNG、WebP 和 GIF 按静态图片显示。只读 ZIP 里的相对路径，不从网上下载。

### 关于备份

换手机前，在「设置」里点「导出书库」。把 `.4sbackup` 带到新手机上，点「设置」里的「导入备份」。旧版的 ZIP 备份也从这里导入。

备份里有文章、分类、标签和全部批注，包括找不到原文的批注。阅读位置和应用设置不在里面。

**恢复会替换整个书库。** 旧版备份里没有批注，恢复后，手机上原有的批注也会消失。想留下的，先单独导出。

4Sunflower 不申请网络权限。书库和数据库不参与 Android 系统备份和设备迁移。卸载应用会清掉书库和批注，不会动你自己保留的原始文件。

### 如果你想改一改

想知道井号、星号和方括号是怎么变成标题、粗体和链接的，可以从 [markdown](app/src/main/java/dev/pr1tea/foursunflower/markdown) 看起。如果只是嫌标题太大，看 [ui/markdown](app/src/main/java/dev/pr1tea/foursunflower/ui/markdown) 和 [ui/reader](app/src/main/java/dev/pr1tea/foursunflower/ui/reader) 就好。批注的显示和文件格式分别在 [ui/notes](app/src/main/java/dev/pr1tea/foursunflower/ui/notes) 和 [NoteFile.kt](app/src/main/java/dev/pr1tea/foursunflower/data/files/NoteFile.kt)。

构建用 JDK 25、Android SDK 37 和仓库自带的 Gradle Wrapper。依赖版本见 [libs.versions.toml](gradle/libs.versions.toml)。

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

开好一个模拟器，运行 [`./tools/run-debug.sh`](tools/run-debug.sh) 就能安装并启动 4Sunflower Dev。要装到手机上，给脚本传入 `adb devices` 列出的设备序列号。Dev 和正式版各有自己的书库。`assembleRelease` 生成的 APK 未签名。

设备测试建议用专门的模拟器。`connectedDebugAndroidTest` 结束时会卸载测试应用。要保留 Dev 里的书库，先备份，或手动运行下面的命令，记得换成自己的模拟器序列号。

```sh
serial=emulator-5554
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
adb -s "$serial" install -r -t app/build/outputs/apk/debug/app-debug.apk
adb -s "$serial" install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s "$serial" shell am instrument -w dev.pr1tea.foursunflower.debug.test/androidx.test.runner.AndroidJUnitRunner
```

## English

4Sunflower is a Markdown reader for Android.

The file you’re reading is called `README.md`. If you’re looking at it on GitHub, you’re probably wondering why you’d install an app just to read it.

You probably wouldn’t.

Download it to your phone, though, and try to find a particular paragraph a few months later. First you have to remember where you put the file. It gets a little more interesting if you have a dozen files called `README.md`.

4Sunflower keeps a library. It copies the file, looks for a heading and lets you search by title or original filename. You can leave the original where it is and carry on writing in whichever editor you like.

### Download and installation

[Download 4Sunflower](https://github.com/PR1TEA/4Sunflower/releases)

Requires Android 12 or later. Install the APK directly if you’re new to 4Sunflower or updating from v0.2.0.

**Still on v0.1.0? Back up before uninstalling.** The original signing key was lost, so Android won’t accept an in-place update. Export your library in Settings, save the ZIP in Downloads or on a computer and check that your articles are there. Then uninstall the old version, install v0.3.0 and restore the ZIP in Settings.

The interface supports English, Simplified Chinese, Traditional Chinese and Japanese. Language and light or dark mode can follow the system.

### The library

Tap **+** to import a `.md`, `.markdown` or `.mdx` file, or use **Open with** or **Share** in a file manager. Long-press an article to assign a category and tags. Sort by last read, import date or title. The reader builds a table of contents from headings, remembers your place and lets you adjust type size and line spacing.

Edit the original and import it again, and you’ll have both versions. Just rename it and you’ll get the existing copy back.

Tables, footnotes, task lists, HTML blocks and indented nested lists aren’t supported.

### Notes and sharing

Tap the pencil, choose **Mark text** and tap a paragraph. Long-press to adjust the selection within it. Leave the comment blank for a highlight, or choose **Article note** to write about the whole article.

Tap the pencil again to edit or delete notes or jump to a passage. The **Notes** tab keeps all your notes and quotes, even after you delete an article. Import the identical file to reconnect them. The app checks the SHA-256 of the whole file, so adding a newline or repacking a ZIP can break the match.

- **Share an article** from the reader or by long-pressing it in the library. You send the original file without your annotations.
- **Share notes** by tapping **Export**, selecting entries and tapping **Share**. The recipient can choose **Import .4snote** in **Notes** without having the article. Importing a note again keeps the local version.
- **Save a copy** as Markdown for reading or `.4snote` for reimport. A `.4snote` file contains plain JSON with quotes, comments and signatures. Each file covers one article, up to 10,000 entries and 8 MiB.

### Pictures

If you select only `article.md`, the reader won’t get the `xxx.jpg` next to it. Zip them together and import the ZIP with **+**. Put exactly one Markdown file at the root. Images can go in subdirectories if the paths match, for example `![Image](./images/xxx.jpg)`.

The optional [metadata.json](app/src/main/res/raw/sample_metadata.json) can specify a title, author, date, category and tags. Without a title, the reader uses the first heading or the filename.

- UTF-8 Markdown up to 10 MiB. ZIP up to 64 MiB both packed and unpacked, with at most 512 entries. Metadata up to 64 KiB and 32 tags.
- JPEG, PNG, WebP and GIF display as still images. The reader only loads relative paths inside the ZIP.

### Backups

In **Settings**, choose **Export library**. Move the `.4sbackup` file to the other phone and choose **Import backup**. Older backup ZIPs go through Settings too.

Backups include articles, categories, tags and all notes, including those without an article. Reading positions and preferences stay on the phone. **Restoring replaces the entire library, including your notes.** Export notes separately before restoring an older backup that has none.

The app requests no network access. Android system backup and device transfer exclude the library and database. Uninstalling deletes local copies and notes but leaves your original files alone.

### Building

Use JDK 25, Android SDK 37 and the included Gradle wrapper. See the [build and test commands](#如果你想改一改) and [dependency versions](gradle/libs.versions.toml).

Start one emulator and run [`./tools/run-debug.sh`](tools/run-debug.sh) to install and launch 4Sunflower Dev. For a phone, pass its serial number from `adb devices`. Dev has its own library. Use a dedicated emulator for `connectedDebugAndroidTest`, which uninstalls the test apps afterwards. The release build is unsigned.

## 许可证 / License

Copyright (C) 2026 PR1TEA

4Sunflower 是自由软件，按 [GNU General Public License v3.0](LICENSE) 发布，不提供任何担保。

You may redistribute and modify 4Sunflower under the [GNU General Public License v3.0](LICENSE). It comes without warranty.

Kotlin, AndroidX, Jetpack Compose, Material 3, Room, Gradle, the Android Gradle Plugin and KSP remain under their respective Apache 2.0 licenses. The UI icons and built-in article are original to this project. The launcher icons are generated by [generate_launcher_icons.py](tools/generate_launcher_icons.py).

Android, Google Play and the Google Play logo are trademarks of Google LLC. This app is not affiliated with, endorsed by or sponsored by Google.
