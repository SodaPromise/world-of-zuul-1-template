# 样例工程组成及结构分析

## 1. 样例工程类组成

样例工程源代码位于 `src/cn/edu/whut/sept/zuul/` 目录下，共由 **6 个 Java 类**组成：

| 类名 | 职责说明 |
| :--- | :--- |
| `Main` | 程序入口类，负责创建 `Game` 对象并调用 `play()` 启动游戏。 |
| `Game` | 游戏主控类，负责创建迷宫房间、维护玩家当前所在房间、驱动游戏主循环以及分发执行用户命令。 |
| `Room` | 房间类，保存房间描述信息及各方向出口与相邻房间的映射关系（`HashMap<String, Room>`）。 |
| `Parser` | 命令解析器类，从标准输入读取用户输入的文本行，提取命令词与参数词并构造 `Command` 对象。 |
| `CommandWords` | 合法命令词表类，维护游戏支持的所有合法命令词（`go`、`quit`、`help`），负责校验与展示可用命令。 |
| `Command` | 命令封装类，保存解析后得到的命令词（`commandWord`）与第二个参数词（`secondWord`）。 |

## 2. 样例工程 UML 类图

```mermaid 
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        -createRooms() void
        +play() void
        -printWelcome() void
        -processCommand(Command command) boolean
        -printHelp() void
        -goRoom(Command command) void
        -quit(Command command) boolean
    }

    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String description)
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String direction) Room
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String aString) boolean
        +showAll() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    Main ..> Game : creates
    Game --> Parser : parser
    Game --> Room : currentRoom
    Game ..> Command : processes
    Room --> Room : exits
    Parser --> CommandWords : commands
    Parser ..> Command : creates
```

## 3. 类间关系说明

- **`Main` 依赖 `Game`（`..>`）**：`Main.main()` 中实例化 `Game` 并启动主循环。
- **`Game` 关联 `Parser`（`-->`）**：`Game` 持有 `Parser` 成员变量，通过它获取用户输入命令与可用命令列表。
- **`Game` 关联 `Room`（`-->`）**：`Game` 持有 `currentRoom` 引用当前房间，并在初始化时创建所有房间。
- **`Game` 依赖 `Command`（`..>`）**：`Game.processCommand()`、`goRoom()`、`quit()` 接收并处理 `Command` 对象。
- **`Room` 自关联 `Room`（`-->`）**：每个房间通过 `exits` 映射表指向不同方向上相邻的其他 `Room` 实例，构成迷宫图结构。
- **`Parser` 关联 `CommandWords`（`-->`）**：`Parser` 持有 `CommandWords` 成员变量，用于判断输入命令是否合法以及输出命令列表。
- **`Parser` 依赖 `Command`（`..>`）**：`Parser.getCommand()` 将解析结果封装为 `Command` 对象返回。
