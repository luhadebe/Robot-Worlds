
# 🤖 Robot World Project — Team JHB2 🌍

## 🚀 A Java-Based Multi-Client Robot Simulation

---

## 📜 Table of Contents:

* [📁 Project Structure](#-project-structure)
* [📖 Project Description](#-project-description)
* [🛠️ Client/Server Architecture](#-clientserver-architecture)
* [🎨 Server GUI Features](#-server-gui-features)
* [📋 Completed Features](#-completed-features)
* [📋 Outstanding Tasks](#-outstanding-tasks)
* [🔮 Future Improvements](#-future-improvements)
* [👥 Team Members](#-team-members)
* [💻 How to Run](#-how-to-run)

---

## 📁 Project Structure

```
brownfields-robot-worlds-3-jhb-2/
├── 📄 pom.xml
├── 📄 README.md
├── 📄 .gitignore
├── 📄 Ascii-World.txt
├── 📄 Dockerfile
├── 📄 kill-ports.sh
├── 📄 Makefile
├── 📄 pom.xml.versionsBackup
├── 📄 robotworlds.db
├── 📄.idea/
│   └── 📄shelf/
├── 📄.lms/
│   └── 📄.flow/
├── 📁libs/
├── 📁src/
│   ├── 📁main/
│   │   ├── 📁java/
│   │   │   ├── 📁database/
│   │   │   ├── 📁libs/
│   │   │   └── 📁za/co/wethinkcode/robots/
│   │   │       ├── 📁Api/
│   │   │       ├── 📁client/
│   │   │       ├── 📁command/
│   │   │       │   └── 📁look/
│   │   │       ├── 📁config/
│   │   │       ├── 📁database/
│   │   │       ├── 📁DataBaseLayer/
│   │   │       ├── 📁Domain/
│   │   │       │   ├── 📁command/
│   │   │       │   │   └── 📁look/
│   │   │       │   ├── 📁maze/
│   │   │       │   ├── 📁obstacle/
│   │   │       │   ├── 📁robot/
│   │   │       │   └── 📁world/
│   │   │       ├── 📁Infrastructure/
│   │   │       │   ├── 📁client/
│   │   │       │   └── 📁server/
│   │   │       ├── 📁maze/
│   │   │       ├── 📁obstacle/
│   │   │       ├── 📁protocol/
│   │   │       ├── 📁robot/
│   │   │       ├── 📁server/
│   │   │       └── 📁world/
│   │   └── 📁resources/
│   └── 📁test/
│       ├── 📁java/za/co/wethinkcode/robots/
│       │   ├── 📁acceptancetests/
│       │   ├── 📁ApiTests/client/
│       │   ├── 📁client/
│       │   ├── 📁command/
│       │   ├── 📁DataBaseTests/
│       │   ├── 📁maze/
│       │   ├── 📁obstacle/
│       │   ├── 📁server/
│       │   └── 📁world/
│       └── 📁resources/META-INF/services/
└── 📁target/
    ├── 📁classes/za/co/wethinkcode/robots/
    │   ├── 📁Api/
    │   ├── 📁client/
    │   ├── 📁command/look/
    │   ├── 📁config/
    │   ├── 📁database/
    │   ├── 📁maze/
    │   ├── 📁obstacle/
    │   ├── 📁protocol/
    │   ├── 📁robot/
    │   ├── 📁server/
    │   └── 📁world/
    ├── 📁generated-sources/
    ├── 📁generated-test-sources/
    ├── 📁maven-status/
    └── 📁test-classes/za/co/wethinkcode/robots/
        ├── 📁acceptancetests/
        ├── 📁ApiTests/client/
        ├── 📁command/
        ├── 📁DataBaseTests/
        ├── 📁maze/
        ├── 📁obstacle/
        ├── 📁server/
        └── 📁world/
```

### 📦 Package Overview:

- **`API`** - REST API endpoints and controllers
- **`client`** - CLI client implementation for connecting to the server
- **`command`** - Command pattern implementation for robot and server commands
- **`config`** - Configuration management and properties loading
database** / 
- **`Database Layer`** - Database integration and persistence
- **`Domain`** - Core business logic (robot, maze, obstacle, world)
- **`Infrastructure`** - Networking and server/client infrastructure
- **`protocol`** - Communication protocol handling
- **`server`** - Multi-threaded TCP server with client handling
- **`world`** - Game world logic, GUI, and state management

---

## 📖 Project Description

**Robot World** is a Java-based multiplayer robot simulation game where users control robots in a shared 2D world through a CLI client. The server handles the logic, world state, and now includes a Swing-based **graphical interface** for live visual feedback on robot activity and combat.

---

## 🛠️ Client/Server Architecture

### 🖥️ Server:

* Multi-threaded TCP server managing concurrent robot clients
* Generates a 2D map with random obstacles
* Handles game logic: movement, turns, shooting, damage, and repairs
* Hosts a real-time **Swing GUI** to visually represent the robot world

### 🤝 Client:

* Text-based CLI that sends JSON-formatted commands to the server
* Handles full input-output lifecycle from the user to the server
* Displays parsed responses (state, status, damage, errors, etc.)

### 🔄 Communication Protocol:

* All communication is done via **JSON messages** over TCP sockets
* Structure example:

```json
{
  "robot": "bal",
  "command": "forward",
  "arguments": { "steps": 5 }
}
````
---

## 📋 Completed Features

- ✅ Fully functional server-side game engine
- ✅ CLI-based client for each user
- ✅ JSON message protocol
- ✅ Multi-client support with concurrency
- ✅ Server GUI for visualizing robot world
- ✅ Combat system with fire, repair, reload
- ✅ Edge handling (map bounds, obstacles, collisions)
- ✅ World persistence during sessions
- ✅ Layered architecture with Database, Infrastructure, Domain, and API layers
---

## 💻 How to Run

### 🛠️ Requirements:

* ☕ [Java 21+](https://www.oracle.com/java/technologies/javase-downloads.html)
* 🐘 [Apache Maven 3.8+](https://maven.apache.org/download.cgi)

---

### 📥 Clone the Repository:

```bash
git clone git@gitlab.wethinkco.de:aumtabajhb024/brownfields-robot-worlds-3-jhb-2.git/
cd brownfields-robot-worlds
```

---

### 🔨 Build the Project:

```bash
mvn clean install
```
---
## HOW TO PLAY?
### Step 1: Run Server Jar First (in a new terminal):
```bash
java -jar ./src/main/java/libs/robot-world-3.0.0-SNAPSHOT.jar -s 2 -p 5000 -o 1,1
```
### Use CLI Arguments to Configure World :
- `-s` for size, `-p` for port, `-o` for obstacles (x,y coordinates)
- example command to run a server with size 2, port 5000, and obstacles at (1,1):
```bash
java -jar ./src/main/java/libs/robot-world-3.0.0-SNAPSHOT.jar -s 2 -p 5000 -o 1,1
```

---

### Step 2: Run a Client (in a new terminal):

```bash
mvn exec:java -Dexec.mainClass="za.co.wethinkcode.robots.Infrastructure.client.Client"
```

---


### Run WebAPI Server (in a new terminal):

```bash
mvn exec:java -Dexec.mainClass="za.co.wethinkcode.robots.Api.RobotWorldServer"
```
---





### 💬 Example Client Commands:

```
launch robot hal
forward 10
back 10
turn right
look
state
fire
repair
reload
help
```

---

### 🛠️ Example Server Console Commands:

```
robots
dump
quit
purge
```

---

## 📌 Notes

* The server must be started **before any clients connect**
* Each client should be run in its own terminal session

---
