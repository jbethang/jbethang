#!/usr/bin/env bash
set -euo pipefail
root="$1"
out="$2"
mkdir -p "$out"
export DISPLAY=:97
Xvfb "$DISPLAY" -screen 0 1280x800x24 -nolisten tcp >/tmp/tool-guide-xvfb.log 2>&1 & xvpid=$!
trap 'kill "$xvpid" 2>/dev/null || true' EXIT
sleep 2
for tool in webguard soc; do
    rm -f "$out/$tool.done"
    xterm -geometry 104x35+20+14 -fa "DejaVu Sans Mono" -fs 13 -bg "#0b111a" -fg "#e5edf9" -T "$tool | CH1N CY63R" -e bash "$root/visual-guide/terminal-demo.sh" "$tool" "$root" "$out" & termpid=$!
    ffmpeg -hide_banner -loglevel error -y -f x11grab -video_size 1280x800 -framerate 12 -i "$DISPLAY.0" -vf "scale=1080:-2" -c:v libx264 -preset fast -crf 27 -movflags +faststart -an "$out/$tool-walkthrough.mp4" & vidpid=$!
    for i in {1..90}; do
        [[ -e "$out/$tool.done" ]] && break
        if ! kill -0 "$termpid" 2>/dev/null; then break; fi
        sleep 1
    done
    kill -INT "$vidpid" 2>/dev/null || true; wait "$vidpid" || true
    wait "$termpid" || true
    test -f "$out/$tool.done"
    rm -f "$out/$tool.done"
    ffprobe -v error -show_entries format=duration,size -of json "$out/$tool-walkthrough.mp4"
done
