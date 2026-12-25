#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
cd "${PROJECT_ROOT}"

echo "============================================================"
echo " SwingX Modern — Complete Build & Local Maven Install"
echo "============================================================"

# Build, test, package, and install all modules into local ~/.m2 repository
"${SCRIPT_DIR}/build-linux.sh" install "$@"

echo "[INFO] All SwingX Modern modules installed into local Maven repository (~/.m2/repository)."
