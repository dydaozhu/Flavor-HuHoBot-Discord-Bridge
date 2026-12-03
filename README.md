# Flavor-HuHoBot-Discord-Bridge

**A Discord-native control room for your Paper server.**

Flavor-HuHoBot brings chat, account linking, whitelist management, server status cards, an approval-based AI Agent, and a local WebUI into one lightweight plugin, so your community can stay in Discord while you keep the server running.

[中文](docs/README.zh-CN.md) | [English](README.md) | [日本語](docs/README.ja-JP.md) | [Русский](docs/README.ru-RU.md)

[![Modrinth](https://img.shields.io/badge/Modrinth-Download-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/plugin/flavor-huhoBot-discord-bridge)
[![GitHub](https://img.shields.io/badge/GitHub-Source-181717?style=for-the-badge&logo=github)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)
[![Issues](https://img.shields.io/badge/GitHub-Issues-181717?style=for-the-badge&logo=github)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/issues)
![Paper](https://img.shields.io/badge/Paper-1.21%2B-ffcc00?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21-f89820?style=for-the-badge)
![License](https://img.shields.io/badge/License-AGPL--3.0-007ec6?style=for-the-badge)

---


## Why Choose It

- **One plugin for bridging and management** — no separate chat-sync or whitelist plugin required
- **Discord-native status cards** — `/motd`, `/online`, and `/whitelist list` return clean image cards rendered from HTML
- **Chat moderation** — both directions use the same literal, case-insensitive banned-word filter
- **Rename built-in commands** — change the `commands` map to expose `/verify` instead of `/bind`
- **An AI Agent that can actually operate the server** — inspect logs, run commands, manage the whitelist, and moderate Discord members
- **Approval for dangerous actions** — sensitive AI operations require an administrator to click Approve
- **Local WebUI** — edit common settings and review audits without exposing it to the internet
- **Chinese, English, Japanese and Russian UI** — language files cover both in-game messages and Discord command descriptions
- **Simple deployment** — Paper 1.21+ and Java 21; drop the jar into `plugins/`

## Features

### Two-Way Chat Bridge

Game chat and Discord messages can use different channels.

```yaml
bridge:
  channels:
    game-to-discord: "Channel for game messages"
    discord-to-game: "Channel read for Discord messages"
```

Leave either channel ID empty to disable that direction.

### Account Linking

Direct mode:

```text
/bind value:<Minecraft ID>
```

Force-bind mode:

```text
Player joins → gets kicked with a 5-digit code → /bind value:<code> → rejoins
```

Unlink with:

```text
/unbind
```

In game:

```text
/flavorhuhobot unbind
```

### AI Agent

Manage the server from Discord with natural language:

```text
/agent run task:List the server plugins
/agent run task:Check the last 100 log lines for errors
/agent run task:Whitelist Steve
/agent run task:Timeout @someone for 10 minutes
```

16 built-in tools:

- Minecraft: plugin list, command help, logs, run command, whitelist add/remove/list, player info
- Discord: guild info, member info, role list, send message, timeout, kick, ban, role management

In `manual` mode, dangerous tools send Approve / Reject buttons. By default, the requester cannot approve their own action.

### Clickable Help

Run this in game:

```text
/fh help
```

The command list is clickable. Clicking a command places it in the chat input without executing it.

### Chat Moderation

Both directions use the same literal, case-insensitive banned-word filter:

```yaml
review:
  enabled: true
  filter-words:
    - badword1
    - badword2
  replace-words: "*"
```

`badword` becomes `*******`. Players with `flavor-huhobot.filter.bypass` or `flavor-huhobot.admin`, and Discord administrators, bypass the filter.

### Renaming Built-in Commands

`commands` renames built-in Discord commands; it does not create new custom commands:

```yaml
commands:
  bind: "verify"
  agent: "task"
  agent-run: "execute"
  whitelist: "wl"
  whitelist-list: "show"
```

The examples above expose `/verify`, `/task execute`, and `/wl show`. Changes take effect after `/reload` or a server restart.

### Local WebUI

```text
http://127.0.0.1:8080
```

Listens on localhost by default, uses a one-time token, and lets you edit common settings and review audits.

### Text Formatting

Legacy color codes and MiniMessage are both supported:

```text
&aGreen text
<red>Red text</red>
<gradient:#00ffcc:#0099ff>Gradient text</gradient>
```

## Quick Start

1. Download `Flavor-HuHoBot-Discord-Bridge.jar` and place it in `plugins/`
2. Start the server, then edit `plugins/Flavor-HuHoBot-Discord-Bridge/config.yml`
3. Fill in the bot token, guild ID, and channel IDs
4. When inviting the bot, select:
   - Scopes: `bot`, `applications.commands`
   - Permissions: View Channels, Send Messages, Embed Links, Read Message History
5. Run `/reload`, or restart the server

Full installation, permissions, configuration, and command reference:

**[Full Documentation (GitHub)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)**

## Requirements

| Item | Requirement |
|---|---|
| Server | Paper 1.21+ |
| Java | Java 21 |
| Discord | Message Content and Server Members intents enabled |
| AI (optional) | OpenAI Chat Completions compatible endpoint with function calling |

## Common Commands

| Command | Description |
|---|---|
| `/agent run task:<task>` | Run an AI task |
| `/agent new` | Clear AI context |
| `/agent stop` | Stop the current task |
| `/bind value:<Minecraft ID or code>` | Link an account (multiple allowed) |
| `/unbind [Minecraft ID]` | Unlink a specific account |
| `/lock [Minecraft ID]` | Lock an account and block it from joining |
| `/unlock [Minecraft ID]` | Unlock an account |
| `/status` | Server status |
| `/online` | Online players and activity card |
| `/motd [address]` | Server status card; defaults to the configured address |
| `/whitelist add\|remove\|list` | Whitelist management |
| `/console command:<command>` | Run a console command |
| `/reload` | Reload all files and reconnect the bot |

In-game main command: `/flavorhuhobot`  
Aliases: `/fh`, `/discord`

## Configuration

The config is organised around the things you actually manage:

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

The plugin upgrades old configs automatically, preserves existing values, and rewrites the file using the current layout. No `.bak` files are created.

The legacy `links.json` file is migrated to `binds.json` automatically.

Language files have their own version:

```yaml
language-version: 5
```

Existing translations are preserved and missing keys are added automatically.

## Compatibility

- Paper 1.21+
- Java 21
- Single guild
- No console-channel relay, inventory rendering, scripting, Velocity, or Bungee support
- Chat bridging requires the Message Content privileged intent

## Links

- [Source Code](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)
- [Issue Tracker](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/issues)
- [Full Documentation](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)

## License

**GNU Affero General Public License v3.0 (AGPL-3.0)**

See [LICENSE](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/blob/main/LICENSE) for the full text.

---

