#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

LAUNCHER="console/build/install/console/bin/console"

echo "Building console game (incremental)..."
./gradlew :console:installDist --console=plain -q

if [[ ! -x "$LAUNCHER" ]]; then
    echo "Build failed: launcher not found at $LAUNCHER" >&2
    exit 1
fi

exec "$LAUNCHER" "$@"
