<p align="center">
  <img src="docs/marwogram-icon.png" width="128" alt="MarwoGram">
</p>

<h1 align="center">MarwoGram</h1>

<p align="center">
  Кастомный Android-клиент Telegram от <b>vederl</b>, объединяющий систему плагинов <b>exteraGram</b>, приватность <b>AyuGram</b> и стили/фишки <b>MawGram</b> в одной вкладке настроек.
</p>

<p align="center">
  <a href="https://github.com/vederl/MarwoGram"><img src="https://img.shields.io/badge/GitHub-MarwoGram-7C3AED.svg" alt="GitHub"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-orange.svg" alt="License"></a>
</p>

> [!WARNING]
> Проект находится в ранней стадии разработки: в сборках **имеются баги, недоработки и ошибки** (часть функций ещё дорабатывается и тестируется).

---

## Что внутри

Все стили, модули и переключатели собраны в **одной вкладке настроек MarwoGram** (`MarwoGramPreferencesActivity`):

- **Система плагинов (exteraGram)**
  - Встроенный Python SDK ([`plugins-pysdk`](plugins-pysdk/README.md)) на базе Chaquopy и LSPlant.
  - Каталог плагинов, хуки методов и собственные настройки для каждого плагина.

- **Функции AyuGram**
  - **Ghost Mode (Режим призрака)**: скрытие статуса прочтения, онлайна, набора текста и записи голосовых, чтение после отправки, автоматическая отправка отложенными сообщениями.
  - **История и сохранение**: сохранение удалённых сообщений и истории редактирования в локальную БД (`AyuDatabase`), сохранение медиа, форматирования и реакций.
  - **Дополнительно**: отключение рекламы в каналах (`disableAds`), локальный Telegram Premium (`localPremium`), RegEx-фильтры сообщений, тумблер призрака и кнопка выхода в боковом меню.

- **Стили и фишки MawGram**
  - **4 стиля интерфейса**: `Telegram`, `baseMD3`, `MD3E (Expressive)` и `Glass + MD3E` (со стеклом, скруглениями и размытием).
  - **Анимации и визуал**: котики на панели ввода (`Komaru`), анимация печати (`Свечение`, `Волна`, `Искры`), звуки интерфейса (`Bass Sounds`), музыкальный остров (`Now Playing`).
  - **UX и приватность**: `Side Rail`, `Quick Chats Bar`, режим стримера (`Streamer Mode`), сворачивание флуда, радар ключевых слов, автосохранение одноразовых медиа, защита от утечки секретов.
  - **Оптимизация и LiteGram**: профили производительности (`Ultra`, `Balanced`, `Battery Saver`, `Turbo`) и скрытие лишних разделов (Wallet, Stars, Gifts, Calls).

## Варианты сборки (Flavors)

| Flavor | Описание | ABI |
|--------|----------|-----|
| `full` | Полная версия с Python-рантаймом и поддержкой плагинов | `armeabi-v7a`, `arm64-v8a` |
| `lite` | Облегчённая версия без Python и движка плагинов | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

## Сборка из исходников

1. Клонируйте репозиторий с подмодулями:
   ```bash
   git clone --recursive https://github.com/vederl/MarwoGram.git
   cd MarwoGram
   ```
2. Добавьте `APP_ID` и `APP_HASH` (получить можно на [my.telegram.org](https://my.telegram.org)) в `local.properties` или переменные окружения, а также `google-services.json` в `TMessagesProj/`.
3. Соберите APK через Gradle:
   ```bash
   ./gradlew assembleFullAfatRelease
   ```

## Благодарности и лицензия

- База и движок плагинов: [exteraSquad/exteraGram](https://github.com/exteraSquad/exteraGram)
- Функции приватности и сохранения: [AyuGram/AyuGram4A](https://github.com/AyuGram/AyuGram4A)
- Идеи стилей и UX-фишек: [mawwki/MawGram](https://github.com/mawwki/MawGram)

Проект распространяется под лицензией **GNU GPL v3.0** — подробности в файле [LICENSE](LICENSE).
