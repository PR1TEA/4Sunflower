# 4Sunflower

## 简体中文

如果你刚装好 4Sunflower，或许会觉得有些奇怪。明明一篇文章都没导入，书库里怎么就有了一篇？

就是你正在看的这篇。

它和你自己写的 Markdown 文件没什么区别。你可以给它换个分类，加几个标签，当然，也可以把它删掉。

不过，如果你把它删了，退出软件，过一会儿再打开，估计会发现它又回来了。

这是因为 4Sunflower 启动时检查的是「书库里有没有文章」，而不是「你以前有没有看过这篇文章」。所以，只要你先导入一篇自己的文章，再把这篇删掉，它就不会回来了。除非你把自己的文章也删了。

### 关于这几行字

你或许用过 Markdown。即便没用过，下面这行字应该也不难看懂。

```markdown
### 关于这几行字
```

往上翻一点，你会看到一模一样的几个字。只不过前面的三个井号不见了，字也大了一些。

如果你打开目录，还能在那里找到它。

在 4Sunflower 里，负责认出这三个井号的那部分代码叫作 `BlockParser`。至于一段话里哪些字要加粗，哪些是链接，则交给 `InlineParser` 处理。两者都是用 Kotlin 写的。

接下来，Jetpack Compose 把标题和段落显示在屏幕上。目录也用到了刚才认出来的那些标题，倒不必为了做个目录，再把整篇文章读一遍。

说了这么多，其实你刚才已经把这几个小东西都试了一遍。

### 关于文件名

假如你把 `article.md` 改名为 `article-2.md`，再导入一次，书库里会有几篇文章？

一篇。

4Sunflower 会计算文件内容的 SHA-256。改个文件名，里面的东西又没变。倒是你随手改了一个标点符号，重新保存，书库里就会多出一篇文章。

顺便说一句，导入 ZIP 时，算的是整个压缩包的 SHA-256。哪怕正文一个字也没动，重新压缩以后，得到的也可能是另一个文件。

如果你只是想找个地方看自己写的东西，读到这里就够了。回到书库，点一下右上角的「+」，选一篇文章试试吧。

## 繁體中文

剛裝好 4Sunflower，明明什麼都還沒匯入，書庫裡怎麼就有了一篇文章？

就是你正在看的這篇。

你可以替它換個分類、加幾個標籤，當然，也可以把它刪掉。不過，假如書庫裡只剩這一篇，下次啟動時它又會跑回來。

原因很簡單。4Sunflower 檢查的是「書庫裡有沒有文章」，而不是「你以前有沒有看過這篇文章」。先匯入一篇自己的文章，再把這篇刪掉就行了。

### 關於這幾行字

```markdown
### 關於這幾行字
```

往上看一點，同樣的幾個字，前面的三個井字號不見了，字也大了一些。打開目錄，還能在那裡找到它。

認出標題的是 `BlockParser`，段落裡的粗體和連結則由 `InlineParser` 處理。兩者都用 Kotlin 編寫。接下來，Jetpack Compose 負責把它們顯示在螢幕上。目錄沿用剛才辨認出來的標題，不必再讀一次全文。

### 關於檔名

把 `article.md` 改名為 `article-2.md` 再匯入一次，書庫裡會有幾篇文章？

一篇。

4Sunflower 計算的是檔案內容的 SHA-256。改了檔名，內容又沒變。倒是你隨手改了一個標點符號，重新儲存再匯入，書庫裡就會多出一篇文章。

如果匯入的是 ZIP，算的就是整個壓縮檔。即使正文一個字也沒改，重新壓縮後，結果也可能不同。

## English

You’ve just installed 4Sunflower. You haven’t imported a thing. So what’s an article doing in your library?

You’re reading it.

You can give it a category, add a few tags or delete it. If it was the only article in the library, though, you’ll see it again the next time you start the app.

That’s because 4Sunflower asks “Is the library empty?” rather than “Have you read this before?” Import something of your own first, and you can get rid of this one for good. Unless you delete yours as well.

### About these words

```markdown
### About these words
```

Look just above that line. Same words, slightly larger type, three fewer hash marks. Open the table of contents and there they are again.

`BlockParser` recognises the heading. `InlineParser` picks out things like bold text and links within a paragraph. Both are written in Kotlin. Jetpack Compose displays the result. The table of contents uses the headings the parser has already found, so there’s no need to read the whole article again.

### About filenames

Rename `article.md` to `article-2.md` and import it again. How many articles do you have now?

One.

4Sunflower calculates a SHA-256 hash of the file contents. Changing the name makes no difference. Change a comma, on the other hand, and the next import gives you a second article.

For a ZIP, the hash covers the entire archive. You can get a different file just by packing it again, without changing a word of the article.

## 日本語

4Sunflower をインストールしたばかりで、まだ何も読み込んでいないのに、ライブラリに記事が一つあります。

今読んでいる、この記事です。

カテゴリを変えても、タグを付けても、もちろん削除しても構いません。ただし、ほかに記事が一つもないと、次に起動したときにまた出てきます。

起動時に確認しているのは「この記事を読んだことがあるか」ではなく、「ライブラリが空かどうか」だからです。先に自分の記事を一つ読み込んでおけば、この記事を削除しても戻ってきません。自分の記事まで消さなければ、ですが。

### この一行について

```markdown
### この一行について
```

少し上を見てください。同じ文なのに、先頭の `#` が三つとも消えて、字が少し大きくなっています。目次を開くと、そこにも同じ文があります。

見出しを見つけるのは `BlockParser`、文中の太字やリンクを見分けるのは `InlineParser` です。どちらも Kotlin で書かれています。画面への表示は Jetpack Compose の仕事です。目次には先ほど見つけた見出しを使うので、わざわざ全文を読み直す必要はありません。

### ファイル名について

`article.md` を `article-2.md` に改名して、もう一度読み込むと、記事はいくつになるでしょうか。

一つです。

4Sunflower が SHA-256 を計算するのはファイルの中身です。名前を変えても中身は同じです。ところが、句読点を一つ変えて保存し、もう一度読み込むと、記事が二つになります。

ZIP の場合は圧縮ファイル全体が対象です。本文を一文字も変えなくても、圧縮し直しただけで別のファイルになることがあります。
