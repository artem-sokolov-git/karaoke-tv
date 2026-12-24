#!/bin/sh
# Показывает журнал приложения с телевизора: scripts/journal.sh <адрес> [число последних строк]
set -e
device="$1:5555"
adb connect "$device" >/dev/null
folder=/sdcard/Android/data/app.karaoketv/files
if adb -s "$device" shell "test -r $folder/journal.txt"; then
    adb -s "$device" shell "cat $folder/journal.old.txt $folder/journal.txt 2>/dev/null" | tail -n "${2:-300}"
else
    echo "Файл журнала недоступен, показываю недавние записи из logcat" >&2
    adb -s "$device" logcat -d -v raw -s KaraokeTV | grep -v '^--------- beginning of' | tail -n "${2:-300}"
fi
