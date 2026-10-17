#!/bin/bash
DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"

# Detect Java 8
if [ -x "/usr/lib/jvm/java-8-openjdk-amd64/bin/java" ]; then
    JAVA_CMD="/usr/lib/jvm/java-8-openjdk-amd64/bin/java"
elif [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
else
    JAVA_CMD="java"
fi

JAR_PATH="$DIR/Client.jar"
if [ ! -f "$JAR_PATH" ]; then
    if [ -f "$DIR/out/artifacts/AugustusX_jar/Client.jar" ]; then
        JAR_PATH="$DIR/out/artifacts/AugustusX_jar/Client.jar"
    elif [ -f "$DIR/AugustusX-Linux.jar" ]; then
        JAR_PATH="$DIR/AugustusX-Linux.jar"
    fi
fi

if [ ! -f "$JAR_PATH" ]; then
    echo "[-] Error: Client jar not found! Please build it first with ./build.sh or in IntelliJ IDEA."
    exit 1
fi

"$JAVA_CMD" \
    -Xmx4g \
    -Djava.library.path="$DIR/natives-linux:$DIR/out/artifacts/AugustusX_jar/natives-linux:$DIR/src" \
    -noverify \
    -XX:+UnlockExperimentalVMOptions \
    -XX:+UseG1GC \
    -XX:G1NewSizePercent=20 \
    -XX:G1ReservePercent=20 \
    -XX:MaxGCPauseMillis=50 \
    -XX:G1HeapRegionSize=32m \
    -XX:-UseAdaptiveSizePolicy \
    -XX:-OmitStackTraceInFastThrow \
    -XX:-DontCompileHugeMethods \
    -Dfml.ignoreInvalidMinecraftCertificates=true \
    -Dfml.ignorePatchDiscrepancies=true \
    -jar "$JAR_PATH" "$@"
