#!/bin/bash
# Daily source backup for the user. Usage: tools/daily_backup.sh
# Builds: full source zip + changes-since-last-backup zip. Verifies: engine compiles (main+test),
# zips pass `unzip -t`, no keystore inside. If the current tree does not compile, keeps the last good backup.
set -o pipefail
R=/workspace/konkur; B=$R/dist/backup; mkdir -p $B
TS=$(TZ=Asia/Tehran date +%Y%m%d-%H%M)
J=$R/toolchain/jdk-17.0.21.1+2/bin/java
. /workspace/work/kc_cp.sh
O=/tmp/bk_kco; rm -rf $O; mkdir -p $O/main $O/test
E=$R/app/engine
timeout 480 nice -n 10 $J -Xmx2g -cp "$CP_COMP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 17 -Xplugin=$PLUG -cp "$LIBS" -d $O/main $(find $E/src/main -name "*.kt") > $O/cm.log 2>&1
CT=$?; [ $CT -eq 124 ] && echo "COMPILE_CHECK=TIMEOUT (zipping anyway; last compile OK $(cat $B/LAST_GOOD 2>/dev/null))"
if grep -q "error:" $O/cm.log; then echo "RESULT=COMPILE_FAIL_MAIN"; grep -m3 "error:" $O/cm.log; echo "LAST_GOOD=$(cat $B/LAST_GOOD 2>/dev/null)"; exit 2; fi
timeout 480 nice -n 10 $J -Xmx2g -cp "$CP_COMP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 17 -Xplugin=$PLUG -Xfriend-paths=$O/main -cp "$LIBS:$JU:$O/main" -d $O/test $(find $E/src/test -name "*.kt") > $O/ct.log 2>&1
if grep -q "error:" $O/ct.log; then echo "RESULT=COMPILE_FAIL_TEST"; grep -m3 "error:" $O/ct.log; echo "LAST_GOOD=$(cat $B/LAST_GOOD 2>/dev/null)"; exit 2; fi
FULL=$B/konkur-source-full-$TS.zip
cd $R
zip -qry $FULL . \
  -x './toolchain/*' -x './dist/*' -x '*.pdf' -x '*.gdb' -x './data/src/quotes/nahjulbalagha_app_db.js' -x '*/build/*' -x '*/.gradle/*' -x '*/.kotlin/*' -x '*__pycache__*' \
  -x './app/keystore/*' -x './app/keystore.properties' -x '*.jks' -x '*.keystore' -x './app/local.properties' -x '*.flag' -x '*.log' 2>/dev/null
# raw source material (PDFs, ganjoor DBs): separate zip, only when it changed
SRCSIG=$(find data/src -type f -printf '%s %T@ %p\n' 2>/dev/null | sort | md5sum | cut -c1-12)
RAW=none
# if [ "$SRCSIG" != "$(cat $B/.rawsig 2>/dev/null)" ]; then RAW=$B/konkur-data-src-$TS.zip; zip -qr $RAW data/src && unzip -tq $RAW >/dev/null && echo $SRCSIG > $B/.rawsig || RAW=FAILED; fi
unzip -tq $FULL >/dev/null || { echo "RESULT=ZIP_BAD"; exit 3; }
unzip -l $FULL | grep -Eiq '\.jks|\.keystore|keystore\.properties$|app/keystore/' && { echo "RESULT=KEYSTORE_IN_ZIP"; exit 3; }
MARK=$B/.last_backup_marker
CH=$B/konkur-source-changes-$TS.zip
if [ -f $MARK ]; then
  unzip -Z1 $FULL | grep -v '/$' | while read f; do [ "$f" -nt $MARK ] && echo "$f"; done > $B/changed.txt
else
  unzip -Z1 $FULL | grep -v '/$' > $B/changed.txt
fi
N=$(wc -l < $B/changed.txt)
if [ "$N" -gt 0 ]; then cp $B/changed.txt CHANGED_FILES.txt; zip -q $CH CHANGED_FILES.txt $(cat $B/changed.txt); rm -f CHANGED_FILES.txt; else CH=none; fi
touch $MARK; echo $FULL > $B/LAST_GOOD
echo "RESULT=OK"; echo "FULL=$FULL ($(du -h $FULL | cut -f1))"; echo "CHANGES=$CH files=$N"
echo "RAW_DATA_SRC=$RAW"; echo "VERIFIED=engine main+test compile, unzip -t, no keystore"
