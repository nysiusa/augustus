# ⚡ Augustus X Client

<p align="center">
  <img src="assets/minecraft/textures/gui/title/mojang.png" alt="Augustus Logo" width="128" onerror="this.style.display='none'"/>
</p>

<p align="center">
  <b>Modern Minecraft 1.8.8 client based on MCP with OptiFine, ViaMCP, custom shaders, and rich customization.</b>
</p>

<p align="center">
  <a href="https://github.com/nysiusa/augustus/releases"><img src="https://img.shields.io/github/v/release/nysiusa/augustus?color=blue&label=Release" alt="Latest Release"/></a>
  <img src="https://img.shields.io/badge/Minecraft-1.8.8-brightgreen.svg" alt="Minecraft 1.8.8"/>
  <img src="https://img.shields.io/badge/Java-8%20(JDK%201.8)-orange.svg" alt="Java 8"/>
  <img src="https://img.shields.io/badge/Platform-Linux%20%7C%20Windows-blue.svg" alt="Platform"/>
  <img src="https://img.shields.io/badge/ViaMCP-1.7.x--1.20.x-purple.svg" alt="ViaMCP"/>
  <img src="https://img.shields.io/badge/License-GPL--3.0-green.svg" alt="License"/>
</p>

---

## 📖 Overview

**Augustus X** is an advanced custom Minecraft 1.8.8 client built on top of MCP (Mod Coder Pack). It is designed for maximum performance, extensive visual customizability, and multi-version multiplayer support.

### ✨ Key Features
* 🌐 **ViaMCP (Multi-Version Protocol)**: Seamlessly connect to Minecraft servers running versions from **1.7.x all the way up to 1.20.x+** with built-in ViaVersion, ViaBackwards, and ViaRewind.
* ⚡ **OptiFine HD & Shaders**: Integrated OptiFine support with custom shaders, dynamic lighting, connected textures, and fast rendering.
* 🎮 **Discord Rich Presence**: Real-time rich presence showing server IP, in-game activity, and elapsed time.
* 🎨 **Modern Interface**: Custom ClickGUI, customizable HUD, Alt Manager, and configuration profile management.
* 🐧🪟 **Cross-Platform**: Complete native libraries (LWJGL, OpenAL, JInput) for both **Linux** and **Windows** are included directly in the repository.

---

## 📦 Download Pre-built Releases

