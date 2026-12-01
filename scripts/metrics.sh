#!/usr/bin/env sh
# Métricas do escopo em Markdown: LOC (cloc) e complexidade (lizard).
# Uso: scripts/metrics.sh   (a partir da raiz; precisa de cloc e lizard no PATH)
files=$(sh scripts/scope-files.sh)
echo "### Tamanho (cloc)"
echo
echo '```text'
echo "$files" | cloc --list-file=- 2>/dev/null | tail -n 6
echo '```'
echo
echo "### Complexidade (lizard)"
echo
echo '```text'
# shellcheck disable=SC2086
lizard $files 2>/dev/null | tail -n 12
echo '```'
echo
echo "Maiores métodos por NLOC (NLOC, CCN, método):"
echo
echo '```text'
# shellcheck disable=SC2086
lizard --csv $files 2>/dev/null | sort -t, -k1 -nr | head -n 5 \
  | awk -F, '{ split($6, a, "@"); gsub(/"/, "", a[1]); print $1 ", " $2 ", " a[1] }'
echo '```'
