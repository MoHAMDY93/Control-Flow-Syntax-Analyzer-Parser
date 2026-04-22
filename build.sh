#!/usr/bin/env bash
# =============================================================================
#  build.sh — Build and optionally run the Control Flow Syntax Analyzer
# =============================================================================
#
#  Usage:
#    ./build.sh                         — build only (fat JAR)
#    ./build.sh run <test-file>         — build + run on a specific file
#    ./build.sh run                     — build + run on ALL test files
#    ./build.sh clean                   — clean Maven output
#
# =============================================================================

set -e

JAR="target/ControlFlowParser-1.0.0.jar"
TEST_DIR="src/test"

# ── Build ─────────────────────────────────────────────────────────────────────
echo ""
echo "══════════════════════════════════════════"
echo "  Building with Maven (ANTLR + compile)..."
echo "══════════════════════════════════════════"
mvn -q package -DskipTests
echo "  ✓  Build successful → $JAR"
echo ""

# ── Run ───────────────────────────────────────────────────────────────────────
if [[ "$1" == "run" ]]; then

    if [[ -n "$2" ]]; then
        # Run on a specific file
        echo "══════════════════════════════════════════"
        echo "  Running on: $2"
        echo "══════════════════════════════════════════"
        java -jar "$JAR" "$2"
    else
        # Run on all test files in order
        for f in "$TEST_DIR"/test*.cf; do
            echo ""
            echo "████████████████████████████████████████"
            echo "  FILE: $f"
            echo "████████████████████████████████████████"
            java -jar "$JAR" "$f" || true   # 'true' lets errors continue to next test
            echo ""
        done
    fi

elif [[ "$1" == "clean" ]]; then
    mvn -q clean
    echo "  ✓  Clean done."

fi
