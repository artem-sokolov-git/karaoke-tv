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
- Эффект «Старый телевизор» для видео.
- Новые версии приложение находит само и показывает, что изменилось.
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
./gradlew :app:assembleRelease
```

APK появится в `app/build/outputs/apk/release/app-release.apk`. Для телевизора нужна именно эта оптимизированная сборка: отладочная (`assembleDebug`) работает на нём заметно медленнее.

Сборка подписывается ключом `~/.android/debug.keystore`. С другим ключом приложение не обновится поверх установленного: его придётся удалить вместе со списком каналов.

### GitHub Actions

- **CI** (`.github/workflows/ci.yml`) — на каждый push в `main` и pull request: сборка APK, тесты, lint. APK лежит в результатах запуска.
- **Release** (`.github/workflows/release.yml`) — на каждый push в `main`: если версии из `versionName` ещё нет в Releases, собирает подписанный APK, ставит тег `vX.Y.Z` и публикует выпуск.

Ключ подписи хранится в секрете репозитория `SIGNING_KEYSTORE`:

```bash
base64 -i ~/.android/debug.keystore | gh secret set SIGNING_KEYSTORE
```

Чтобы выпустить версию, поднимите `versionCode` и `versionName` в `app/build.gradle.kts` и опишите изменения в [CHANGELOG.md](CHANGELOG.md). После слияния в `main` она выйдет сама. Описание попадёт в Releases и на экран обновления в приложении, без него выпуск не соберётся.

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Как сообщить о проблеме

Нажмите «Сообщить о проблеме» на главном экране или OK, когда плеер показывает ошибку, и наведите камеру телефона на QR-код. Откроется форма GitHub, где уже указаны версия, модель устройства и последние ошибки. Допишите, что вы делали и что получилось, и отправьте.

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Планы

- [x] Поиск с телефонной клавиатуры и голосом
- [x] Свои каналы, избранное, очередь
- [x] Поиск песен на YouTube
- [x] Журнал и понятные ошибки
- [x] Сообщение о проблеме через QR-код
- [x] Обновление из приложения
- [x] Подсказка про кнопки пульта во время песни

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Лицензия

Проект распространяется по лицензии [GPL-3.0](LICENSE): его можно свободно использовать, изменять и распространять, но производные версии должны оставаться открытыми под той же лицензией.

<p align="right">(<a href="#readme-top">наверх</a>)</p>

## Благодарности

- [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) — доступ к YouTube без официального API
- Шрифты [Dela Gothic One](https://github.com/syakuzen/DelaGothic) и [M PLUS Rounded 1c](https://fonts.google.com/specimen/M+PLUS+Rounded+1c), лицензия [OFL](licenses/OFL.txt)
- [Best-README-Template](https://github.com/othneildrew/Best-README-Template) — основа этого README

<p align="right">(<a href="#readme-top">наверх</a>)</p>
