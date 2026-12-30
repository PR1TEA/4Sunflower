# 4Sunflower v0.3.0

**正在用 v0.2.0 的话，直接安装 [4Sunflower-v0.3.0.apk](4Sunflower-v0.3.0.apk) 就好。** 这次沿用了同一把签名密钥。第一次打开时，应用会自动升级书库，原来的文章、分类和标签都会保留。

## 这次改了什么

### 在文章旁边写几句话

读到想记下来的地方，点右上角的铅笔，选「标注文字」，再点一段正文。默认选中整段。如果只想标出一句，长按文字，拖动选区两端。留空批注就只高亮，写下想法再保存就是一条批注。也可以选「全文笔记」，不用先挑一句话。

点高亮文字或从批注列表打开记录，可以修改、署名或删除。一次选区限于一个文本块。书库里的原文件始终不变。

底部多了一个「批注」页。即使把文章删了，引用和笔记也还在这里。重新导入相同文件，它们会回到原文里。改文件名没关系，多一个换行就算另一篇。ZIP 按整个压缩包的 SHA-256 识别，重新打包也可能让批注失去关联。

### 把文章和批注分开发

- **发文章**：在书库长按文章，选「分享文章」，也可以点阅读器右上角的分享按钮。Markdown 按原格式发送。ZIP 里的图片和原有的 `metadata.json` 都会一起发出去，后来写的批注不会附带出去。
- **发批注**：在批注列表点「导出」，勾选需要的条目，再点「分享批注」。对方在「批注」页导入 `.4snote` 即可。文件含选中的引文、笔记和署名，没有整篇文章也能先读批注。重复导入同一条批注会保留本地版本。
- **留一份阅读笔记**：选择 Markdown，导出一份普通的 `.md`。如果还想在 4Sunflower 里恢复原文位置，请保存 `.4snote`。

## 安装与备份

第一次安装可以直接打开 APK。从 v0.2.0 升级也可以在本目录下运行：

```sh
adb install -r 4Sunflower-v0.3.0.apk
```

**如果还在用 v0.1.0，先别卸载。** 这个版本的签名不同。请先在旧版「设置」里导出书库，把 ZIP 放到「下载」目录或电脑上，确认能打开且文章齐全，再卸载旧版、安装 v0.3.0，从「设置」恢复旧备份。详见 [v0.2.0 的迁移说明](../v0.2/4Sunflower-v0.2.0-Release-Notes.md)。

新导出的 `.4sbackup` 包含全部批注，包括还没找到原文的笔记。**恢复备份会替换整个书库和全部批注。** 旧备份里没有批注，恢复前请先导出要保留的内容。单独导入 `.4snote` 时会合并条目。

## 基本信息 / Release information

| 项目 / Item | 信息 / Details |
| --- | --- |
| 发布日期 / Date | 2026-12-30 |
| APK | `4Sunflower-v0.3.0.apk` |
| 大小 / Size | 3,902,332 bytes (3.72 MiB) |
| 版本 / Version | `0.3.0` (versionCode 5) |
| Package ID | `dev.pr1tea.foursunflower` |
| 最低系统版本 / Minimum | Android 12 (API 31) |
| Target SDK | 37 |
| License | [GNU GPL v3.0](../../LICENSE) |

## 校验 / Verification

```sh
sha256sum -c SHA256SUMS.txt
apksigner verify --verbose --print-certs 4Sunflower-v0.3.0.apk
```

```text
APK SHA-256:
965f27e7eb055a84897ea5373bda44712175095270bb887848b821718d4489cb

APK Signature Scheme v3 · RSA 4096
CN=PR1TEA, OU=4Sunflower, O=PR1TEA, C=TW

Certificate SHA-256 (v0.3.0 / v0.2.0):
89ba10c03fc7f6a0865e3de0411a2de2592e5af7b5cc4ad5f37a4fe579b69084

Previous certificate SHA-256 (v0.1.0):
a0af242adc5e879445d7ae3fbb98539bb389fb5a3ec341ad0ba6b29aaf727063
```

## 隐私与限制

4Sunflower 不申请网络或存储权限。书库和数据库不参加 Android 系统备份和设备迁移。`.4snote` 是明文 JSON，分享前请检查引文和署名。单份批注文件上限 8 MiB、10,000 条记录。正文上限 10 MiB，ZIP 压缩前后均不得超过 64 MiB。详见 [README](../../README.md)。

---

## English

**Updating from v0.2.0?** Install [4Sunflower-v0.3.0.apk](4Sunflower-v0.3.0.apk) directly. Both releases use the same signing certificate. The app upgrades the library on first launch and keeps your articles, categories and tags. New users can install the same APK.

**If you still use v0.1.0, back up before uninstalling.** The signing key changed after that version. Export the library in Settings, save the ZIP outside the app and check its contents. Only then uninstall v0.1.0, install v0.3.0 and restore the ZIP in Settings.

### What changed

Tap the pencil in the reader, choose **Mark text** and tap a passage. Long-press to adjust the selection within one text block. Leave the comment empty to highlight the passage, or add a comment and optional signature. Choose **Article note** to write about the whole article.

The **Notes** tab keeps your quotes and comments even after you delete an article. Reimporting the identical file reconnects them. Renaming a file is fine. Changing a line ending or repacking a ZIP can change the SHA-256 of the whole file and leave the notes detached.

- **Share an article** from the reader or by long-pressing it in the library. Markdown keeps its original format. ZIPs include their original images and metadata. Your annotations stay private.
- **Share annotations** by choosing **Export**, selecting entries and tapping **Share**. Import the resulting `.4snote` file in **Notes**, even without the original article. Existing IDs keep their local edits.
- **Export Markdown** for a readable copy of your notes. Keep a `.4snote` file to restore highlights in the reader.

### Backups and privacy

New `.4sbackup` files include all annotations. **Restoring a library replaces all articles and notes, including detached notes.** Older backups contain no annotations. Export anything you want to keep before restoring.

The app requests neither network nor storage permissions. Its library and database are excluded from Android system backup and device transfer. A `.4snote` file contains plain-text JSON, including selected quotes and signatures. The limit is 8 MiB and 10,000 entries per file. Markdown is limited to 10 MiB and ZIPs to 64 MiB both packed and unpacked.

Copyright (C) 2026 PR1TEA. Released under the [GNU GPL v3.0](../../LICENSE), without warranty.
