#!/usr/bin/env bash

set -euo pipefail

HOST="${1:-127.0.0.1}"
PORT="${2:-1502}"
PAYLOAD="${3:-PING}"
TIMEOUT_SECONDS="${4:-2}"

if command -v nc >/dev/null 2>&1; then
  printf "%s" "$PAYLOAD" | nc -w "$TIMEOUT_SECONDS" "$HOST" "$PORT"
  exit 0
fi

echo "nc (netcat) is required for this script." >&2
echo "Install it and re-run, for example: sudo apt-get install -y netcat-openbsd" >&2
exit 1
