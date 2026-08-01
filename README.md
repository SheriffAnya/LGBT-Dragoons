# LGBTDragoons

Плагин для Paper 1.21.11 (работает и на более новых версиях, например 26.x):
переименовывает Enderdragon'ов в "ЛГБТ Дракон". Радужная текстура дракона
раздаётся отдельно от плагина — стандартным серверным ресурспаком через
`server.properties`.

## Как это работает

1. При спавне (и при старте сервера — для уже существующего дракона в Крае)
   плагин задаёт мобу `EnderDragon` кастомное имя из `config.yml` (по
   умолчанию разноцветное "ЛГБТ Дракон").

2. Ресурспак с радужной текстурой дракона (`resourcepack/`) собирается
   Maven'ом в отдельный файл `target/resourcepack.zip` — он **не** зашит в
   jar плагина. Серверу нужно указать его URL и SHA-1 через
   `server.properties` (см. раздел «Установка»).

## Только ресурспак, без плагина

Если переименование дракона не нужно, а нужна только радужная текстура —
плагин вообще не обязателен. Скачайте `resourcepack.zip` из
[Releases](https://github.com/SheriffAnya/LGBT-Dragoons/releases) и
пропишите его в `server.properties` вашего сервера (любого — Paper, Spigot,
Vanilla), как описано в разделе «Установка», просто пропустив шаг с
`LGBTDragoons-*.jar`.

## Ссылка на resourcepack.zip

Готовый `resourcepack.zip` лежит в Releases этого репозитория:
[github.com/SheriffAnya/LGBT-Dragoons/releases](https://github.com/SheriffAnya/LGBT-Dragoons/releases) —
берите прямую ссылку на файл из последнего релиза.

Либо хостите сами: соберите проект (`mvn package`) — файл появится в
`target/resourcepack.zip`, залейте его на любой хостинг, отдающий статику
по прямой ссылке.

## Сборка

Нужны JDK 21+ и Maven.

```bash
mvn package
```

Результат:
- `target/LGBTDragoons-1.0.0.jar` — сам плагин (только переименование дракона).
- `target/resourcepack.zip` — ресурспак с радужной текстурой.

## Установка

1. Положите `LGBTDragoons-1.0.0.jar` в `plugins/` сервера Paper.

2. В `server.properties` пропишите:
   ```properties
   resource-pack=<прямая ссылка на resourcepack.zip из Releases или со своего хостинга>
   resource-pack-sha1=<хэш из sha1sum>
   require-resource-pack=true
   resource-pack-prompt={"text":"На сервере включён радужный ресурспак ЛГБТ-драконов."}
   ```
   `require-resource-pack=true` важно: если оставить необязательным, а у
   игрока в настройках клиента `Options > Resource Packs > Server Resource
   Packs` стоит `Disabled`, клиент молча проигнорирует пак без единой
   ошибки — это самая частая причина, когда кажется, что "ресурспак не
   сработал". `resource-pack-prompt` — именно JSON текстового компонента
   (`{"text":"..."}"`), обычная строка не распарсится.
3. Перезапустите сервер.

Ресурспак совместим с клиентами от 1.8 до 26.2 включительно (`pack.mcmeta`
задаёт широкий диапазон `min_format`/`max_format`), подключение более
старых/новых клиентов идёт через ViaVersion/ViaBackwards.

## Команды и права

- `/lgbtdragoons reload` — перечитать `config.yml` и переименовать уже
  заспавненных драконов. Право: `lgbtdragoons.admin` (по умолчанию — у оператора).

## Настройка имени и цвета

В `config.yml`:

```yaml
dragon-name: "&dЛГБТ &6Д&eр&aа&bк&5о&dн"
```

Используются стандартные цветовые коды Minecraft (`&`).
