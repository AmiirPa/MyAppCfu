#!/bin/bash
# Runs a Gradle invocation in the background (sandbox commands time out after 2 min): tools/bg.sh <log> <gradle args...>
# Poll with: tail <log>; the last line is "EXIT=<rc>" when done.
log=$1; shift
cd "$(dirname "$(readlink -f "$0")")/.."
source tools/cfu_env.sh
echo "sdk.dir=$ANDROID_HOME" > local.properties
nohup setsid bash -c "source tools/cfu_env.sh; wait_other_gradle; \$GRADLE \"\${GRADLE_ARGS[@]}\" $* ; echo EXIT=\$?" > "$log" 2>&1 < /dev/null &
echo started
