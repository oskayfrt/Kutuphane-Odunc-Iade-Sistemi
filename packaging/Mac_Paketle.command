#!/bin/bash
set -Eeuo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
MAVEN_EXECUTABLE="$(command -v mvn || true)"
if [[ -z "$MAVEN_EXECUTABLE" ]]; then
  MAVEN_EXECUTABLE='/Users/yunusemrekul/Documents/Codex/2026-10-26/referenced-chatgpt-conversation-this-is-an/work/maven-user-home/wrapper/dists/apache-maven-3.9.11/a2d47e15/bin/mvn'
fi
export MAVEN_EXECUTABLE
python3 packaging/build_native.py --type dmg
echo 'Paketler dist klasorunde.'
read -r -p 'Kapatmak icin Enter: ' _response || true
