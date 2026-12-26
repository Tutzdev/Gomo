#!/usr/bin/env bash
set -euo pipefail

VERSAO="${VERSAO//[[:space:]]/}"

die() { echo "::error::$*"; exit 1; }

if [[ -z "$VERSAO" ]]; then
  SHA="$(git rev-parse "origin/$BRANCH")"
else
  [[ "$VERSAO" =~ ^(v[0-9]+|[0-9a-f]{7,40})$ ]] || die "Versão inválida: use v2, por exemplo, ou o código do commit."
  SHA="$(git rev-parse --verify --quiet "$VERSAO^{commit}")" || die "A versão $VERSAO não existe."
fi

git merge-base --is-ancestor "$SHA" "origin/$BRANCH" || die "$VERSAO não faz parte da $BRANCH."

ANTERIOR="$(git tag --list 'v[0-9]*' | grep -E '^v[0-9]+$' | sort -V | tail -1 || true)"
TAG="$(git tag --points-at "$SHA" | grep -E '^v[0-9]+$' | sort -V | tail -1 || true)"
NOVA=false

if [[ -z "$TAG" ]]; then
  NOVA=true
  NUMERO="${ANTERIOR#v}"
  TAG="v$(( ${NUMERO:-0} + 1 ))"
fi

{
  echo "sha=$SHA"
  echo "tag=$TAG"
  echo "anterior=$ANTERIOR"
  echo "nova=$NOVA"
} >> "$GITHUB_OUTPUT"

echo "### $TAG: $(git log -1 --format='%h %s' "$SHA")" >> "$GITHUB_STEP_SUMMARY"
