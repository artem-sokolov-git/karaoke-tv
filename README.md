<a id="readme-top"></a>

[![CI](https://img.shields.io/github/actions/workflow/status/artem-sokolov-git/karaoke-tv/ci.yml?branch=main&style=for-the-badge&label=сборка)](https://github.com/artem-sokolov-git/karaoke-tv/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/artem-sokolov-git/karaoke-tv?style=for-the-badge&label=лицензия)](LICENSE)
[![Release](https://img.shields.io/github/v/release/artem-sokolov-git/karaoke-tv?style=for-the-badge&label=версия)](https://github.com/artem-sokolov-git/karaoke-tv/releases/latest)

<div align="center">
  <img src="design/banner.svg" alt="karaoke-tv" width="320">

  <h3>karaoke-tv</h3>

  <p>
    Караоке для Android TV: песни из каналов YouTube, смена тональности и скорости с пульта
    <br />
    <a href="https://github.com/artem-sokolov-git/karaoke-tv/releases/latest"><strong>Скачать APK »</strong></a>
  </p>
</div>

<details>
  <summary>Оглавление</summary>
  <ol>
    <li><a href="#о-проекте">О проекте</a></li>
    <li><a href="#как-пользоваться">Как пользоваться</a></li>
    <li><a href="#установка">Установка</a></li>
    <li><a href="#сборка">Сборка</a></li>
    <li><a href="#журнал">Журнал</a></li>
    <li><a href="#планы">Планы</a></li>
    <li><a href="#лицензия">Лицензия</a></li>
    <li><a href="#благодарности">Благодарности</a></li>
  </ol>
</details>

## О проекте

Приложение только для караоке: выбираете каналы YouTube с караоке-версиями песен, находите песню с пульта или голосом и поёте. Тональность меняется по полутонам без изменения скорости, а скорость — без изменения тональности.

- Поиск с телефонной клавиатуры: одно нажатие на клавишу с четырьмя буквами, приложение угадывает слово.
- Если песни нет в каналах, тот же поиск находит её на YouTube.
- Папки «Недавние», «Избранное» и «Каналы», очередь песен, полоса времени песни.
- Работает на Android TV и Fire TV, Android 8 и новее.

Приложение для личного использования: видео получаются неофициальным способом, через NewPipeExtractor.

### На чём сделано

- Kotlin, Jetpack Compose for TV
- Media3 ExoPlayer — видео и звук, тональность и скорость
- NewPipeExtractor — песни каналов, поиск и ссылки на видео YouTube
- Room — каналы, песни, избранное
- Coil — картинки каналов и песен

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Как пользоваться

**Поиск.** Песни набираются как на кнопочном телефоне: на клавише четыре буквы, для каждой буквы достаточно одного нажатия. Вверху показано самое вероятное слово. Русскими буквами находятся и латинские названия, похожие по звучанию. Клавиши «ABC» и «123» открывают латиницу и цифры. Кнопка «Голос» под клавиатурой видна там, где распознавание речи доступно приложениям; на Fire TV его нет.

**YouTube.** Если в каналах песни нет, приложение показывает подсказки YouTube к набранным буквам, а по голосу сразу находит песни. Строка «Искать на YouTube» в конце списка ищет там, даже если в каналах что-то нашлось. Включённая песня остаётся в приложении, дальше её находит и обычный поиск.

**Каналы.** Папка «Каналы» на главном экране, затем поиск по части названия или по имени из ссылки: для `youtube.com/@имя_канала` это `имя_канала`. В приложение попадают видео с пометкой «караоке», «karaoke» или «минус».

**Избранное и папки.** Удержание OK на песне добавляет её в избранное или убирает оттуда. OK на папке открывает её, удержание OK включает все её песни подряд.

**Пульт в плеере.**

| Кнопка | Действие |
|---|---|
| ↑ / ↓ | тональность на полутон выше / ниже |
| ← / → | медленнее / быстрее |
| OK | пауза |
| Удержание OK | в избранное |
| ☰ или удержание «Назад» | очередь песен |
| ⏪ / ⏩ | на 10 секунд назад / вперёд |
| «Назад» | закрыть песню |

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Установка

1. Скачайте `karaoke-tv-<версия>.apk` из [Releases](https://github.com/artem-sokolov-git/karaoke-tv/releases/latest).
2. Включите на телевизоре отладку по сети и установите APK:

   ```bash
   adb connect <IP телевизора>:5555
   adb -s <IP телевизора>:5555 install -r karaoke-tv-<версия>.apk
   ```

APK из Releases подписан тем же ключом, что и прежние версии, поэтому обновление встаёт поверх установленного и сохраняет каналы и избранное.

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Сборка

Нужны JDK 17 и Android SDK (платформа 37.1, build-tools 36.0.0). Путь к SDK указывается в `local.properties`:

```properties
sdk.dir=/opt/homebrew/share/android-commandlinetools
```

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew :app:assembleRelease
```

APK появится в `app/build/outputs/apk/release/app-release.apk`. Для телевизора нужна именно эта оптимизированная сборка: отладочная (`assembleDebug`) работает на нём заметно медленнее.

Сборка подписывается ключом `~/.android/debug.keystore`. С другим ключом приложение не обновится поверх установленного: его придётся удалить вместе со списком каналов.

### GitHub Actions

- **CI** (`.github/workflows/ci.yml`) — на каждый push в `main` и pull request: сборка APK, тесты, lint. APK лежит в результатах запуска.
- **Release** (`.github/workflows/release.yml`) — тег `vX.Y.Z` собирает подписанный APK и публикует его в Releases. Тег должен совпадать с `versionName` в `app/build.gradle.kts`.

Ключ подписи хранится в секрете репозитория `SIGNING_KEYSTORE`:

```bash
base64 -i ~/.android/debug.keystore | gh secret set SIGNING_KEYSTORE
```

Выпуск версии:

```bash
git tag v0.3.0
git push origin v0.3.0
```

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Журнал

Приложение записывает события и ошибки в файл на телевизоре: запуск, время до звука песни, отклонённые ссылки, запросы к YouTube, падения. Последние строки журнала:

```bash
scripts/journal.sh <IP телевизора> [число строк]
```

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Планы

- [x] Поиск с телефонной клавиатуры и голосом
- [x] Свои каналы, избранное, очередь
- [x] Поиск песен на YouTube
- [x] Журнал и понятные ошибки
- [ ] Быстрее запускать песни, если YouTube отклонил первую ссылку

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Лицензия

GPL-3.0, см. [LICENSE](LICENSE). Та же лицензия у NewPipeExtractor, который входит в APK.

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Благодарности

- [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) — доступ к YouTube без официального API
- [SmartTube](https://github.com/yuliskov/SmartTube) — пример приложения YouTube для Android TV
- [Best-README-Template](https://github.com/othneildrew/Best-README-Template) — основа этого README

<p align="right">(<a href="#readme-top">наверх</a>)</p>
