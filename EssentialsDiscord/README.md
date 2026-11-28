# CivWorld Discord

**CivWorld Discord** — модуль моста между Minecraft и Discord для **CivWorld 2.22.0**.

Он обеспечивает лёгкую и настраиваемую интеграцию:

* чат Minecraft → канал Discord;
* сообщения из Discord → чат Minecraft;
* события сервера: вход, выход, смерть, муты, кики;
* релей консоли сервера в Discord;
* Discord slash-команды:
  * `/execute` — выполнить команду от имени консоли;
  * `/msg` — написать игроку Minecraft;
  * `/list` — список онлайн-игроков;
* кастомные сообщения и каналы через API.

Модуль совместим с **Paper / Folia 1.21.11**, имеет `folia-supported: true`.

---

## Требования

- Основной плагин `CivWorld-2.22.0.jar`
- `CivWorldDiscord-2.22.0.jar`
- Опционально: `CivWorldChat`, PlaceholderAPI
- Привилегии Discord-бота:
  - scopes: `bot`, `applications.commands`;
  - intents: **Presence Intent**, **Server Members Intent**, **Message Content Intent**.

> Внутренние Java-пакеты остались прежними (`net.essentialsx.api.v2.services.discord.*`) для совместимости API. Переименованы только плагин, команды администрирования и пути конфигурации.

---

## Содержание

