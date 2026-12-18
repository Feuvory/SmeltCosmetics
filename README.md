# SmeltCosmetics

Простой и аккуратный плагин косметики **только для шапок (hats)** под **Purpur/Paper 1.21.4+**.
Поддерживает модели из Blockbench (JSON), текстуры через `item_model`, кадровую анимацию (flipbook),
`ItemDisplay`-оверлеи (bob / spin / pulse), PlaceholderAPI и DeluxeMenus.
Хранилище — простой `players.yml` с асинхронным сохранением (никаких БД).

---

## Требования

| Компонент | Версия |
|---|---|
| Java | **21** |
| Сервер | **Purpur 1.21.4+** (или Paper 1.21.4+, сборки линейки 1.21.4/26.1.x) |
| PlaceholderAPI | 2.11.x (опционально, но рекомендовано) |
| DeluxeMenus | любая актуальная версия (опционально, для меню шапок) |

Плагин использует `ItemMeta#setItemModel(NamespacedKey)` — **не** `CustomModelData` (устарел для моделей в 1.21.4).

## Установка

1. Соберите `.jar` (см. ниже) или возьмите готовый `SmeltCosmetics-1.0.0.jar`.
2. Положите jar в папку `plugins/`.
3. Установите **PlaceholderAPI** (если нужны плейсхолдеры).
4. Перезапустите сервер.
5. Выполните `/scos pack` — в `plugins/SmeltCosmetics/pack-template/` появится шаблон ресурспака.
6. Замените в шаблоне модели (`models/item/*.json`) экспортами из Blockbench и текстуры (`textures/item/*.png`) своими.
7. Заархивируйте содержимое `pack-template/` в zip → получите ресурспак. Раздайте игрокам (через `server-resource-packs` в `server.properties` или плагин-дистрибьютор).

## Сборка

Нужны JDK 21 и Maven:

```bash
mvn clean package
# готовый jar: target/SmeltCosmetics-1.0.0.jar
```

Сборка также настроена на GitHub Actions (см. `.github/workflows/build.yml`) — артефакт `SmeltCosmetics-jar` прикрепляется к каждому прогону.

## Команды

| Команда | Право | Описание |
|---|---|---|
| `/scos equip <player> <id>` | `smeltcosmetics.use` | Надеть шапку игроку |
| `/scos unequip <player>` | `smeltcosmetics.use` | Снять шапку |
| `/scos toggle <player> <id>` | `smeltcosmetics.use` | Надеть, если не надета / снять, если надета |
| `/scos give <player> <id>` | `smeltcosmetics.admin` | Выдать шапку (донат/кейсы) — запись в `players.yml` |
| `/scos take <player> <id>` | `smeltcosmetics.admin` | Изъять шапку (снимет с головы, если надета) |
| `/scos reload` | `smeltcosmetics.admin` | Перезагрузить `config.yml` и `cosmetics.yml` |
| `/scos pack` | `smeltcosmetics.admin` | Сгенерировать шаблон ресурспака |
| `/scos list` | `smeltcosmetics.use` | Список шапок |

### Права

| Право | Описание |
|---|---|
| `smeltcosmetics.use` | Базовый доступ к `/scos` (по умолчанию у всех) |
| `smeltcosmetics.admin` | Админ-команды: `give`/`take`/`reload`/`pack` (по умолчанию у OP) |
| `smeltcosmetics.hat.<id>` | Возможность надевать конкретную шапку без `/scos give` |
| `smeltcosmetics.hat.*` | Все шапки (по умолчанию у OP) |

Владение шапкой = выдача через `/scos give` **или** право `smeltcosmetics.hat.<id>`.

## PlaceholderAPI (префикс `smeltcosmetics`)

| Плейсхолдер | Возвращает |
|---|---|
| `%smeltcosmetics_hat%` | ID надетой шапки или `none` |
| `%smeltcosmetics_hat_name%` | Название надетой шапки (без цветовых кодов) или `none` |
| `%smeltcosmetics_has_<id>%` | `true`/`false` — есть ли шапка (право или выдача) |
| `%smeltcosmetics_wearing_<id>%` | `true`/`false` — надета ли сейчас |

## Конфиги

### `config.yml`

```yaml
settings:
  autosave-interval-ticks: 6000   # период автосохранения players.yml
  messages: { ... }               # все сообщения плагина
pack:
  format: 46                      # pack_format для 1.21.4
  description: "SmeltCosmetics hats"
```

