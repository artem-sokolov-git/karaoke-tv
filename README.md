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
    <li><a href="#сборка">Сборка</a></li>
    <li><a href="#как-сообщить-о-проблеме">Как сообщить о проблеме</a></li>
    <li><a href="#планы">Планы</a></li>
    <li><a href="#лицензия">Лицензия</a></li>
    <li><a href="#благодарности">Благодарности</a></li>
  </ol>
</details>

## О проекте

Караоке на телевизоре: находите песню на YouTube и поёте, а пультом подстраиваете её под свой голос. Тональность меняется по полутонам и не влияет на скорость, скорость не влияет на тональность.

- Песни из выбранных вами каналов YouTube с караоке-версиями; если там нужной нет, тот же поиск находит её на всём YouTube.
- Поиск голосом или с пульта.
- Недавние песни, избранное и очередь.
- Работает на Android TV и Fire TV, Android 8 и новее.

### На чём сделано

- Kotlin, Jetpack Compose for TV
- Media3 ExoPlayer — видео и звук, тональность и скорость
- NewPipeExtractor — песни каналов, поиск и ссылки на видео YouTube
- Room — каналы, песни, избранное
- Coil — картинки каналов и песен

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

## Как сообщить о проблеме

Создайте [issue](https://github.com/artem-sokolov-git/karaoke-tv/issues/new) и укажите в нём:

1. Версию приложения и модель приставки или телевизора.
2. Что делали: какую песню или канал искали, какие кнопки нажимали.
3. Что ожидали и что получилось, текст сообщения на экране.
4. Строки журнала за это время.

Журнал — файл на телевизоре, в который приложение записывает события и ошибки: запуск, время до звука песни, отклонённые ссылки, запросы к YouTube, падения. В строке каждого запуска указаны версия приложения, модель устройства и версия Android. Последние строки журнала можно получить по сети:

```bash
scripts/journal.sh <IP телевизора> [число строк]
```

Для этого на телевизоре должна быть включена отладка по сети. Сам файл лежит в `Android/data/app.karaoketv/files/journal.txt`.

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Планы

- [x] Поиск с телефонной клавиатуры и голосом
- [x] Свои каналы, избранное, очередь
- [x] Поиск песен на YouTube
- [x] Журнал и понятные ошибки
- [ ] Вступление в приложении: как пользоваться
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
