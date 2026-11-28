# CivWorld 2.22.0

**CivWorld** — это переработанный форк [EssentialsX](https://github.com/EssentialsX/Essentials) 2.22.0 для **Paper / Folia 1.21.11**.

Проект сохраняет знакомый функционал Essentials, но переименован, перекрашен и адаптирован под потоковое планирование Folia.

| Роль | Цвет |
|:--|:--|
| Основной | `#04CAFF` |
| Вторичный | `#5000E6` |

---

## Что изменилось относительно EssentialsX

| EssentialsX | CivWorld |
|:--|:--|
| `EssentialsX` | `CivWorld` |
| `EssentialsXChat` | `CivWorldChat` |
| `EssentialsXAntiBuild` | `CivWorldAntiBuild` |
| `EssentialsXSpawn` | `CivWorldSpawn` |
| `EssentialsXProtect` | `CivWorldProtect` |
| `EssentialsXGeoIP` | `CivWorldGeoIP` |
| `EssentialsXDiscord` | `CivWorldDiscord` |
| `EssentialsXDiscordLink` | `CivWorldDiscordLink` |
| `EssentialsXXMPP` | `CivWorldXMPP` |
| `/essentials` | `/civworld` |
| `essentials.essentials` | `essentials.civworld` |

Остальные команды и большинство прав `essentials.*` сохранены, чтобы не ломать существующие конфигурации и привилегии.

Внутренние Java-пакеты (`com.earth2me.essentials`, `net.essentialsx.*`) оставлены без изменений для совместимости API.

---

## Требования

- **Сервер:** Paper или Folia **1.21.11**
- **Java:** 21
- **Опционально:** [Vault](https://dev.bukkit.org/projects/vault) и [LuckPerms](https://luckperms.net) — для префиксов, суффиксов и групповых прав
- `api-version: "1.13"`
- `folia-supported: true`

> Рантайм-тест на Folia не проводился: проверялась только сборка и содержимое JAR.

---

## Установка

1. Скопируйте нужные JAR-файлы в папку `plugins/`.

2. Перезапустите сервер.

3. Отредактируйте `plugins/CivWorld/config.yml`.

4. Примените изменения командой:

```mcfunction
/civworld reload
```

### Состав поставки

Готовый набор находится в:

```text
C:\Users\SystemX\Desktop\CivWorld-1.21.11-Folia\
```

| JAR | Назначение |
|:--|:--|
| `CivWorld-2.22.0.jar` | Основной плагин |
| `CivWorldChat-2.22.0.jar` | Форматирование чата |
| `CivWorldAntiBuild-2.22.0.jar` | Ограничения строительства |
| `CivWorldSpawn-2.22.0.jar` | Управление спавном |
| `CivWorldProtect-2.22.0.jar` | Защита регионов/мира |
| `CivWorldGeoIP-2.22.0.jar` | Геолокация игроков |
| `CivWorldDiscord-2.22.0.jar` | Мост Minecraft ↔ Discord |
| `CivWorldDiscordLink-2.22.0.jar` | Синхронизация ролей и групп |
| `CivWorldXMPP-2.22.0.jar` | XMPP-bridge |

Все модули необязательны, кроме основного `CivWorld-2.22.0.jar`.

---

## Команды

### Root-команда

```mcfunction
/civworld
```

Алиасы:

```text
/ecivworld
/cw
/ecw
/civworldversion
```

Подкоманды:

```mcfunction
/civworld reload
/civworld version
/civworld commands
/civworld debug
/civworld reset <player>
/civworld cleanup
/civworld homes
/civworld dump [all] [config] [discord] [kits] [log]
```

Остальные команды Essentials (`/home`, `/sethome`, `/tpa`, `/warp`, `/kit`, `/mail`, `/god`, `/vanish` и др.) работают как прежде.

### Права

- `/civworld` — `essentials.civworld`
- Остальные права остались в пространстве `essentials.*`

---

## Цвета

Основные цвета задаются в `plugins/CivWorld/config.yml`:

```yaml
ops-name-color: '#04caff'

message-colors:
  primary: '#04caff'
  secondary: '#5000e6'
```

В файлах локализации используются MiniMessage-теги:

```text
<#04CAFF>  — основной
<#5000E6>  — вторичный
```

В legacy-конфигурациях — `&#04CAFF` и `&#5000E6`.

---

## Folia

Для совместимости с потоковыми регионами добавлен `FoliaScheduler`:

- глобальные задачи — `GlobalRegionScheduler`;
- задачи региона/сущности — `RegionScheduler` / `EntityScheduler`;
- асинхронные задачи — `AsyncScheduler`.

Прямые вызовы устаревшего `BukkitScheduler` заменены. Сборка использует Paper API 1.21.11 и подходит для Paper и Folia.

---

## Сборка

Используйте **JDK 21**. Java 27 несовместим с Gradle 9.1 (`Unsupported class file major version 71`).

### Windows

```powershell
$env:JAVA_HOME='C:\Users\SystemX\AppData\Local\Temp\opencode\jdk21\jdk-21.0.13.1+2'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat assemble
```

### Linux / macOS

```bash
export JAVA_HOME=/path/to/jdk-21
./gradlew assemble
```

Готовые JAR появляются в `build/libs/` каждого модуля. В этой рабочей копии они дополнительно собираются в `C:\Users\SystemX\Desktop\CivWorld-1.21.11-Folia\`.

Для полной проверки без тестов:

```bash
./gradlew build -x test
```

Предупреждения об устаревших API Paper и checkstyle-инфо по Unicode-escape не являются ошибками сборки.

---

## Развёртывание на хостинге

Основной JAR загружен по пути:

```text
/plugins/CivWorld-2.22.0.jar
```

После замены файла перезапустите сервер, чтобы плагин применил новую версию.

---

## Лицензия

Проект основан на EssentialsX и распространяется по лицензии **GNU GPL v3**. См. [LICENSE](LICENSE).

Официальный репозиторий оригинального проекта: <https://github.com/Essentials/Essentials>.
Поддержку по оригинальному EssentialsX запрашивать не следует — это отдельный форк.
