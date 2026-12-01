#!/usr/bin/env python3
"""Fan-in, fan-out e instabilidade dos pacotes do escopo (a partir dos imports).

Uso: python3 scripts/package-metrics.py [raiz-do-projeto]
Fan-out (Ce): pacotes do projeto dos quais o pacote depende.
Fan-in (Ca): pacotes do projeto que dependem do pacote.
Instabilidade: I = Ce / (Ca + Ce).
"""
import collections
import pathlib
import re
import sys

ROOT = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else ".")
BASE = ROOT / "src/main/java"
PREFIX = "com.planit.api."
SCOPE = [
    "GoogleAI", "GoogleAI.dtos", "baggage", "baggage.dtos", "destination", "destination.dtos",
    "trips", "trips.dtos", "common", "repositories",
]
IMPORT = re.compile(r"^import\s+(?:static\s+)?(com\.planit\.api\.[\w.]+?)(?:\.\*)?;", re.M)


def relative_package(path):
    full = path.parent.relative_to(BASE).as_posix().replace("/", ".")
    return full[len(PREFIX):] if full.startswith(PREFIX) else full


KNOWN = {relative_package(p) for p in BASE.rglob("*.java")}


def package_of(import_name):
    """Devolve o pacote do projeto a que um import pertence (o maior prefixo conhecido)."""
    parts = import_name[len(PREFIX):].split(".")
    for end in range(len(parts), 0, -1):
        candidate = ".".join(parts[:end])
        if candidate in KNOWN:
            return candidate
    return None


deps = collections.defaultdict(set)
for path in BASE.rglob("*.java"):
    pkg = relative_package(path)
    for match in IMPORT.finditer(path.read_text(encoding="utf-8")):
        target = package_of(match.group(1))
        if target and target != pkg:
            deps[pkg].add(target)

print("| Pacote | Fan-in (Ca) | Fan-out (Ce) | Instabilidade (I) |")
print("|---|---|---|---|")
for pkg in SCOPE:
    ce = len(deps.get(pkg, ()))
    ca = sum(1 for src, targets in deps.items() if pkg in targets)
    instability = ce / (ca + ce) if ca + ce else 0.0
    print(f"| `{pkg}` | {ca} | {ce} | {instability:.2f} |")
