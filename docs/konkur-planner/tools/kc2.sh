#!/bin/bash
# staged: kc2.sh main | test | run [Tests...] | all-run
set -o pipefail
C=/workspace/konkur/toolchain/gradle-home/caches/modules-2/files-2.1
J=/workspace/konkur/toolchain/jdk-17.0.21.1+2/bin/java
CACHE=/workspace/work/kc_cp.sh
if [ ! -f $CACHE ]; then
f() { find $C -name "$1" | head -1; }
STD=$(f kotlin-stdlib-1.9.24.jar)
echo "CP_COMP=\"$(f kotlin-compiler-embeddable-1.9.24.jar):$STD:$(f kotlin-script-runtime-1.9.24.jar):$(f kotlin-reflect-1.9.22.jar):$(f trove4j-1.0.20200330.jar):$(f kotlinx-coroutines-core-jvm-1.8.1.jar):$(f annotations-13.0.jar):$(f kotlin-daemon-embeddable-1.9.24.jar)\"" > $CACHE
echo "PLUG=\"$(f kotlin-serialization-compiler-plugin-embeddable-1.9.24.jar)\"" >> $CACHE
echo "LIBS=\"$STD:$(f kotlinx-serialization-core-jvm-1.6.3.jar):$(f kotlinx-serialization-json-jvm-1.6.3.jar)\"" >> $CACHE
echo "JU=\"$(f junit-4.13.2.jar):$(f hamcrest-core-1.3.jar)\"" >> $CACHE
fi
. $CACHE
TLIBS="$LIBS:$JU"
E=/workspace/konkur/app/engine
O=/workspace/work/kco; mkdir -p $O
case "$1" in
main) rm -rf $O/main; mkdir -p $O/main
 $J -Xmx2g -XX:TieredStopAtLevel=1 -cp "$CP_COMP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 17 -Xplugin=$PLUG -cp "$LIBS" -d $O/main $(find $E/src/main -name "*.kt") > $O/cm.log 2>&1; grep -A3 "error:" $O/cm.log && exit 1; echo MAIN_OK;;
test) rm -rf $O/test; mkdir -p $O/test
 $J -Xmx2g -cp "$CP_COMP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 17 -Xplugin=$PLUG -Xfriend-paths=$O/main -cp "$TLIBS:$O/main" -d $O/test $(find $E/src/test -name "*.kt") > $O/ct.log 2>&1; grep -A3 "error:" $O/ct.log && exit 1; echo TEST_OK;;
run) shift; T=""; for t in "$@"; do T="$T ir.konkur.engine.$t"; done
 cd $E && $J -Xmx2g -cp "$TLIBS:$O/main:$O/test" org.junit.runner.JUnitCore $T;;
esac
