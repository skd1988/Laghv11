#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
kotlinc app/src/main/java/ir/laghv11/poc/DetectionCore.kt tests/CoreTest.kt -include-runtime -d "$work/core-tests.jar"
java -jar "$work/core-tests.jar"
