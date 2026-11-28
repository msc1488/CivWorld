# CivWorld Discord Link

**CivWorld Discord Link** — дополнение для **CivWorld Discord**, которое связывает аккаунты Minecraft и Discord и синхронизирует группы/роли.

Возможности:

* синхронизация Vault-групп → ролей Discord;
* синхронизация ролей Discord → Vault-групп;
* запрет входа не привязанным игрокам;
* запрет перемещения и чата не привязанным игрокам;
* команды привязки и отвязки аккаунта.

Модуль рассчитан на **Paper / Folia 1.21.11** и имеет `folia-supported: true`.

> Java-пакеты API остались прежними (`net.essentialsx.api.v2.services.discordlink.*`) для совместимости. Переименованы плагин, зависимости и пути конфигурации.

---

## Содержание

> * [Требования](#требования)
> * [Настройка синхронизации ролей](#настройка-синхронизации-ролей)
> * [Привязка аккаунта](#привязка-аккаунта)
> * [Команды и права](#команды-и-права)
> * [API для разработчиков](#api-для-разработчиков)

---

## Требования

- `CivWorld-2.22.0.jar`
- `CivWorldDiscord-2.22.0.jar`
- `CivWorldDiscordLink-2.22.0.jar`
- Настроенный Discord-бот из модуля CivWorld Discord
- Vault и совместимый менеджер прав, например LuckPerms

---

## Настройка синхронизации ролей

Пример ниже покажет, как:

- выдать группу Vault `donator` игрокам с ролью Discord `Patreon`;
- выдать роль Discord `VIP` игрокам с группой Vault `vip`.

### 1. Получите ID ролей

В Discord включите **Developer Mode** и для каждой нужной роли выполните правый клик → **Copy ID**.

Сохраните:

- ID роли `Patreon`;
- ID роли `VIP`.

### 2. Установите модуль

Положите `CivWorldDiscordLink-2.22.0.jar` в папку `plugins/`, запустите сервер и остановите его — так будет создан конфигурационный файл.

### 3. Настройте конфигурацию

Откройте `plugins/CivWorldDiscordLink/config.yml`.

Секция `groups` задаёт синхронизацию **Vault-группа → Discord-роль**:

```yaml
groups:
  vip: 882835722640433242
```

Секция `roles` задаёт синхронизацию **Discord-роль → Vault-группа**:

```yaml
roles:
  882835662280224818: donator
```

Итоговый пример:

```yaml
groups:
  vip: 882835722640433242   # Vault vip -> Discord VIP

roles:
  882835662280224818: donator  # Discord Patreon -> Vault donator
```

### 4. Примените изменения

```mcfunction
/civworld reload
```

После этого у привязанных аккаунтов группы и роли начнут синхронизироваться.

---

## Привязка аккаунта

1. Войдите на сервер Minecraft.

2. Выполните:

```mcfunction
/link
```

3. Запомните выданный код.

4. В Discord напишите:

```text
/link <код>
```

Готово — аккаунты связаны.

Для отвязки используйте:

```mcfunction
/unlink
```

---

## Команды и права

| Команда | Назначение | Право |
|:--|:--|:--|
| `/link` | Создать код привязки | `essentials.link` |
| `/unlink` | Отвязать аккаунт | `essentials.unlink` |

Алиасы:

```text
/link     → /elink, /discordlink, /ediscordlink
/unlink   → /eunlink, /discordunlink, /ediscordunlink
```

---

## API для разработчиков

CivWorld Discord Link предоставляет простой API для проверки привязки, привязки, отвязки и получения данных связанного игрока.

Javadoc: <https://jd-v2.essentialsx.net/EssentialsDiscordLink>

### Получение Discord-тега привязанного игрока

Метод возвращает тег в формате `Name#0000` или `null`, если игрок не привязан.

```java
import net.essentialsx.api.v2.services.discord.DiscordService;
import net.essentialsx.api.v2.services.discord.InteractionMember;
import net.essentialsx.api.v2.services.discordlink.DiscordLinkService;

public String getDiscordTag(final Player player) {
    // Сервис CivWorld Discord Link
    final DiscordLinkService linkApi = Bukkit.getServicesManager().load(DiscordLinkService.class);

    final String discordId = linkApi.getDiscordId(player.getUniqueId());
    if (discordId == null) {
        return null;
    }

    // Сервис CivWorld Discord для получения объекта участника
    final DiscordService discordApi = Bukkit.getServicesManager().load(DiscordService.class);

    final InteractionMember member = discordApi.getMemberById(discordId).join();
    return member == null ? null : member.getTag();
}
```

---

## Лицензия

Модуль основан на EssentialsX Discord Link и распространяется по лицензии **GNU GPL v3**. См. [LICENSE](../LICENSE).
