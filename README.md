# ⚡ Augustus X Client

<p align="center">
  <img src="assets/minecraft/textures/gui/title/mojang.png" alt="Augustus Logo" width="128" onerror="this.style.display='none'"/>
</p>

<p align="center">
  <b>Современный Minecraft 1.8.8 клиент на базе MCP с интеграцией ViaMCP, OptiFine и шейдеров.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.8.8-brightgreen.svg" alt="Minecraft 1.8.8"/>
  <img src="https://img.shields.io/badge/Java-8%20(JDK%201.8)-orange.svg" alt="Java 8"/>
  <img src="https://img.shields.io/badge/Platform-Linux%20%7C%20Windows-blue.svg" alt="Platform"/>
  <img src="https://img.shields.io/badge/ViaMCP-1.7.x--1.20.x-purple.svg" alt="ViaMCP"/>
  <img src="https://img.shields.io/badge/License-GPL--3.0-green.svg" alt="License"/>
</p>

---

## 📖 Описание

**Augustus X** — продвинутый кастомный клиент Minecraft 1.8.8 (MCP), включающий в себя:
* 🌐 **ViaMCP** (ViaVersion, ViaBackwards, ViaRewind) — подключение к серверам версий от 1.7 до новейших 1.20+.
* ⚡ **OptiFine HD** с полной поддержкой динамического освещения, кастомных текстур и шейдеров.
* 🎮 **Discord Rich Presence** — отображение текущего статуса и сервера в Discord.
* 🎨 **GUI & Кастомизация** — ClickGUI, HUD, менеджер альтов, гибкая система конфигов и профилей настроек.
* 🐧🪟 **Кроссплатформенность** — нативные библиотеки (LWJGL, OpenAL, JInput) под Linux и Windows уже включены в репозиторий.

---

## 🛠 Системные требования

> [!IMPORTANT]
> Для сборки и запуска **строго требуется Java 8 (JDK 1.8)**.  
> Клиент Minecraft 1.8.8 MCP не поддерживает компиляцию под Java 9 и новее!

* **JDK**: OpenJDK 8, Azul Zulu 8 или Eclipse Temurin 8
* **ОС**: Linux (Ubuntu, Debian, Arch, Fedora и др.) или Windows 10/11 (x64)
* **Память**: минимум 4 ГБ ОЗУ (рекомендуется выделить от 2 до 4 ГБ под JVM)

---

## 🚀 Инструкция по сборке и запуску

Вы можете собирать и запускать клиент как **через автоматические скрипты в терминале**, так и через **IntelliJ IDEA**.

---

### 🐧 Сборка и запуск под Linux

