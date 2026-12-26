#!/usr/bin/env bash
set -euo pipefail

# A versão marcada como "Latest" na lista é sempre a que está no ar.
if [[ "$NOVA" != true ]]; then
  gh release edit "$TAG" --latest
  exit 0
fi

INTERVALO="$SHA"
[[ -z "$ANTERIOR" ]] || INTERVALO="$ANTERIOR..$SHA"

TITULO="${DESCRICAO:-$(git log -1 --format=%s "$SHA")}"

git log -n 50 --format='- %s (%h)' "$INTERVALO" > notas.md
gh release create "$TAG" --target "$SHA" --title "$TAG: $TITULO" --notes-file notas.md --latest
