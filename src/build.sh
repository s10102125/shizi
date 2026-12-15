#!/bin/bash
set -eu
cd "$(dirname "$0")"
mkdir -p out/classes
"$BT/aapt" package -f -M AndroidManifest.xml -S res -A assets -I "$ANDROID_JAR" -F out/base.apk
if [ -n "${ECJ:-}" ];then
 java -jar "$ECJ" -8 -proc:none -bootclasspath "$ANDROID_JAR:$BT/core-lambda-stubs.jar" -d out/classes tw/keys/*.java
else
 javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR:$BT/core-lambda-stubs.jar" -d out/classes tw/keys/*.java
fi
"$BT/d8" --min-api 28 --lib "$ANDROID_JAR" --output out out/classes/tw/keys/*.class
(cd out && "$BT/aapt" add base.apk classes.dex)
"$BT/zipalign" -f 4 out/base.apk out/aligned.apk
"$BT/apksigner" sign --ks "$KS" --ks-pass env:KSPASS --out Shizi-1.0.0-rc.3.apk out/aligned.apk
"$BT/apksigner" verify --verbose Shizi-1.0.0-rc.3.apk
