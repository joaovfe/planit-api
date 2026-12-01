#!/usr/bin/env sh
# Resume target/site/jacoco/jacoco.csv (já restrito ao escopo pelo pom) em Markdown.
# Uso: scripts/coverage-summary.sh [caminho/do/jacoco.csv]
csv="${1:-target/site/jacoco/jacoco.csv}"
if [ ! -f "$csv" ]; then
  echo "Relatório JaCoCo não encontrado em $csv."
  exit 0
fi
awk -F, 'NR > 1 {
  im += $4; ic += $5; bm += $6; bc += $7; lm += $8; lc += $9; mm += $12; mc += $13
}
END {
  printf "| Contador | Cobertos | Total | Cobertura |\n|---|---|---|---|\n"
  printf "| Linhas | %d | %d | %.1f%% |\n", lc, lc + lm, (lc + lm) ? 100 * lc / (lc + lm) : 0
  printf "| Branches | %d | %d | %.1f%% |\n", bc, bc + bm, (bc + bm) ? 100 * bc / (bc + bm) : 0
  printf "| Métodos | %d | %d | %.1f%% |\n", mc, mc + mm, (mc + mm) ? 100 * mc / (mc + mm) : 0
  printf "| Instruções | %d | %d | %.1f%% |\n", ic, ic + im, (ic + im) ? 100 * ic / (ic + im) : 0
}' "$csv"
