#!/usr/bin/env bash

set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR="$PROJECT_DIR/target/HotelNova-1.0-SNAPSHOT.jar"

cd "$PROJECT_DIR"
mvn -q clean package

if [[ ! -f "$JAR" ]]; then
  echo "Error: No se genero el JAR en $JAR" >&2
  exit 1
fi

JAVA_BIN="${JAVA_HOME:-}/bin/java"
if [[ ! -x "$JAVA_BIN" ]]; then
  JAVA_BIN="java"
fi

"$JAVA_BIN" -jar "$JAR"
