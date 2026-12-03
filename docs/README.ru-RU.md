# Flavor-HuHoBot-Discord-Bridge

[中文](README.zh-CN.md) | [English](../README.md) | [日本語](README.ja-JP.md) | [Русский](README.ru-RU.md)

**Discord-ориентированная панель управления для Paper-сервера.**

Flavor-HuHoBot объединяет чат-мост, привязку аккаунтов, управление вайтлистом, карточки состояния сервера, AI Agent с подтверждением действий и локальный WebUI в одном лёгком плагине. Сообщество остаётся в Discord, а администратор управляет сервером из того же места.

![Modrinth](https://img.shields.io/badge/Modrinth-Download-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white)
[![GitHub](https://img.shields.io/badge/GitHub-Source-181717?style=for-the-badge&logo=github)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)
[![Issues](https://img.shields.io/badge/GitHub-Issues-181717?style=for-the-badge&logo=github)](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/issues)
![Paper](https://img.shields.io/badge/Paper-1.21%2B-ffcc00?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21-f89820?style=for-the-badge)
![License](https://img.shields.io/badge/License-AGPL--3.0-007ec6?style=for-the-badge)

---

## Почему стоит выбрать

- **Один плагин для моста и управления** — не нужны отдельные плагины для синхронизации чата или вайтлиста
- **Карточки состояния в стиле Discord** — `/motd`, `/online` и `/whitelist list` возвращают изображения, отрисованные из HTML
- **Модерация чата** — в обоих направлениях используется один и тот же литеральный фильтр запрещённых слов без учёта регистра
- **Переименование встроенных команд** — карта `commands` позволяет заменить `/bind` на `/verify`
- **AI Agent, который действительно управляет сервером** — просмотр логов, выполнение команд, управление вайтлистом и участниками Discord
- **Подтверждение опасных действий** — важные операции AI требуют нажатия кнопки подтверждения администратором
- **Локальный WebUI** — редактирование настроек и просмотр аудита без публикации в интернет
- **Китайский и английский интерфейс** — языковые файлы покрывают сообщения в игре и описания команд Discord
- **Простая установка** — Paper 1.21+ и Java 21; достаточно поместить jar в `plugins/`

## Возможности

### Двусторонний чат-мост

Чат игры и сообщения Discord могут использовать разные каналы.

```yaml
bridge:
  channels:
    game-to-discord: "Канал для сообщений игры"
    discord-to-game: "Канал для чтения сообщений Discord"
```

Если оставить ID канала пустым, это направление отключается.

### Привязка аккаунтов

Прямой режим:

```text
/bind value:<Minecraft ID>
```

Режим принудительной привязки:

```text
Игрок заходит → получает кик с 5-значным кодом → /bind value:<code> → заходит снова
```

Отвязка:

```text
/unbind
```

В игре:

```text
/flavorhuhobot unbind
```

### AI Agent

Управляйте сервером из Discord естественным языком:

```text
/agent run task:Показать список плагинов
/agent run task:Проверить последние 100 строк лога на ошибки
/agent run task:Добавить Steve в вайтлист
/agent run task:Выдать таймаут @someone на 10 минут
```

16 встроенных инструментов:

- Minecraft: список плагинов, справка по командам, логи, выполнение команд, вайтлист add/remove/list, информация об игроке
- Discord: информация о сервере, участнике, список ролей, отправка сообщения, таймаут, кик, бан, управление ролями

В режиме `manual` опасные инструменты показывают кнопки «Подтвердить» / «Отклонить». По умолчанию автор запроса не может подтвердить собственное действие.

### Кликабельная справка

В игре:

```text
/fh help
```

Список команд кликабельный. Нажатие вставляет команду в поле ввода, но не выполняет её.

### Модерация чата

В обоих направлениях используется один литеральный фильтр без учёта регистра.

```yaml
review:
  enabled: true
  filter-words:
    - badword1
    - badword2
  replace-words: "*"
```

`badword` превращается в `*******`. Игроки с `flavor-huhobot.filter.bypass` или `flavor-huhobot.admin`, а также администраторы Discord обходят фильтр.

### Переименование встроенных команд

`commands` переименовывает встроенные команды Discord; новые пользовательские команды не создаются.

```yaml
commands:
  bind: "verify"
  agent: "task"
  agent-run: "execute"
  whitelist: "wl"
  whitelist-list: "show"
```

В примере выше появляются `/verify`, `/task execute` и `/wl show`. Изменения применяются после `/reload` или перезапуска сервера.

### Локальный WebUI

```text
http://127.0.0.1:8080
```

По умолчанию слушает только localhost, использует одноразовый токен и позволяет редактировать основные настройки и просматривать аудит.

### Форматирование текста

Поддерживаются старые цветовые коды и MiniMessage:

```text
&aЗелёный текст
<red>Красный текст</red>
<gradient:#00ffcc:#0099ff>Градиентный текст</gradient>
```

## Быстрый старт

1. Скачайте `Flavor-HuHoBot-Discord-Bridge.jar` и поместите в `plugins/`
2. Запустите сервер и отредактируйте `plugins/Flavor-HuHoBot-Discord-Bridge/config.yml`
3. Укажите токен бота, ID сервера и ID каналов
4. При приглашении бота выберите:
   - Scopes: `bot`, `applications.commands`
   - Права: просмотр каналов, отправка сообщений, встраивание ссылок, чтение истории сообщений
5. Выполните `/reload` или перезапустите сервер

## Требования

| Пункт | Требование |
|---|---|
| Сервер | Paper 1.21+ |
| Java | Java 21 |
| Discord | Включены Message Content Intent и Server Members Intent |
| AI (опционально) | Совместимый с OpenAI Chat Completions API, поддерживающий function calling |

## Основные команды

| Команда | Описание |
|---|---|
| `/agent run task:<task>` | Выполнить задачу AI |
| `/agent new` | Очистить контекст AI |
| `/agent stop` | Остановить текущую задачу |
| `/bind value:<Minecraft ID или код>` | Привязать аккаунт |
| `/unbind [Minecraft ID]` | Отвязать указанный аккаунт |
| `/lock [Minecraft ID]` | Заблокировать аккаунт и запретить вход |
| `/unlock [Minecraft ID]` | Разблокировать аккаунт |
| `/status` | Состояние сервера и бота |
| `/online` | Онлайн-игроки и карточка активности |
| `/motd [address]` | Карточка состояния; по умолчанию используется адрес из конфига |
| `/whitelist add\|remove\|list` | Управление вайтлистом |
| `/console command:<command>` | Выполнить команду консоли |
| `/reload` | Перезагрузить все файлы и переподключить бота |

Основная команда в игре: `/flavorhuhobot`  
Алиасы: `/fh`, `/discord`

## Конфигурация

Конфигурация организована по реально управляемым разделам.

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

Старые конфиги обновляются автоматически, существующие значения сохраняются. Файл перезаписывается в текущем формате, `.bak` не создаётся.

Старый `links.json` автоматически переносится в `binds.json`.

У языковых файлов своя версия:

```yaml
language-version: 5
```

Существующие переводы сохраняются, отсутствующие ключи добавляются автоматически.

## Совместимость

- Paper 1.21+
- Java 21
- Один сервер Discord (guild)
- Нет ретрансляции консольного канала, отрисовки инвентаря, скриптов, Velocity и Bungee
- Для чат-моста требуется привилегированный Message Content intent

## Ссылки

- [Исходный код](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)
- [Issue Tracker](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/issues)
- [Документация](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge)

## Лицензия

**GNU Affero General Public License v3.0 (AGPL-3.0)**

Полный текст: [LICENSE](https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge/blob/main/LICENSE).
