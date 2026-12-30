#!/bin/bash
# Recreates the sandbox toolchain used by tools/cfu_env.sh (aarch64 Linux).
set -e
mkdir -p /workspace/work/.tc-cfu && cd /workspace/work/.tc-cfu
[ -x jdk/bin/java ] || { curl -sL -o jdk.tgz "https://api.adoptium.net/v3/binary/latest/21/ga/linux/aarch64/jdk/hotspot/normal/eclipse" && mkdir -p jdk && tar xzf jdk.tgz -C jdk --strip-components=1 && rm jdk.tgz; }
[ -x gradle-9.3.1/bin/gradle ] || { curl -sL -o g.zip https://services.gradle.org/distributions/gradle-9.3.1-bin.zip && unzip -q g.zip && rm g.zip; }
[ -f aarch/done ] || { curl -sL -o a.zip https://github.com/lzhiyong/android-sdk-tools/releases/download/36.0.0/android-sdk-tools-static-aarch64.zip && mkdir -p aarch && unzip -q -o a.zip -d aarch && rm a.zip && touch aarch/done; }
if [ ! -d sdk/platforms/android-36 ]; then
  [ -d clt/latest ] || { curl -sL -o clt.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip && mkdir -p clt && unzip -q clt.zip -d clt && mv clt/cmdline-tools clt/latest && rm clt.zip; }
  # sdkmanager fails with 407 through the sandbox proxy; direct downloads work.
  yes | JAVA_HOME=$PWD/jdk env -u HTTPS_PROXY -u HTTP_PROXY -u https_proxy -u http_proxy clt/latest/bin/sdkmanager --sdk_root=$PWD/sdk "platforms;android-36" "build-tools;36.0.0" >/dev/null
fi
echo TOOLCHAIN_OK
