#!/bin/bash
set -e

DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
cd "$DIR"

echo "=== Augustus X Client Builder (Linux) ==="

# 1. Detect Java 8
JAVAC_CMD=""
JAVA_CMD=""

if [ -x "/usr/lib/jvm/java-8-openjdk-amd64/bin/javac" ]; then
    JAVAC_CMD="/usr/lib/jvm/java-8-openjdk-amd64/bin/javac"
    JAVA_CMD="/usr/lib/jvm/java-8-openjdk-amd64/bin/java"
elif [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    JAVAC_CMD="$JAVA_HOME/bin/javac"
    JAVA_CMD="$JAVA_HOME/bin/java"
else
    JAVAC_CMD="$(command -v javac || true)"
    JAVA_CMD="$(command -v java || true)"
fi

if [ -z "$JAVAC_CMD" ]; then
    echo "[-] Error: javac not found! Please install Java 8 JDK (e.g. sudo apt install openjdk-8-jdk)."
    exit 1
fi

JAVA_VER="$("$JAVAC_CMD" -version 2>&1 | awk '{print $2}')"
echo "[+] Using javac: $JAVAC_CMD (Version: $JAVA_VER)"

# 2. Prepare directories
BUILD_DIR="$DIR/build"
CLASSES_DIR="$BUILD_DIR/classes"
OUTPUT_DIR="$DIR/out/artifacts/AugustusX_jar"
TARGET_JAR="$OUTPUT_DIR/Client.jar"

rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"
mkdir -p "$OUTPUT_DIR"

# 3. Find sources
echo "[+] Scanning Java sources..."
find src -name "*.java" > "$BUILD_DIR/sources.txt"
SRC_COUNT=$(wc -l < "$BUILD_DIR/sources.txt")
echo "[+] Found $SRC_COUNT Java source files."

# 4. Build classpath
CP="lib/*:src"

# 5. Compile
echo "[+] Compiling sources with javac..."
"$JAVAC_CMD" -encoding UTF-8 -cp "$CP" -d "$CLASSES_DIR" @"$BUILD_DIR/sources.txt"

# 6. Copy resources
echo "[+] Copying assets and resources..."
rsync -a --exclude="*.java" src/ "$CLASSES_DIR/"

# 7. Package JAR
echo "[+] Packaging $TARGET_JAR..."
JAR_CMD="${JAVAC_CMD%javac}jar"
if [ ! -x "$JAR_CMD" ]; then
    JAR_CMD="jar"
fi

# Extract library jars into classes temp dir
echo "[+] Extracting dependencies..."
EXTRACT_DIR="$BUILD_DIR/extracted_libs"
rm -rf "$EXTRACT_DIR"
mkdir -p "$EXTRACT_DIR"

cd "$EXTRACT_DIR"
for lib in "$DIR"/lib/*.jar "$DIR"/lib/*.zip; do
    [ -f "$lib" ] || continue
    unzip -q -o "$lib" -x "META-INF/*.SF" "META-INF/*.DSA" "META-INF/*.RSA" 2>/dev/null || true
done
cd "$DIR"

# Merge classes and extracted libs
cp -rf "$CLASSES_DIR"/* "$EXTRACT_DIR/"

# Create final JAR
cd "$EXTRACT_DIR"
"$JAR_CMD" cfm "$TARGET_JAR" "$DIR/src/META-INF/MANIFEST.MF" .
cd "$DIR"

# Cleanup temp extracted libs
rm -rf "$EXTRACT_DIR"

# Ensure natives directory is present
mkdir -p "$OUTPUT_DIR/natives-linux"
cp -f src/*.so "$OUTPUT_DIR/natives-linux/" 2>/dev/null || true
cp -f run.sh "$OUTPUT_DIR/run.sh" 2>/dev/null || true
chmod +x "$OUTPUT_DIR/run.sh"

echo "[✓] Build completed successfully!"
echo "[✓] Artifact: $TARGET_JAR"
echo "[✓] Run with: ./run.sh (or cd $OUTPUT_DIR && ./run.sh)"