### `cosmetics.yml` — каталог шапок

```yaml
hats:
  crown:
    name: "&6&lКорона"                     # отображаемое имя (&-коды)
    material: PAPER                        # базовый предмет
    item-model: "smeltcosmetics:hat_crown" # статичная модель (NamespacedKey)
    frames:                                # кадры flipbook (опционально)
      - "smeltcosmetics:hat_crown_f1"
      - "smeltcosmetics:hat_crown_f2"
      - "smeltcosmetics:hat_crown_f3"
    frame-interval: 6                      # тиков между кадрами (20 = 1 сек)
    animation:
      flipbook: true                       # смена item_model по кадрам
      display-mode: true                   # ItemDisplay-оверлей над головой
      display-type: bob                    # bob | spin | pulse
```

- **flipbook** — сервер каждые `frame-interval` тиков меняет `item_model` надетого предмета по кругу.
- **display-mode** — над головой появляется `ItemDisplay` с той же моделью:
  - `bob` — покачивание вверх-вниз с лёгким поворотом;
  - `spin` — вращение вокруг вертикальной оси;
  - `pulse` — пульсация масштаба.
  Сущность помечена через `PersistentDataContainer`, не сохраняется (`persistent: false`)
  и гарантированно удаляется при выходе/смерти игрока, снятии шапки и выключении плагина.

### `players.yml`

Формат хранения (редактировать вручную не рекомендуется):

```yaml
players:
  9f3c2a4e-....:
    owned:
      - crown
      - halo
    equipped: crown
```

## Экспорт шапки из Blockbench

1. Смоделируйте шапку в Blockbench (формат **Java Block/Item**).
2. **File → Export → Export Block/Item Model** → сохраните как `hat_crown.json`.
3. Положите JSON в `assets/smeltcosmetics/models/item/hat_crown.json` внутри ресурспака
   (в шаблоне от `/scos pack` уже лежат заглушки с правильными именами — просто замените файлы).
4. Текстуру из Blockbench (`File → Export → Export Texture`) положите в `assets/smeltcosmetics/textures/item/hat_crown.png`.
5. Для анимации продублируйте модель с разными позами (`hat_crown_f1.json`, `f2`, `f3`…) и перечислите их в `frames`.
6. Соберите ресурспак: zip-архив, в корне которого `pack.mcmeta` и папка `assets/`.

## DeluxeMenus

Готовый пример меню лежит в `deluxe-menus/hats_menu.yml` — скопируйте его в `plugins/DeluxeMenus/menus/`.
Статус каждой шапки проверяется через `%smeltcosmetics_has_<id>%`, надетая — через `%smeltcosmetics_wearing_<id>%`,
клик вызывает `/scos toggle`. Пример рассчитан на то, что меню открывает игрок сам (команда `scos` доступна игрокам).

## Частые проблемы

**Не видно модель шапки (обычный предмет).**
Ресурспак не применён или пути не совпадают. Проверьте: `pack.mcmeta` в корне архива, ключи в `cosmetics.yml`
вида `smeltcosmetics:hat_crown`, наличие `assets/smeltcosmetics/items/hat_crown.json` и
`assets/smeltcosmetics/models/item/hat_crown.json`. Проверьте, что `F3+T`/перезаход обновили ресурспак.

**Анимация flipbook не работает.**
Убедитесь, что `animation.flipbook: true` и задан непустой список `frames`; каждый кадр — отдельный `item_model`
с файлами в ресурспаке (`items/hat_crown_f1.json` и т.д.). Помните: `frame-interval` в тиках (20 = 1 сек).

**Не появляется ItemDisplay-оверлей.**
Нужно `animation.display-mode: true` и корректный `display-type` (`bob`/`spin`/`pulse`).
Оверлей появляется только пока шапка надета.

**Плейсхолдеры не подхватываются.**
PlaceholderAPI должен стоять и расширение зарегистрировано (в логе при старте: `PlaceholderAPI hooked.`).
Проверка: `/papi parse me %smeltcosmetics_hat%`.

**Шапка слетает после перезахода.**
Это нормально при пустом слоте головы только если у игрока нет права/выдачи — иначе плагин вернёт шапку автоматически.
Проверьте `players.yml` и выдачу `/scos give`.

## Структура проекта

```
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