#### 1. Установка зависимостей (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-8-jdk rsync unzip -y
```

*(Для Arch Linux: `sudo pacman -S jdk8-openjdk`)*

#### 2. Клонирование репозитория
```bash
git clone https://github.com/nysiusa/augustus.git
cd augustus
```

#### 3. Сборка клиента через скрипт
Скрипт автоматически найдет Java 8, скомпилирует исходники, упакует fat JAR и настроит нативные библиотеки:
```bash
chmod +x build.sh run.sh
./build.sh
```

Готовый артефакт будет создан по пути:
`out/artifacts/AugustusX_jar/Client.jar`

#### 4. Запуск клиента
```bash
./run.sh
```

---

### 🪟 Сборка и запуск под Windows

#### 1. Установка Java 8 JDK
1. Скачайте и установите **Java 8 JDK**:
   - [Adoptium Eclipse Temurin 8 (LTS)](https://adoptium.net/temurin/releases/?version=8) или [Azul Zulu 8](https://www.azul.com/downloads/?version=java-8-lts&os=windows&architecture=x86-64-bit&package=jdk).
2. Убедитесь, что переменная среды `JAVA_HOME` указывает на папку с JDK (например, `C:\Program Files\Eclipse Adoptium\jdk-8.x.x`), а `%JAVA_HOME%\bin` добавлен в `PATH`.

#### 2. Клонирование репозитория
```cmd
git clone https://github.com/nysiusa/augustus.git
cd augustus
```

#### 3. Сборка через `build.bat`
* Дважды кликните по `build.bat` или выполните в командной строке:
```cmd
build.bat
```
Скрипт скомпилирует проект, объединит зависимости и создаст готовый `Client.jar`.

#### 4. Запуск через `run.bat`
* Дважды кликните по `run.bat` или выполните:
```cmd
run.bat
```

---

### 💡 Разработка и запуск через IntelliJ IDEA (Linux & Windows)

Проект полностью настроен для работы в среде **IntelliJ IDEA**:

1. Откройте **IntelliJ IDEA**.
2. Нажмите **Open** и выберите корневую папку репозитория `augustus`.
3. Перейдите в **File** ➔ **Project Structure** (`Ctrl + Alt + Shift + S`):
   - **Project SDK**: выберите установленный **Java 1.8**.
   - **Project language level**: выберите **8 - Lambdas, type annotations etc.**
   - Убедитесь, что в разделе **Modules** у модуля `Client` папка `src` помечена как **Sources**, а `lib` подключена в Dependencies.
4. **Запуск из среды разработки**:
   - В верхнем меню выберите готовый профиль запуска: **`AugustusX NoVer`** или **`AugustusX Verified`**.
   - Нажмите зеленую кнопку **Run** (`Shift + F10`).
5. **Сборка артефакта через IDEA**:
   - Меню: **Build** ➔ **Build Artifacts...** ➔ **AugustusX:jar** ➔ **Build**.
   - Скомпилированный файл появится в `out/artifacts/AugustusX_jar/Client.jar`.

---

## ⚙️ Параметры запуска JVM

Если вы запускаете клиент вручную или через кастомный лаунчер, обязательно используйте следующие флаги JVM:

```bash
java -Xmx4g \
     -Djava.library.path="natives-linux:src" \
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

> [!NOTE]
> На Windows замените аргумент путей нативных библиотек на:  
> `-Djava.library.path="natives-windows;src"`

---

## 📁 Структура проекта

```text
├── src/                  # Исходный код клиента (net, me, optifine, shaders, viamcp)
│   ├── Start.java        # Главная точка входа
│   ├── StartWithNoVerify.java # Точка входа с отключенной верификацией байткода
│   └── ...               # Нативные библиотеки (*.so, *.dll, *.dylib), шрифты и шейдеры
├── lib/                  # JAR-библиотеки зависимостей (LWJGL, Netty, Slick, Discord RPC и др.)
├── ViaMCP/               # Конфигурационные файлы ViaVersion, ViaBackwards, ViaRewind
├── gugustus/             # Конфигурации клиента, настройки модулей, альты и шейдеры
├── .idea/                # Настройки проекта IntelliJ IDEA, профили запуска и артефакты
├── build.sh              # Автоматический скрипт сборки для Linux
├── run.sh                # Скрипт запуска для Linux
├── build.bat             # Автоматический скрипт сборки для Windows
├── run.bat               # Скрипт запуска для Windows
└── RandomID.py           # Утилита рандомизации ID модулей
```

---

## ❓ Часто задаваемые вопросы (Troubleshooting)

<details>
<summary><b>1. Ошибка <code>java.lang.UnsupportedClassVersionError: ... (class file version 61.0)</code></b></summary>
Вы используете более новую версию Java (например, Java 17 или 21). Установите <b>Java 8 (JDK 1.8)</b> и задайте её в <code>JAVA_HOME</code> или в Project SDK в IntelliJ IDEA.
</details>

<details>
<summary><b>2. Ошибка <code>java.lang.UnsatisfiedLinkError: no lwjgl in java.library.path</code></b></summary>
JVM не может обнаружить нативные библиотеки для вашей ОС. Убедитесь, что аргумент <code>-Djava.library.path</code> указывает на директорию с библиотеками (<code>natives-linux</code> или <code>src</code> для Linux, <code>natives-windows</code> или <code>src</code> для Windows).
</details>

<details>
<summary><b>3. Ошибка <code>java.lang.VerifyError</code></b></summary>
Убедитесь, что в аргументах запуска передан флаг <b><code>-noverify</code></b>, либо запускайте клиент через класс <code>StartWithNoVerify</code>.
</details>

---

## 📜 Лицензия

Проект распространяется под лицензией [GNU General Public License v3.0](LICENSE).
