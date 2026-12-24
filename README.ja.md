<div align="center">

<p><a href="README.md">English</a> • <a href="README.ko.md">한국어</a> • <strong>日本語</strong> • <a href="README.zh-CN.md">简体中文</a> • <a href="README.pt-BR.md">Português</a> • <a href="README.es.md">Español</a> • <a href="README.de.md">Deutsch</a></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**モバイル版 Skydive — あらゆる AI に対応。**  
PC、ADB、root 化、外部サーバー不要でスマートフォン単体で動作する、オープンソースのオンデバイス Android AI エージェントです。

<a href="https://manojdevarajulu.github.io/PocketAgent/">Web サイト</a> •
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest">APK ダウンロード (Android 11+)</a> •
<a href="LICENSE">AGPL-3.0 ライセンス</a>

</div>

---

## Pocket Agent とは？

多くのモバイル AI エージェントは、PC との USB 接続や Python、`adb` が必要です。  
**Pocket Agent はスマートフォン単体で完結します。** 画面上のフローティングバブルやクイック設定タイルから音声・テキストで指示するだけで、Android の `AccessibilityService` を使ってアプリを直接操作します。

---

## 主な特徴

* 🎯 **どのアプリの上からでも即起動**: チャットアプリに切り替える必要はなく、開いている画面の上からバブルをタップして実行できます。
* 🛡️ **決定論的セーフティゲート**: AI モデル側で回避できない Kotlin コードのルールが安全を守ります。
  * 銀行、決済、暗号資産、パスワード管理、システム設定アプリは**デフォルトでブロック**されます。
  * *支払い (Pay)*、*送信 (Send)*、*削除 (Delete)*、*注文 (Order)* など不可逆な操作の前には**必ず確認**を求めます。
  * 画面テキストを非信頼データ境界で囲みプロンプトインジェクションを緩和し、API キーは **Android Keystore AES-256 GCM** で暗号化されます。
* 🔁 **ルートキャッシュ (Route Replay) & 実行レシート (Action Receipt)**: 繰り返しの画面遷移をローカルに安全保存してモデル呼び出しと遅延を削減し、完了後に手順と安全チェック結果のレシートカードを表示します。
* 🔊 **ハンズフリー音声ループ**: 音声でタスクを指示し、読み上げを聞きながら音声で承認できます。
* 🔌 **BYOK（自分の API キーを利用）**: **Gemini**、**Claude (Anthropic)**、**OpenAI**、**Groq**、**DeepSeek**、**OpenRouter**、または HTTPS 対応のローカル **Ollama** に対応しています。

---

## クイックインストール (APK)

> [!IMPORTANT]
> **Play プロテクトで `"セキュリティ保護のためアプリがブロックされました"` と表示される場合があります。**  
> ブラウザ、チャットアプリ、ファイルマネージャー経由で開いた APK が `AccessibilityService` を要求すると、Android により自動的にブロックされることがあります。これは権限に対する一般的なチェックであり、Pocket Agent の問題ではありません。  
> **推奨:** **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)**（`https://github.com/ManojDevarajulu/PocketAgent`）または `adb install -r pocket-agent-v0.2.0.apk` からインストールしてください。  
> **「インストールを続行」が出ない場合:** リリースの SHA-256 チェックサムを確認したうえで、**Play ストア → プロフィール → Play プロテクト → 設定** から **Play プロテクトによるアプリのスキャン** を一時的にオフにし、APK をインストール後すぐにオンに戻してください。

---

## ドキュメント・ライセンス

* 詳細ドキュメント（英語）: [README (English)](README.md) · [アーキテクチャ](docs/ARCHITECTURE.md) · [セキュリティモデル](docs/SECURITY_MODEL.md) · [ベンチマーク](bench/README.md) · [OpenPhoneUse との比較](docs/COMPETITOR_GAP.md)
* ライセンス: [**GNU Affero General Public License v3.0 (AGPL-3.0)**](LICENSE) · [安全および倫理ガイドライン](ACCEPTABLE_USE.md)
