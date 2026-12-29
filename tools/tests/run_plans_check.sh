#!/usr/bin/env bash
# PLAIN-ENGLISH GUIDE — compiles core/ with the real Kotlin compiler and tests the 12-week plans.
# Needs "kotlinc" (https://github.com/JetBrains/kotlin/releases) and "java" in your PATH.
# Run: tools/tests/run_plans_check.sh            (add plan ids to print them)
set -e
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"; T="$(mktemp -d)"
python3 - "$ROOT" "$T/lib.txt" <<'PY'
import json, sys
ex = json.load(open(sys.argv[1] + "/app/src/main/assets/exercises.json", encoding="utf-8"))
open(sys.argv[2], "w").write("\n".join("|".join([e["id"], e["mode"], e["equipment"], ",".join(e["primary"]), ",".join(e["secondary"])]) for e in ex))
PY
kotlinc "$ROOT/app/src/main/java/com/gymcat/app/core" "$ROOT/tools/tests/PlansCheck.kt" -include-runtime -d "$T/check.jar" 2>&1 | grep -v '^warning\|Picked up' || true
java -jar "$T/check.jar" "$T/lib.txt" "$@"
