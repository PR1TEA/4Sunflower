# 4Sunflower v0.2.0

**如果你还在用 v0.1.0，先别卸载。**

旧版的签名密钥丢失了。v0.2.0 用的是一把新密钥，包名还是 `dev.pr1tea.foursunflower`。所以，直接点开新版 APK，Android 可能会提示「与现有软件包冲突」。用 ADB 覆盖安装时，对应的错误通常是 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`。

安装失败不会清掉旧书库。**卸载旧版才会。** 两个正式版也不能同时安装。

## 从 v0.1.0 搬过来

1. 打开旧版，在「设置」里导出书库，把 ZIP 存到「下载」目录或电脑上，不要放在应用自己的目录里。
2. 确认导出成功，压缩包能打开，里面有 `manifest.json`、`foursunflower.db`，以及 `library/` 下的文章副本。备份有问题就先保留旧版。
3. 卸载旧版，再安装 [4Sunflower-v0.2.0.apk](4Sunflower-v0.2.0.apk)。这是一次全新安装，第一次打开时书库里只有内置示例文章。
4. 进入新版「设置」，选择「导入备份」，打开刚才的 ZIP。**恢复会替换整个书库，不会合并。** 先恢复，再导入新文章。确认文章、分类和标签都在以后，再处理旧备份。

旧备份不包含阅读位置、字号、行距、主题和应用内语言设置。卸载应用不会动你自己保留的原始文件。不过，如果某篇文章只剩书库里的那一份，又没有备份，卸载后就找不回来了。

## 第一次安装

直接打开 APK，按 Android 的提示安装即可。也可以在本目录下运行：

```sh
adb install 4Sunflower-v0.2.0.apk
```

以后使用这把新密钥签名、包名相同且版本号更高的正式版，可以直接覆盖 v0.2.0，不用再卸载一次。

## 这次改了什么

以前，正文里写了 `![图片](./xxx.jpg)`，只把 Markdown 文件交给阅读器，旁边的 `xxx.jpg` 并不会跟着过来。现在可以把它们一起压缩成 ZIP，从书库右上角的「+」导入。

根目录放一篇 Markdown。图片可以放在根目录或子目录，支持 JPEG、PNG、WebP 和 GIF，按静态图片显示。可选的 `metadata.json` 可以写标题、作者、日期、分类和标签。纯文字的文章照旧直接导入就行了。

新版导出的书库备份改用了 `.4sbackup` 后缀。**一篇文章用「+」导入，整个书库从「设置」恢复。** 旧版的 ZIP 备份也从「设置」恢复，不用改名。

书库的明暗配色、搜索框、筛选按钮和文章卡片也做了调整。内置示例文章仍有四种语言，只保留了文字。

## 基本信息 / Release information

| 项目 / Item | 信息 / Details |
| --- | --- |
| 发布日期 / Date | 2026-12-19 |
| APK | `4Sunflower-v0.2.0.apk` |
| 大小 / Size | 3,672,788 bytes (3.50 MiB) |
| 版本 / Version | `0.2.0` (versionCode 4) |
| Package ID | `dev.pr1tea.foursunflower` |
| 最低系统版本 / Minimum | Android 12 (API 31) |
| Target SDK | 37 |
| License | [GNU GPL v3.0](../../LICENSE) |

## 校验 / Verification

```sh
sha256sum -c SHA256SUMS.txt
apksigner verify --verbose --print-certs 4Sunflower-v0.2.0.apk
```

```text
APK SHA-256:
9585eb459ff5e454d9c896acfac4464002d153cba0534976053133371dc254ab

APK Signature Scheme v3 · RSA 4096
CN=PR1TEA, OU=4Sunflower, O=PR1TEA, C=TW

Certificate SHA-256 (v0.2.0):
89ba10c03fc7f6a0865e3de0411a2de2592e5af7b5cc4ad5f37a4fe579b69084

Previous certificate SHA-256 (v0.1.0):
a0af242adc5e879445d7ae3fbb98539bb389fb5a3ec341ad0ba6b29aaf727063
```

## 隐私与限制

应用不申请网络或存储权限。书库和数据库不参加 Android 的系统备份和设备迁移。图片只从同一篇文章的 ZIP 中读取，不会从网上下载。正文上限 10 MiB，ZIP 压缩前后均不得超过 64 MiB。完整格式见 [README](../../README.md)。

---

## English

**If you’re using v0.1.0, back up before uninstalling.** The old signing key was lost. The package name hasn’t changed, but the certificate has. Android will refuse an in-place update, usually with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. The two releases cannot coexist. A rejected install leaves the old library intact. Uninstalling deletes it.

1. Export your library in the old app’s Settings. Save the ZIP in Downloads or on a computer, outside the app’s private storage.
2. Check that the ZIP opens and contains `manifest.json`, `foursunflower.db` and your articles under `library/`. If the backup is incomplete, keep the old app installed.
3. Uninstall v0.1.0 and install the [new APK](4Sunflower-v0.2.0.apk). New users can simply install it. A fresh library starts with the built-in article.
4. Restore the old ZIP in Settings, not with **+**. Restore replaces the library, so do this before importing new articles. Keep your backup until you’ve checked the restored library.

The backup includes articles, categories and tags, but not reading positions, font size, line spacing, theme or in-app language preferences. Original files outside the app are unaffected. Later releases signed with the new key can update v0.2.0 in place.

### What changed

Use **+** to import a ZIP containing one Markdown file at the root, local images and optional `metadata.json` with title, author, date, category and tags. JPEG, PNG, WebP and GIF display as still images. Plain Markdown still works on its own. The reader does not fetch remote images.

New library backups use `.4sbackup`. Restore these and legacy backup ZIPs in Settings. The library also has updated light and dark colours, search, filters and article cards. The multilingual sample is now text-only.

The app requests neither network nor storage permissions. Its library and database are excluded from Android system backup and device transfer. Markdown is limited to 10 MiB and ZIPs to 64 MiB both packed and unpacked.

Copyright (C) 2026 PR1TEA. Released under the [GNU GPL v3.0](../../LICENSE), without warranty.
