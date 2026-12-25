#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
cd "${PROJECT_ROOT}"

echo "============================================================"
echo " SwingX Modern — Linux Build"
echo " Project root: ${PROJECT_ROOT}"
echo "============================================================"

# 1. Verify Java availability
if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
    JAVA_CMD="${JAVA_HOME}/bin/java"
elif command -v java >/dev/null 2>&1; then
    JAVA_CMD="$(command -v java)"
else
    echo "[ERROR] Java was not found. Install JDK 17, 21, or 26 and set JAVA_HOME or PATH." >&2
    exit 1
fi

JAVA_VER_OUT="$("${JAVA_CMD}" -version 2>&1)"
echo "[INFO] Using Java: ${JAVA_CMD}"
echo "${JAVA_VER_OUT}"

# Extract major version (supports 17, 21, 26, etc.)
JAVA_MAJOR="$("${JAVA_CMD}" -version 2>&1 | awk -F'[".]' '/version/ { if ($2 == "1") print $3; else print $2; exit }')"
if [[ -z "${JAVA_MAJOR}" || "${JAVA_MAJOR}" -lt 17 ]]; then
    echo "[ERROR] JDK 17 or higher is required (detected: ${JAVA_MAJOR:-unknown})." >&2
    exit 1
fi
echo "[INFO] Verified JDK major version: ${JAVA_MAJOR} (target bytecode release: 17)"

# 2. Verify Maven Wrapper
if [[ ! -f "${PROJECT_ROOT}/mvnw" ]]; then
    echo "[ERROR] Maven Wrapper (mvnw) not found in ${PROJECT_ROOT}." >&2
    exit 1
fi
chmod +x "${PROJECT_ROOT}/mvnw"

# 3. Determine headless profile automatically if no DISPLAY is available
MVN_PROFILES=()
if [[ -z "${DISPLAY:-}" ]]; then
    echo "[INFO] No X11 DISPLAY detected — activating 'headless' test profile (-Pheadless)."
    MVN_PROFILES+=("-Pheadless")
fi

# 4. Run clean, compile, test, package (JARs, sources, javadoc)
echo "[INFO] Running: ./mvnw clean package ${MVN_PROFILES[*]:-} $*"
"${PROJECT_ROOT}/mvnw" clean package "${MVN_PROFILES[@]}" "$@"

# 5. Assemble dist/ directory using relative paths
DIST_DIR="${PROJECT_ROOT}/dist"
rm -rf "${DIST_DIR}/jars" "${DIST_DIR}/sources" "${DIST_DIR}/javadoc" "${DIST_DIR}/examples" "${DIST_DIR}/documentation"
mkdir -p "${DIST_DIR}/jars" "${DIST_DIR}/sources" "${DIST_DIR}/javadoc" "${DIST_DIR}/examples" "${DIST_DIR}/documentation"

copy_module_artifacts() {
    local mod_dir="$1"
    local dest_jar="$2"
    if [[ -d "${PROJECT_ROOT}/${mod_dir}/target" ]]; then
        for f in "${PROJECT_ROOT}/${mod_dir}/target"/*.jar; do
            [[ -e "$f" ]] || continue
            local base="$(basename "$f")"
            case "${base}" in
                original-*) ;;
                *-sources.jar) cp -f "$f" "${DIST_DIR}/sources/" ;;
                *-javadoc.jar) cp -f "$f" "${DIST_DIR}/javadoc/" ;;
                *-tests.jar) ;;
                *.jar) cp -f "$f" "${dest_jar}/" ;;
            esac
        done
    fi
}

LIBRARY_MODULES=(
    "swingx-common"
    "swingx-autocomplete"
    "swingx-action"
    "swingx-painters"
    "swingx-graphics"
    "swingx-plaf"
    "swingx-core"
    "swingx-traversal"
    "swingx-beaninfo"
    "swingx-flatlaf"
    "swingx-all"
    "swingx-mavensupport"
    "swingx-testsupport"
)

for mod in "${LIBRARY_MODULES[@]}"; do
    copy_module_artifacts "${mod}" "${DIST_DIR}/jars"
done

EXAMPLE_MODULES=(
    "swingx-demos/swingx-demos-swingxset"
    "swingx-demos/swingx-demos-content"
    "swingx-demos/swingx-demos-run"
)

for mod in "${EXAMPLE_MODULES[@]}"; do
    copy_module_artifacts "${mod}" "${DIST_DIR}/examples"
done

for doc in README.md README-PT-BR.md BUILD.md BUILD-WINDOWS.md BUILD-LINUX.md NETBEANS.md ECLIPSE.md FLATLAF.md PALETTE-NETBEANS.md MIGRATION.md CHANGELOG.md COPYING; do
    if [[ -f "${PROJECT_ROOT}/${doc}" ]]; then
        cp -f "${PROJECT_ROOT}/${doc}" "${DIST_DIR}/documentation/"
    fi
done

echo ""
echo "============================================================"
echo " BUILD SUCCESSFUL!"
echo " Artifacts organized in: ${DIST_DIR}"
echo "   - Library JARs : $(find "${DIST_DIR}/jars" -name '*.jar' | wc -l) files"
echo "   - Sources JARs : $(find "${DIST_DIR}/sources" -name '*.jar' | wc -l) files"
echo "   - Javadoc JARs : $(find "${DIST_DIR}/javadoc" -name '*.jar' | wc -l) files"
echo "   - Example JARs : $(find "${DIST_DIR}/examples" -name '*.jar' | wc -l) files"
echo "   - Documentation: $(find "${DIST_DIR}/documentation" -type f | wc -l) files"
echo "============================================================"
