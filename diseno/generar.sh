#!/bin/bash
# Genera las imágenes a partir de tablero.html
cd "$(dirname "$0")"; D="$(pwd -W)"
for t in ${@:-a b c d e f}; do W=2000; H=1780; [ $t = d9 ] && W=2384 && H=2760; [ $t = d0 ] && W=2384; "/c/Program Files/Google/Chrome/Application/chrome.exe" --headless=new --disable-gpu --hide-scrollbars --user-data-dir="$(cygpath -m "${TMPDIR:-/tmp}")/gymshot" --force-device-scale-factor=1.5 --virtual-time-budget=9000 --window-size=$W,$H --screenshot="$D/alternativa-$t.png" "file:///$D/tablero.html?t=$t" 2>/dev/null
"/c/Program Files/Google/Chrome/Application/chrome.exe" --headless=new --disable-gpu --user-data-dir="$(cygpath -m "${TMPDIR:-/tmp}")/gymshot" --virtual-time-budget=9000 --window-size=$W,$H --dump-dom "file:///$D/tablero.html?t=$t" 2>/dev/null | grep -o 'data-libre="[^"]*"'; done