> * [Первоначальная настройка](#первоначальная-настройка)
> * [Релей консоли](#релей-консоли)
> * [Настройка сообщений](#настройка-сообщений)
> * [Получение сообщений Discord в Minecraft](#получение-сообщений-discord-v-minecraft)
> * [Команды](#команды)
> * [Права](#права)
> * [API для разработчиков](#api-для-разработчиков)

---

## Первоначальная настройка

1. Создайте приложение на <https://discord.com/developers/applications>.

2. Нажмите **New Application**, задайте имя и создайте приложение.

3. Скопируйте **Application ID** (Client ID) — он понадобится для приглашения бота.

4. Перейдите во вкладку **Bot**, нажмите **Add Bot** и подтвердите создание.

5. В настройках бота:
   - отключите **Public Bot**;
   - включите **Presence Intent**;
   - включите **Server Members Intent**;
   - включите **Message Content Intent**;
   - сохраните изменения.

6. Сбросьте и скопируйте токен бота. **Не публикуйте его и не передавайте третьим лицам.**

7. Пригласите бота на сервер через OAuth2-генератор. Не используйте только scope `bot` — для slash-команд нужен также `applications.commands`, а боту необходимы права на отправку сообщений, встраиваний и чтение истории.

8. В Discord включите **Developer Mode**:  
   `User Settings → Advanced → Developer Mode`.

9. Скопируйте ID сервера: правый клик по серверу → **Copy ID**.

10. Скопируйте ID основного канала: правый клик по каналу → **Copy ID**. Именно сюда по умолчанию приходят сообщения чата, входа/выхода, смертей и мутов.

11. Положите `CivWorldDiscord-2.22.0.jar` в папку `plugins/`, запустите сервер и сразу остановите его — так сгенерируется конфигурация.

12. Откройте `plugins/CivWorldDiscord/config.yml` и заполните:
    - `token` — токен бота из шага 6;
    - `guild` — ID сервера из шага 9;
    - `channels.primary` — ID канала из шага 10.

13. Запустите сервер. После любых изменений конфигурации выполняйте:

```mcfunction
/civworld reload
```

Готово: чат и события начнут появляться в выбранном канале.

---

## Релей консоли

Релей пересылает вывод консоли сервера в выбранный канал Discord.

1. Скопируйте ID канала, куда хотите выводить консоль.

2. В `plugins/CivWorldDiscord/config.yml` откройте секцию `console` и замените нули в `channel` на скопированный ID.

3. Сохраните файл и выполните:

```mcfunction
/civworld reload
```

### Настройки консоли

- `console.format` — формат сообщения. По умолчанию показывает время, уровень (`info`/`warn`/`error`) и текст. Можно использовать Markdown Discord, например `**жирный**`.
- `console.webhook-name` — имя, отображаемое над сообщениями. По умолчанию: `CivWorld Console Relay`.
- `console.webhook-avatar` — аватар вебхука.
- `console.log-level` — минимальный уровень логов.
- `console.filter` — фильтры сообщений.

> Опция обработки сообщений в консольном канале как команд консоли опасна: любой, кто может писать в этот канал, сможет выполнять команды от имени консоли. Предпочтительнее использовать slash-команду `/execute` с ограничением по ролям.

---

## Настройка сообщений

CivWorld Discord использует систему типов сообщений: вы определяете каналы в секции `channels`, затем сопоставляете типы сообщений с этими каналами в `message-types`.

По умолчанию определены каналы `primary` и `staff`. Если `staff` не настроен, сообщения автоматически падают в `primary`. Если не задан `primary`, используется канал сервера по умолчанию.

### Пример: отдельный канал для чата

1. Скопируйте ID нужного канала Discord.

2. Добавьте определение канала в `channels`:

```yaml
channels:
  primary: 123456789012345678
  staff: 0
  chat: 987654321098765432
```

3. В `message-types` укажите новый канал для типа `chat`:

```yaml
message-types:
  chat: chat
  join: primary
  leave: primary
  death: primary
```

4. Сохраните конфигурацию и выполните `/civworld reload`.

### Цвета сообщений

Для сообщений, отправляемых в Minecraft, используется палитра CivWorld:

```yaml
discord-to-mc: "&#04CAFF[#{channel}] &#5000E6{fullname}&#5000E6: &f{message}"
```

Доступные плейсхолдеры: `{channel}`, `{username}`, `{discriminator}`, `{fullname}`, `{nickname}`, `{color}`, `{message}`, `{role}`.

---

## Получение сообщений Discord в Minecraft

Чтобы игроки видели сообщения из канала Discord в Minecraft, выдайте право:

```text
essentials.discord.receive.<channel>
```

Например:

- `essentials.discord.receive.primary` — сообщения из основного канала;
- `essentials.discord.receive.chat` — сообщения из канала `chat`;
- `essentials.discord.receive.staff` — только для staff-канала.

---

## Команды

### Команды Minecraft

```mcfunction
/discord
/discordbroadcast <channel> <message>
```

Алиасы:

```text
/discord        → /ediscord
/discordbroadcast → /dbroadcast, /dbc, /dbcast, /ediscordbroadcast, /edbroadcast, /edbc, /edbcast
```

### Slash-команды Discord

| Команда | Назначение |
|:--|:--|
| `/execute` | Выполнить команду от имени консоли |
| `/msg` | Отправить сообщение игроку Minecraft |
| `/list` | Показать онлайн-игроков |

Настройки slash-команд находятся в секции `commands` конфигурации:

- `enabled` — включена ли команда. Изменение требует перезапуска сервера.
- `hide-command` — скрывать выполненную команду и ответ от других пользователей.
- `allowed-roles` — ID или имена ролей/пользователей, которым разрешено использовать команду. `*` — всем.
- `admin-roles` — роли с расширенными возможностями, например просмотр vanished-игроков в `/list`.

---

## Права

| Право | Назначение |
|:--|:--|
| `essentials.discord` | Доступ к `/discord` |
| `essentials.discordbroadcast` | Доступ к `/discordbroadcast` |
| `essentials.discordbroadcast.<channel>` | Отправка в конкретный канал |
| `essentials.discordbroadcast.markdown` | Обход фильтра Markdown |
| `essentials.discordbroadcast.ping` | Упоминания `@everyone` / `@here` |
| `essentials.discord.markdown` | Обход фильтра Markdown в чате |
| `essentials.discord.ping` | Упоминания из чата Minecraft |
| `essentials.discord.receive.<channel>` | Получение сообщений из канала Discord |

---

## API для разработчиков

CivWorld Discord сохраняет API оригинального EssentialsX Discord. Сервисы получаются через `Bukkit.getServicesManager()`.

Javadoc: <https://jd-v2.essentialsx.net/EssentialsDiscord>

### Отправка в встроенный канал

```java
import net.essentialsx.api.v2.services.discord.DiscordService;
import net.essentialsx.api.v2.services.discord.MessageType;

final MessageType channel = MessageType.DefaultTypes.CHAT;
final boolean allowGroupMentions = false;

final DiscordService api = Bukkit.getServicesManager().load(DiscordService.class);
api.sendMessage(channel, "Привет из CivWorld!", allowGroupMentions);
```

Для пользовательского контента оставляйте `allowGroupMentions = false`.

### Свой тип сообщения

```java
public class CustomTypeExample {
    private final DiscordService api;
    private final MessageType type;

    public CustomTypeExample(final Plugin plugin) {
        api = Bukkit.getServicesManager().load(DiscordService.class);

        // Ключ должен совпадать с ключом в секции message-types конфигурации.
        // Допустимы lowercase, цифры и дефисы.
        type = new MessageType("my-awesome-channel");

        api.registerMessageType(plugin, type);
    }

    @EventHandler
    public void onAwesomeEvent(AwesomeEvent event) {
        final boolean allowGroupMentions = false;
        api.sendMessage(type, "Игрок " + event.getPlayer() + " сделал что-то классное!", allowGroupMentions);
    }
}
```

### Отмена отправки сообщения в чат

Если ваш плагин отправляет сообщения, которые не должны попадать в Discord:

```java
public class StaffChatExample {
    private final StaffChatPlugin plugin = ...;

    @EventHandler
    public void onDiscordChatMessage(DiscordChatMessageEvent event) {
        if (plugin.isPlayerInStaffChat(event.getPlayer())
                || event.getMessage().startsWith("#")) {
            event.setCanceled(true);
        }
    }
}
```

### Регистрация slash-команды

```java
public class BalanceSlashCommand extends InteractionCommand {
    private final MyEconomyPlugin plugin = ...;

    @Override
    public void onCommand(InteractionEvent event) {
        final String playerName = event.getStringArgument("player");
        final Player player = Bukkit.getPlayerExact(playerName);
        if (player == null) {
            event.reply("Игрок с таким именем не найден.");
            return;
        }

        final int balance = plugin.getBalance(player);
        event.reply("Баланс " + player.getName() + ": $" + balance);
    }

    @Override
    public String getName() {
        return "balance";
    }

    @Override
    public String getDescription() {
        return "Показывает баланс игрока";
    }

    @Override
    public List<InteractionCommandArgument> getArguments() {
        return List.of(new InteractionCommandArgument(
                "player",
                "Игрок, баланс которого нужно показать",
                InteractionCommandArgumentType.STRING,
                true));
    }

    @Override
    public boolean isEphemeral() {
        return false;
    }

    @Override
    public boolean isDisabled() {
        return false;
    }
}
```

Регистрация в `onEnable()`:

```java
import net.essentialsx.api.v2.services.discord.DiscordService;

@Override
public void onEnable() {
    final DiscordService api = Bukkit.getServicesManager().load(DiscordService.class);
    api.getInteractionController().registerCommand(new BalanceSlashCommand());
}
```

---

## Лицензия

Модуль основан на EssentialsX Discord и распространяется по лицензии **GNU GPL v3**. См. [LICENSE](../LICENSE).
