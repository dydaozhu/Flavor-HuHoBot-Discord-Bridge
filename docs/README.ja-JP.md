# Flavor-HuHoBot-Discord-Bridge

[中文](README.zh-CN.md) | [English](../README.md) | [日本語](README.ja-JP.md) | [Русский](README.ru-RU.md)

**Paper サーバーのための Discord ネイティブ操作室。**

Flavor-HuHoBot は、チャットブリッジ、アカウント連携、ホワイトリスト管理、サーバー状態カード、承認ベースの AI Agent、ローカル WebUI を 1 つの軽量プラグインにまとめます。コミュニティは Discord に留まったまま、サーバー管理を同じ場所で行えます。

![Modrinth](https://img.shields.io/badge/Modrinth-Download-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white)
[![GitHub](https://img.shields.io/badge/GitHub-Source-181717?style=for-the-badge&logo=github)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)
[![Issues](https://img.shields.io/badge/GitHub-Issues-181717?style=for-the-badge&logo=github)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/issues)
![Paper](https://img.shields.io/badge/Paper-1.21%2B-ffcc00?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21-f89820?style=for-the-badge)
![License](https://img.shields.io/badge/License-AGPL--3.0-007ec6?style=for-the-badge)

---

## 選ばれる理由

- **ブリッジと管理を 1 つのプラグインで** — チャット同期やホワイトリスト用の別プラグインは不要
- **Discord ネイティブな状態カード** — `/motd`、`/online`、`/whitelist list` は HTML から描画した画像カードを返します
- **チャットモデレーション** — 両方向に同じリテラル・大文字小文字非依存の禁止ワードフィルターを適用
- **組み込みコマンド名の変更** — `commands` マップで `/bind` を `/verify` などに変更可能
- **実際にサーバーを操作できる AI Agent** — ログ確認、コマンド実行、ホワイトリスト管理、Discord メンバー管理
- **危険な操作の承認** — 重要な AI 操作は管理者の承認ボタンが必要
- **ローカル WebUI** — インターネットに公開せず、設定編集と監査を確認
- **中国語・英語 UI** — ゲーム内メッセージと Discord コマンド説明を言語ファイルで管理
- **簡単な導入** — Paper 1.21+ と Java 21。jar を `plugins/` に置くだけ

## 機能

### 双方向チャットブリッジ

ゲームチャットと Discord メッセージは別々のチャンネルを使用できます。

```yaml
bridge:
  channels:
    game-to-discord: "ゲームメッセージ用チャンネル"
    discord-to-game: "Discord メッセージを読むチャンネル"
```

どちらかのチャンネル ID を空にすると、その方向は無効になります。

### アカウント連携

直接モード:

```text
/bind value:<Minecraft ID>
```

強制連携モード:

```text
プレイヤー参加 → 5 桁コード付きでキック → /bind value:<code> → 再参加
```

解除:

```text
/unbind
```

ゲーム内:

```text
/flavorhuhobot unbind
```

### AI Agent

Discord から自然言語でサーバーを管理できます。

```text
/agent run task:サーバーのプラグイン一覧を表示
/agent run task:直近 100 行のログからエラーを確認
/agent run task:Steve をホワイトリストに追加
/agent run task:@someone を 10 分間タイムアウト
```

16 個の組み込みツール:

- Minecraft: プラグイン一覧、コマンドヘルプ、ログ、コマンド実行、ホワイトリスト追加/削除/一覧、プレイヤー情報
- Discord: ギルド情報、メンバー情報、ロール一覧、メッセージ送信、タイムアウト、キック、BAN、ロール管理

`manual` モードでは危険なツールに承認/拒否ボタンが付きます。既定では実行者自身は承認できません。

### クリック可能なヘルプ

ゲーム内で実行:

```text
/fh help
```

コマンド一覧はクリック可能です。クリックすると入力欄にコマンドが入り、実行はされません。

### チャットモデレーション

両方向に同じリテラル・大文字小文字非依存の禁止ワードフィルターを適用します。

```yaml
review:
  enabled: true
  filter-words:
    - badword1
    - badword2
  replace-words: "*"
```

`badword` は `*******` になります。`flavor-huhobot.filter.bypass` または `flavor-huhobot.admin` を持つプレイヤー、および Discord 管理者はフィルターを回避できます。

### 組み込みコマンド名の変更

`commands` は組み込み Discord コマンドの名前変更用です。新しいカスタムコマンドは追加できません。

```yaml
commands:
  bind: "verify"
  agent: "task"
  agent-run: "execute"
  whitelist: "wl"
  whitelist-list: "show"
```

上記の例では `/verify`、`/task execute`、`/wl show` が使えます。変更は `/reload` またはサーバー再起動後に反映されます。

### ローカル WebUI

```text
http://127.0.0.1:8080
```

既定では localhost のみを待ち受け、ワンタイムトークンでログインします。よく使う設定の編集と監査の確認ができます。

### テキスト書式

レガシーカラーコードと MiniMessage の両方に対応:

```text
&a緑色のテキスト
<red>赤色のテキスト</red>
<gradient:#00ffcc:#0099ff>グラデーションテキスト</gradient>
```

## クイックスタート

1. `Flavor-HuHoBot-Discord-Bridge.jar` をダウンロードして `plugins/` に配置
2. サーバーを起動し、`plugins/Flavor-HuHoBot-Discord-Bridge/config.yml` を編集
3. Bot トークン、ギルド ID、チャンネル ID を入力
4. Bot 招待時に以下を選択:
   - Scopes: `bot`、`applications.commands`
   - 権限: チャンネルを見る、メッセージを送信、埋め込みリンク、メッセージ履歴を読む
5. `/reload` を実行するか、サーバーを再起動

## 必要環境

| 項目 | 要件 |
|---|---|
| サーバー | Paper 1.21+ |
| Java | Java 21 |
| Discord | Message Content Intent と Server Members Intent を有効化 |
| AI（任意） | function calling 対応の OpenAI Chat Completions 互換 API |

## 主なコマンド

| コマンド | 説明 |
|---|---|
| `/agent run task:<task>` | AI タスクを実行 |
| `/agent new` | AI コンテキストをクリア |
| `/agent stop` | 実行中のタスクを停止 |
| `/bind value:<Minecraft ID またはコード>` | アカウントを連携 |
| `/unbind [Minecraft ID]` | 指定アカウントの連携を解除 |
| `/lock [Minecraft ID]` | アカウントをロックして参加を禁止 |
| `/unlock [Minecraft ID]` | アカウントのロックを解除 |
| `/status` | サーバーと Bot の状態 |
| `/online` | オンラインプレイヤーとアクティビティカード |
| `/motd [address]` | サーバー状態カード。未指定時は設定値を使用 |
| `/whitelist add\|remove\|list` | ホワイトリスト管理 |
| `/console command:<command>` | コンソールコマンドを実行 |
| `/reload` | 全ファイルを再読み込みし Bot を再接続 |

ゲーム内メインコマンド: `/flavorhuhobot`  
エイリアス: `/fh`、`/discord`

## 設定

設定は実際に管理する項目ごとに整理されています。

```yaml
config-version: 10
check-update: true

discord:
  token: ""
  server-id: ""

bridge:
  channels:
    game-to-discord: ""
    discord-to-game: ""
    audit: ""

bind:
  whitelist-on-bind: false
  max-accounts: 1
```

古い設定は自動的にアップグレードされ、既存の値は保持されます。ファイルは現在のレイアウトで書き換えられ、`.bak` は作成されません。

古い `links.json` は `binds.json` に自動移行されます。

言語ファイルには独自のバージョンがあります。

```yaml
language-version: 5
```

既存の翻訳は保持され、不足キーは自動追加されます。

## 互換性

- Paper 1.21+
- Java 21
- 単一ギルド
- コンソールチャンネル中継、インベントリ描画、スクリプト、Velocity、Bungee は非対応
- チャットブリッジには Message Content 特権 intent が必要

## リンク

- [ソースコード](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)
- [Issue Tracker](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/issues)
- [ドキュメント](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)

## ライセンス

**GNU Affero General Public License v3.0 (AGPL-3.0)**

全文は [LICENSE](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/blob/main/LICENSE) を参照してください。
