#!/usr/bin/env sh
# Lista os arquivos .java do escopo da refatoração (docs/escopo.txt + pacote common, criado por R4/R7).
# Uso: scripts/scope-files.sh   (a partir da raiz do repositório)
base=src/main/java/com/planit/api
for d in trips destination GoogleAI baggage common; do
  [ -d "$base/$d" ] && find "$base/$d" -name '*.java'
done
for r in BaggageItemRepository DestinationFavoriteRepository DestinationRepository \
         DestinationTypeRepository TripRepository; do
  [ -f "$base/repositories/$r.java" ] && echo "$base/repositories/$r.java"
done
exit 0
