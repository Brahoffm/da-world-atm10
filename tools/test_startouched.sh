#!/usr/bin/env bash
# Builds Star Touched and the three mods it links to, then runs its automatic checks, alone and with the others.
# In Git Bash, from the repo folder. Needs a Java 21 JDK; the first run downloads the game files.
#   bash tools/test_startouched.sh build     only builds the jars
#   bash tools/test_startouched.sh           builds, then runs the checks
#   bash tools/test_startouched.sh tour      builds, then opens a small test game that takes pictures and quits
set -u; cd "$(dirname "$0")/.."; ROOT=$PWD; OUT="${DW_BUILD:-$HOME/.dw-build}"; command -v cygpath > /dev/null && OUT=$(cygpath -m "$OUT"); LOG="$OUT/logs"; mkdir -p "$LOG"
if [ -z "${JAVA_HOME:-}" ]; then for j in "$HOME"/.jdks/*21* "/c/Program Files/Eclipse Adoptium"/jdk-21* "/c/Program Files/Java"/jdk-21*; do [ -d "$j" ] && export JAVA_HOME="$j"; done; fi
g() { d=$1; shift; (cd "$ROOT/$d" && bash ./gradlew "-PdwBuildDir=$OUT/$d" "$@"); }
make() { g $1 jar -q > "$LOG/$1.log" 2>&1 && echo "built $1" || { echo "FAILED to build $1, see $LOG/$1.log"; return 1; }; }
jobs=(); for d in machines-mod ironstar-mod mod startouched-mod; do make $d & jobs+=($!); done; for j in "${jobs[@]}"; do wait $j || bad=1; done; [ -z "${bad:-}" ] || exit 1
new() { ls -t "$OUT/$1/libs/"*.jar | head -1; }
S=$(new machines-mod); I=$(new ironstar-mod); H=$(new mod)
case "${1:-test}" in
  build) ;;
  tour) g startouched-mod runClient -PdwShowcase=tour "-PdwWith=$S;$I;$H" > "$LOG/tour.log" 2>&1; echo "exit $?"; grep -E "TOUR" "$LOG/tour.log" | grep -iE "failed|no window|none|done";;
  *) for r in alone all; do rm -rf startouched-mod/run/world; W=$S; [ $r = all ] && W="$S;$I;$H"; g startouched-mod runGameTestServer "-PdwWith=$W" > "$LOG/test_$r.log" 2>&1; echo "== $r: exit $?"; grep -aE "failed|All .* passed|required tests|Parsing error" "$LOG/test_$r.log" | cut -c1-300 | sort -u | head -30; done;;
esac