Pre-compiled ready-to-run releases are published under the [**Releases**](https://github.com/nysiusa/augustus/releases) page.

### 🐧 Running Pre-compiled Version on Linux

1. Download `AugustusX-Linux.tar.gz` (or `AugustusX-Linux.jar` + `natives-linux/`).
2. Make sure you have **Java 8 (OpenJDK 1.8)** installed:
   ```bash
   sudo apt install openjdk-8-jdk -y
   ```
3. Run with the launcher script:
   ```bash
   chmod +x run.sh
   ./run.sh
   ```
   Or launch directly via terminal:
   ```bash
   /usr/lib/jvm/java-1.8.0-openjdk-amd64/bin/java -Xmx4g -Djava.library.path=./natives-linux -noverify -jar AugustusX-Linux.jar
   ```

### 🪟 Running Pre-compiled Version on Windows

1. Download `AugustusX-Windows.zip`.
2. Extract the archive and ensure **Java 8** is installed on your system.
3. Double-click `run.bat` or run:
   ```cmd
   run.bat
   ```

---

## 🛠 System Requirements

> [!IMPORTANT]
> **Java 8 (JDK 1.8) is strictly required** for compiling and running this client.  
> Minecraft 1.8.8 MCP is incompatible with Java 9+ runtimes without bytecode manipulation.

* **Java Development Kit**: Java 8 (OpenJDK 8, Azul Zulu 8, or Eclipse Temurin 8).
* **Operating System**: Linux (Ubuntu, Debian, Arch, Fedora, etc.) or Windows 10/11 (64-bit).
* **RAM**: 4 GB minimum (2–4 GB allocated for the JVM).

---

## 🔨 Building from Source

You can build the client either via the automated CLI scripts or using **IntelliJ IDEA**.

### 🐧 Building on Linux

#### 1. Install prerequisites
```bash
# Ubuntu / Debian
sudo apt update && sudo apt install openjdk-8-jdk rsync unzip git -y

# Arch Linux
sudo pacman -S jdk8-openjdk rsync unzip git
```

#### 2. Clone the repository
```bash
git clone https://github.com/nysiusa/augustus.git
cd augustus
```

#### 3. Build the client
Run the automated build script:
```bash
chmod +x build.sh run.sh
./build.sh
```
The script will compile all 2,200+ Java sources, shade dependencies, and produce `out/artifacts/AugustusX_jar/Client.jar`.

#### 4. Run the client
```bash
./run.sh
```

---

### 🪟 Building on Windows

#### 1. Prerequisites
1. Install **Java 8 JDK**:
   - [Adoptium Eclipse Temurin 8 (LTS)](https://adoptium.net/temurin/releases/?version=8) or [Azul Zulu 8 (LTS)](https://www.azul.com/downloads/?version=java-8-lts&os=windows&architecture=x86-64-bit&package=jdk).
2. Ensure `JAVA_HOME` points to your JDK 8 installation directory and `%JAVA_HOME%\bin` is in your system `PATH`.

#### 2. Clone and build
```cmd
git clone https://github.com/nysiusa/augustus.git
cd augustus
build.bat
```

#### 3. Launch the client
```cmd
run.bat
```

---

### 💡 Developing with IntelliJ IDEA

The repository includes pre-configured project and run configurations for **IntelliJ IDEA**:

1. Open **IntelliJ IDEA**.
2. Select **File ➔ Open** and choose the `augustus` project root directory.
3. Go to **File ➔ Project Structure** (`Ctrl + Alt + Shift + S`):
   - **Project SDK**: Select **1.8 (Java 8)**.
   - **Project language level**: Select **8 - Lambdas, type annotations etc.**
   - Verify that module `Client` has `src` marked as **Sources** and `lib` attached as a dependency.
4. **Running**:
   - Select either **`AugustusX NoVer`** or **`AugustusX Verified`** from the run configurations dropdown.
   - Click the green **Run** button (`Shift + F10`).
5. **Building the JAR artifact**:
   - Navigate to **Build ➔ Build Artifacts... ➔ AugustusX:jar ➔ Build**.
   - Output JAR will be generated at `out/artifacts/AugustusX_jar/Client.jar`.

---

## ⚙️ Recommended JVM Arguments

If launching through a custom launcher or script, use the following VM arguments:

```bash
java -Xmx4g \
     -Djava.library.path="./natives-linux:src" \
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
     -jar Client.jar
```

*(For Windows, replace `-Djava.library.path` with `-Djava.library.path="natives-windows;src"`)*

---

## 📁 Repository Structure

```text
├── src/                  # Client source code (MCP, OptiFine, ViaMCP, shaders, UI)
│   ├── Start.java        # Standard entrypoint
│   ├── StartWithNoVerify.java # Entrypoint bypassing bytecode verification
│   └── ...               # Assets, fonts, native binaries, and shaders
├── lib/                  # Dependency libraries (LWJGL 2.9, Netty, Slick2D, DiscordRPC)
├── natives-linux/        # Extracted 64-bit & 32-bit Linux shared libraries (.so)
├── natives-windows/      # Extracted 64-bit & 32-bit Windows DLL libraries (.dll)
├── ViaMCP/               # Configuration files for ViaMCP protocols
├── gugustus/             # Client presets, configs, alt storage, and shader settings
├── .idea/                # Pre-configured IntelliJ IDEA project structure and artifacts
├── .github/workflows/    # CI/CD workflows for automated build and releases
├── build.sh              # Linux automated compilation and packaging script
├── run.sh                # Linux launch script
├── build.bat             # Windows automated compilation and packaging script
├── run.bat               # Windows launch script
└── RandomID.py           # Utility for randomizing module settings IDs
```

---

## ❓ Troubleshooting & FAQ

<details>
<summary><b>1. <code>java.lang.UnsupportedClassVersionError: ... (class file version 61.0)</code></b></summary>
You are running Java 17 or higher. Minecraft 1.8.8 MCP requires <b>Java 8 (JDK 1.8)</b>. Install Java 8 and point <code>JAVA_HOME</code> or your launcher to it.
</details>

<details>
<summary><b>2. <code>java.lang.UnsatisfiedLinkError: no lwjgl in java.library.path</code></b></summary>
The JVM cannot locate the native LWJGL libraries. Make sure <code>-Djava.library.path</code> is set to <code>natives-linux</code> (Linux) or <code>natives-windows</code> (Windows).
</details>

<details>
<summary><b>3. <code>java.lang.VerifyError</code> during startup</b></summary>
Add the <b><code>-noverify</code></b> flag to your JVM arguments, or launch via the <code>StartWithNoVerify</code> main class.
</details>

---

## 📜 License

This project is licensed under the [GNU General Public License v3.0](LICENSE).
