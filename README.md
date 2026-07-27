# うんちジェネレーター

```
人生でいちばんまじめに、いちばんどうでもいいものを作った。
それがこれ。うんち。
```

数字は要らない。ボタンは **ランダム** だけ。  
押すと「う」「ん」「ち」が幾何っぽい模様に並び、**形はそのまま**でアニメする。

常用アニメ **35種**（右回り・虹チェイス・ネオン・**うんちりゅうせいぐん**・ハイパーうんちビーム・だいばくはつ…）  
レア演出は固定2種、確率は **1兆分の1**。

## 1兆分の1（レア固定）

生成のたびに独立抽選（各 `1 / 1,000,000,000,000`）:

| 当たり | 中身 |
|--------|------|
| **EZ DO DANCE** | `💩` がパターン上で踊る（小室哲哉リスペクト） |
| **GAMING** | 虹 chase |

当たったら伝説。当たらなくてもうんちりゅうせいぐんは普通に出る。

## 必要環境

- JDK 17+（作者確認: 25）
- `javac` / `jar` / `java`（`JAVA_HOME` 推奨）

## 起動

```bat
build.bat
run.bat
```

## 利用者向け（exe）

GitHub **Releases** から `Unti-*-windows-x64.zip` を落として展開 → `Unti\Unti.exe`。  
JDK 不要（ランタイム同梱）。

## 配布イメージ（作者用）

```bat
package-exe.bat
```

- `dist\Unti\Unti.exe` … jpackage app-image
- `release-assets\Unti-1.0.0-windows-x64.zip` … リリース添付用

リモート作成後:

```bat
prepare-release.bat
REM リモートを付けてから
publish-release.bat
```

`publish-release.bat` は `git push` + `gh release create` までやる。

## 操作

| 操作 | 効果 |
|------|------|
| **ランダム** / `R` / `Space` | 次の模様 |

ユーザー入力欄なし。コマンドライン引数も受け付けない（渡したら即終了）。

## 構成

```
src/com/unti/generator/   Java 本体（Swing・依存ライブラリなし）
assets/icon.png / .ico    アプリアイコン
build.bat / run.bat
package-exe.bat           exe + zip
prepare-release.bat       タグまで
publish-release.bat       push + gh release（remote 後）
RELEASE_NOTES_v1.0.0.md
```

## ライセンス

見てよい・動かしてよい・fork してさらにうんちにしてよい。

made with うんち and Java
