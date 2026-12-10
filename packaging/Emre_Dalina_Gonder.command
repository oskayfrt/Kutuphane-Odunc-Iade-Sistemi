#!/bin/bash
set -Eeuo pipefail
trap 'echo "Islem durdu. Yukaridaki hatayi kontrol edin; force push yapilmadi."; read -r -p "Kapatmak icin Enter: " _reply || true' ERR
cd "$(dirname "${BASH_SOURCE[0]}")/.."
export GIT_PAGER=cat
[[ "$(git branch --show-current)" == 'presentation/v1.0.0' ]] || { echo 'Sunum dalinda degilsiniz.'; exit 1; }
[[ -z "$(git status --porcelain)" ]] || { echo 'Kaydedilmemis degisiklik var; once inceleyin.'; exit 1; }
git config user.name 'Yunus Emre Kul'
git config user.email 'yunusemrekul44@outlook.com'
git fetch origin
git merge --no-edit origin/main
git merge --no-edit origin/yunusemrekul/feature
MAVEN_EXECUTABLE="$(command -v mvn || true)"
if [[ -z "$MAVEN_EXECUTABLE" ]]; then
  MAVEN_EXECUTABLE='/Users/yunusemrekul/Documents/Codex/2026-10-26/referenced-chatgpt-conversation-this-is-an/work/maven-user-home/wrapper/dists/apache-maven-3.9.11/a2d47e15/bin/mvn'
fi
"$MAVEN_EXECUTABLE" -B -Djava.awt.headless=true clean verify
git push origin HEAD:refs/heads/yunusemrekul/feature
local_sha="$(git rev-parse HEAD)"
remote_sha="$(git ls-remote origin refs/heads/yunusemrekul/feature | cut -f1)"
[[ "$local_sha" == "$remote_sha" ]] || { echo 'Uzak dal dogrulamasi basarisiz.'; exit 1; }
echo "Gonderim dogrulandi: $local_sha"
echo 'GitHub uzerinde kendi dalinizi main ile birlestirebilirsiniz.'
echo 'DMG icin ayni klasordeki Mac_Paketle.command dosyasini calistirin.'
read -r -p 'Kapatmak icin Enter: ' _reply || true
