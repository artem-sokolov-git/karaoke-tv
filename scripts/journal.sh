#!/bin/sh
# Показывает журнал приложения с телевизора: scripts/journal.sh <адрес> [число последних строк]
set -e
device="$1:5555"
adb connect "$device" >/dev/null
folder=/sdcard/Android/data/app.karaoketv/files
adb -s "$device" shell "cat $folder/journal.old.txt $folder/journal.txt 2>/dev/null" | tail -n "${2:-300}"
