#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
if [ "$#" -eq 1 ] && [ "$1" = "--release" ]; then
  for tool in kotlinc java; do
    if ! command -v "$tool" >/dev/null 2>&1; then
      echo "Release checks require $tool on PATH" >&2
      exit 1
    fi
    "$tool" -version
  done
elif [ "$#" -ne 0 ]; then
  echo "Usage: sh scripts/check.sh [--release]" >&2
  exit 2
fi
python3 -B scripts/toolkit.py check
python3 -B -m unittest discover -s tests -v
python3 -B examples/request_generation.py
