<div align="center">

# 🎩 SmeltCosmetics

**A lightweight hat cosmetics plugin for Purpur/Paper 1.21.4+ — Blockbench JSON models, `item_model` textures, flipbook & `ItemDisplay` animations, PlaceholderAPI, and DeluxeMenus.**

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4%2B-4CAF50?style=for-the-badge&logo=minecraft)](https://purpur.pl3x.net/) [![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk)](https://adoptium.net/) [![Purpur](https://img.shields.io/badge/Core-Purpur%2FPaper-blue?style=for-the-badge)](https://repo.purpurmc.org/) [![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

</div>

---

## ✨ Features

* **Hats only** — focused, lightweight cosmetic plugin with no unnecessary bloat
* **Modern 1.21.4+ `item_model`** — uses `ItemMeta#setItemModel(NamespacedKey)` instead of legacy `CustomModelData`
* **Blockbench JSON support** — export Java Block/Item models and textures directly into the generated resource pack template
* **Flipbook animation** — cycles `item_model` frames by tick interval (`frame-interval`)
* **`ItemDisplay` overlays** — optional `bob`, `spin`, or `pulse` animations above the player's head, tagged via `PersistentDataContainer` and cleanly removed on quit/death/unequip/disable
* **Async YAML storage** — simple `players.yml` with asynchronous saving (no database setup required)
* **Integrations:** PlaceholderAPI (soft dependency) and DeluxeMenus (via commands and placeholders)

## 📦 Installation

1. Build `SmeltCosmetics-1.0.0.jar` (see below) or download the compiled JAR
2. Place the JAR file in your server's `plugins/` folder
3. Install **PlaceholderAPI** (optional, recommended) and **DeluxeMenus** (optional, for the hats menu)
4. Restart your server (Purpur/Paper **1.21.4+**, Java **21+**)
5. Run `/scos pack` to generate the resource pack template in `plugins/SmeltCosmetics/pack-template/`
6. Replace the template models (`models/item/*.json`) and textures (`textures/item/*.png`) with your Blockbench exports
7. Zip the contents of `pack-template/` (with `pack.mcmeta` and `assets/` at the root) and distribute it to your players

## 🎮 Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/scos equip <player> <id>` | Equip a hat on a player | `smeltcosmetics.use` |
| `/scos unequip <player>` | Unequip a player's current hat | `smeltcosmetics.use` |
| `/scos toggle <player> <id>` | Toggle a hat on/off | `smeltcosmetics.use` |
| `/scos give <player> <id>` | Grant a hat to a player (saved in `players.yml`) | `smeltcosmetics.admin` |
| `/scos take <player> <id>` | Revoke a hat (unequips if currently worn) | `smeltcosmetics.admin` |
| `/scos reload` | Reload `config.yml` and `cosmetics.yml` | `smeltcosmetics.admin` |
| `/scos pack` | Generate the resource pack template | `smeltcosmetics.admin` |
| `/scos list` | List all loaded hats | `smeltcosmetics.use` |

### Permissions

| Permission | Description |
| --- | --- |
| `smeltcosmetics.use` | Basic access to `/scos` (default: all players) |
| `smeltcosmetics.admin` | Admin commands: `give`, `take`, `reload`, `pack` (default: OP) |
| `smeltcosmetics.hat.<id>` | Allows equipping a specific hat without `/scos give` |
| `smeltcosmetics.hat.*` | Access to all hats (default: OP) |

## 🔗 PlaceholderAPI Placeholders

Prefix: `smeltcosmetics`

| Placeholder | Returns |
| --- | --- |
| `%smeltcosmetics_hat%` | ID of the equipped hat or `none` |
| `%smeltcosmetics_hat_name%` | Display name of the equipped hat (without color codes) or `none` |
| `%smeltcosmetics_has_<id>%` | `true` / `false` — whether the player owns the hat (permission or grant) |
| `%smeltcosmetics_wearing_<id>%` | `true` / `false` — whether the hat is currently equipped |

## 🧩 Blockbench & DeluxeMenus Integration

**Blockbench export:**

1. Model your hat in Blockbench (**Java Block/Item** format)
2. Export via **File → Export → Export Block/Item Model** as `hat_crown.json` → `assets/smeltcosmetics/models/item/hat_crown.json`
3. Export texture via **File → Export → Export Texture** → `assets/smeltcosmetics/textures/item/hat_crown.png`
4. For flipbook animation, export multiple poses (`hat_crown_f1.json`, `f2`, `f3`…) and list them under `frames`

**DeluxeMenus** — copy `deluxe-menus/hats_menu.yml` to `plugins/DeluxeMenus/menus/`. It checks ownership with `%smeltcosmetics_has_<id>%`, equipped state with `%smeltcosmetics_wearing_<id>%`, and runs `/scos toggle` on click.

## ⚙️ Configuration

### `config.yml`

```yaml
settings:
  autosave-interval-ticks: 6000   # players.yml autosave interval
  messages: { ... }               # plugin messages
pack:
  format: 46                      # pack_format for 1.21.4
  description: "SmeltCosmetics hats"
```

### `cosmetics.yml`

```yaml
hats:
  crown:
    name: "&6&lКорона"
    material: PAPER
    item-model: "smeltcosmetics:hat_crown"
    frames:
      - "smeltcosmetics:hat_crown_f1"
      - "smeltcosmetics:hat_crown_f2"
      - "smeltcosmetics:hat_crown_f3"
    frame-interval: 6
    animation:
      flipbook: true
      display-mode: true
      display-type: bob   # bob | spin | pulse
```

### `players.yml`

```yaml
players:
  9f3c2a4e-....:
    owned:
      - crown
      - halo
    equipped: crown
```

## 🏗️ Project Structure

```text
SmeltCosmetics/
├── pom.xml
├── .github/workflows/build.yml
├── deluxe-menus/hats_menu.yml
└── src/main/
    ├── java/com/smeltcosmetics/
    │   ├── SmeltCosmetics.java
    │   ├── animation/AnimationManager.java
    │   ├── command/ScosCommand.java
    │   ├── hat/Hat.java, HatManager.java
    │   ├── listener/PlayerListener.java
    │   ├── manager/PlayerDataManager.java
    │   ├── pack/PackTemplateGenerator.java
    │   └── papi/SmeltExpansion.java
    └── resources/
        ├── plugin.yml
        ├── config.yml
        └── cosmetics.yml
```

## 🔨 Building from Source

Requires JDK 21 and Maven:

```bash
mvn clean package
# Output JAR: target/SmeltCosmetics-1.0.0.jar
```

GitHub Actions is pre-configured in `.github/workflows/build.yml` — the `SmeltCosmetics-jar` artifact is attached to every run.

## 🛠️ Troubleshooting

* **Hat model not visible:** Ensure `pack.mcmeta` is at the zip root, keys in `cosmetics.yml` match `smeltcosmetics:hat_crown`, and both `assets/smeltcosmetics/items/<id>.json` and `models/item/<id>.json` exist. Reload with `F3+T`.
* **Flipbook not animating:** Set `animation.flipbook: true`, provide a non-empty `frames` list with valid resource pack files, and remember `frame-interval` is in ticks (`20` = 1 second).
* **`ItemDisplay` overlay missing:** Set `animation.display-mode: true` and a valid `display-type` (`bob`, `spin`, or `pulse`).
* **Placeholders not working:** Confirm `PlaceholderAPI hooked.` appears in startup logs and test with `/papi parse me %smeltcosmetics_hat%`.
* **Hat disappears on rejoin:** Verify ownership in `players.yml` or via `/scos give`.

## 📄 License

MIT — free to use and modify, provided that credit is given.

---

<details> <summary>🇷🇺 Русский перевод</summary>

<div align="center">

# 🎩 SmeltCosmetics

**Простой и аккуратный плагин косметики только для шапок (hats) под Purpur/Paper 1.21.4+ — модели Blockbench (JSON), текстуры `item_model`, flipbook- и `ItemDisplay`-анимации, PlaceholderAPI и DeluxeMenus.**

</div>

## ✨ Возможности

* **Только шапки (hats)** — лёгкий и аккуратный плагин без лишней нагрузки
* **Современный `item_model` (1.21.4+)** — использует `ItemMeta#setItemModel(NamespacedKey)` вместо устаревшего `CustomModelData`
* **Поддержка Blockbench JSON** — модели и текстуры экспортируются напрямую в шаблон ресурспака
* **Flipbook-анимация** — циклическая смена `item_model` по списку кадров с заданным интервалом (`frame-interval`)
* **`ItemDisplay`-оверлеи** — опциональные эффекты `bob` (покачивание), `spin` (вращение) или `pulse` (пульсация) над головой; помечены через `PersistentDataContainer` и гарантированно удаляются при выходе, смерти, снятии шапки и выключении плагина
* **Асинхронное хранилище YAML** — простой `players.yml` с асинхронным сохранением (без БД)
* **Интеграции:** PlaceholderAPI (мягкая зависимость) и DeluxeMenus (через команды и плейсхолдеры)

## 📦 Установка

1. Соберите `.jar` или возьмите готовый `SmeltCosmetics-1.0.0.jar`
2. Положите файл в папку `plugins/`
3. Установите **PlaceholderAPI** (опционально, рекомендовано) и **DeluxeMenus** (опционально, для меню)
4. Перезапустите сервер (Purpur/Paper **1.21.4+**, Java **21+**)
5. Выполните `/scos pack` — в `plugins/SmeltCosmetics/pack-template/` создастся шаблон ресурспака
6. Замените модели (`models/item/*.json`) и текстуры (`textures/item/*.png`) своими экспортами из Blockbench
7. Заархивируйте содержимое `pack-template/` в `.zip` (в корне — `pack.mcmeta` и `assets/`) и раздайте игрокам

## 🎮 Команды

| Команда | Описание | Право |
| --- | --- | --- |
| `/scos equip <player> <id>` | Надеть шапку игроку | `smeltcosmetics.use` |
| `/scos unequip <player>` | Снять шапку | `smeltcosmetics.use` |
| `/scos toggle <player> <id>` | Надеть, если не надета / снять, если надета | `smeltcosmetics.use` |
| `/scos give <player> <id>` | Выдать шапку (донат/кейсы) — запись в `players.yml` | `smeltcosmetics.admin` |
| `/scos take <player> <id>` | Изъять шапку (снимет с головы, если надета) | `smeltcosmetics.admin` |
| `/scos reload` | Перезагрузить `config.yml` и `cosmetics.yml` | `smeltcosmetics.admin` |
| `/scos pack` | Сгенерировать шаблон ресурспака | `smeltcosmetics.admin` |
| `/scos list` | Список шапок | `smeltcosmetics.use` |

### Права

| Право | Описание |
| --- | --- |
| `smeltcosmetics.use` | Базовый доступ к `/scos` (по умолчанию у всех) |
| `smeltcosmetics.admin` | Админ-команды: `give`/`take`/`reload`/`pack` (по умолчанию у OP) |
| `smeltcosmetics.hat.<id>` | Возможность надевать конкретную шапку без `/scos give` |
| `smeltcosmetics.hat.*` | Все шапки (по умолчанию у OP) |

## 🔗 Плейсхолдеры PlaceholderAPI

Префикс: `smeltcosmetics`

| Плейсхолдер | Возвращает |
| --- | --- |
| `%smeltcosmetics_hat%` | ID надетой шапки или `none` |
| `%smeltcosmetics_hat_name%` | Название надетой шапки (без цветовых кодов) или `none` |
| `%smeltcosmetics_has_<id>%` | `true`/`false` — есть ли шапка (право или выдача) |
| `%smeltcosmetics_wearing_<id>%` | `true`/`false` — надета ли сейчас |

## 🧩 Экспорт из Blockbench и интеграция с DeluxeMenus

**Экспорт из Blockbench:**

1. Смоделируйте шапку в Blockbench (формат **Java Block/Item**)
2. **File → Export → Export Block/Item Model** → `assets/smeltcosmetics/models/item/hat_crown.json`
3. **File → Export → Export Texture** → `assets/smeltcosmetics/textures/item/hat_crown.png`
4. Для анимации продублируйте модель с разными позами (`hat_crown_f1.json`, `f2`, `f3`…) и перечислите их в `frames`

**DeluxeMenus** — скопируйте `deluxe-menus/hats_menu.yml` в `plugins/DeluxeMenus/menus/`. Статус проверяется через `%smeltcosmetics_has_<id>%`, надетая шапка — через `%smeltcosmetics_wearing_<id>%`, клик вызывает `/scos toggle`.

## 🏗️ Структура проекта

```text
SmeltCosmetics/
├── pom.xml
├── .github/workflows/build.yml
├── deluxe-menus/hats_menu.yml
└── src/main/
    ├── java/com/smeltcosmetics/
    │   ├── SmeltCosmetics.java
    │   ├── animation/AnimationManager.java
    │   ├── command/ScosCommand.java
    │   ├── hat/Hat.java, HatManager.java
    │   ├── listener/PlayerListener.java
    │   ├── manager/PlayerDataManager.java
    │   ├── pack/PackTemplateGenerator.java
    │   └── papi/SmeltExpansion.java
    └── resources/
        ├── plugin.yml
        ├── config.yml
        └── cosmetics.yml
```

## 🔨 Сборка из исходников

Нужны JDK 21 и Maven:

```bash
mvn clean package
# Готовый JAR: target/SmeltCosmetics-1.0.0.jar
```

Сборка также настроена в GitHub Actions (`.github/workflows/build.yml`) — артефакт `SmeltCosmetics-jar` прикрепляется к каждому прогону.

## 🛠️ Частые проблемы

* **Не видно модель шапки:** проверьте, что `pack.mcmeta` в корне архива, ключи в `cosmetics.yml` имеют вид `smeltcosmetics:hat_crown`, а в ресурспаке есть `assets/smeltcosmetics/items/<id>.json` и `models/item/<id>.json`. Обновите пак через `F3+T`.
* **Не работает flipbook-анимация:** убедитесь, что `animation.flipbook: true`, список `frames` не пуст и каждый кадр есть в ресурспаке. Помните: `frame-interval` задаётся в тиках (`20` = 1 сек).
* **Не появляется `ItemDisplay`-оверлей:** включите `animation.display-mode: true` и укажите `display-type` (`bob`/`spin`/`pulse`).
* **Не подхватываются плейсхолдеры:** проверьте строку `PlaceholderAPI hooked.` в логе и протестируйте `/papi parse me %smeltcosmetics_hat%`.
* **Шапка слетает после перезахода:** проверьте выдачу через `/scos give` или запись в `players.yml`.

## 📄 Лицензия

MIT — свободное использование и модификация с указанием авторства.

</details>