# 软件工程实践一（World of Zuul）实训报告

> 个人仓库：<https://github.com/SodaPromise/world-of-zuul-1-template>

---

## 1. 样例工程组成及结构分析

### 1.1 样例工程类组成

样例工程源代码位于 `src/cn/edu/whut/sept/zuul/` 目录下，共由 **6 个 Java 类**组成：

| 类名 | 职责说明 |
| :--- | :--- |
| `Main` | 程序入口类，负责创建 `Game` 对象并调用 `play()` 启动游戏。 |
| `Game` | 游戏主控类，负责创建迷宫房间、维护玩家当前所在房间、驱动游戏主循环以及分发执行用户命令。 |
| `Room` | 房间类，保存房间描述信息及各方向出口与相邻房间的映射关系（`HashMap<String, Room>`）。 |
| `Parser` | 命令解析器类，从标准输入读取用户输入的文本行，提取命令词与参数词并构造 `Command` 对象。 |
| `CommandWords` | 合法命令词表类，维护游戏支持的所有合法命令词（`go`、`quit`、`help`），负责校验与展示可用命令。 |
| `Command` | 命令封装类，保存解析后得到的命令词（`commandWord`）与第二个参数词（`secondWord`）。 |

### 1.2 样例工程 UML 类图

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

### 1.3 类间关系说明

- **`Main` 依赖 `Game`（`..>`）**：`Main.main()` 中实例化 `Game` 并启动主循环。
- **`Game` 关联 `Parser`（`-->`）**：`Game` 持有 `Parser` 成员变量，通过它获取用户输入命令与可用命令列表。
- **`Game` 关联 `Room`（`-->`）**：`Game` 持有 `currentRoom` 引用当前房间，并在初始化时创建所有房间。
- **`Game` 依赖 `Command`（`..>`）**：`Game.processCommand()`、`goRoom()`、`quit()` 接收并处理 `Command` 对象。
- **`Room` 自关联 `Room`（`-->`）**：每个房间通过 `exits` 映射表指向不同方向上相邻的其他 `Room` 实例，构成迷宫图结构。
- **`Parser` 关联 `CommandWords`（`-->`）**：`Parser` 持有 `CommandWords` 成员变量，用于判断输入命令是否合法以及输出命令列表。
- **`Parser` 依赖 `Command`（`..>`）**：`Parser.getCommand()` 将解析结果封装为 `Command` 对象返回。

### 1.4 初始工程的设计问题

精读样例代码后，识别出以下几处可改进点，它们构成了后续改造的出发点：

| 序号 | 问题 | 影响 |
| :-- | :--- | :--- |
| 1 | `Game.processCommand()` 使用一长串 `if-else` 分支分派命令 | 每增加一个命令都要修改该方法，方法持续膨胀，违反开闭原则 |
| 2 | 所有提示信息直接 `System.out.println` 输出 | 提示去向被写死，无法替换为图形界面 |
| 3 | 玩家身份、所在位置、携带物品等状态散落在 `Game` 与 `Room` 中 | 职责不清，且玩家相关逻辑无法独立演进 |
| 4 | 命令解析固定从 `System.in` 读取 | 解析逻辑无法被界面层复用 |
| 5 | `Parser` 在输入流结束时可能抛出 `NoSuchElementException`；局部 `Scanner` 未关闭 | 健壮性隐患 |

---

## 2. 架构改进：`processCommand()` 的命令模式重构

### 2.1 问题与解决思路

README 任务要求指出：原 `processCommand()` 用一串 `if` 分支分派命令，每加一个命令就要改一次该方法，最终会让方法"膨胀得极其臃肿"。从面向对象设计原则看，这种做法把"命令的识别"和"命令的执行"耦合在了同一个类里，违背了**开闭原则**与**单一职责原则**。

解决思路是引入**命令模式（Command Pattern）**，把"分派"从 `Game` 中抽离出来：

1. **抽象命令执行行为**：定义 `CommandHandler` 接口，统一约定 `boolean execute(Game game, Command command)`，返回值表示该命令是否结束游戏；
2. **每条命令一个类**：把原本 `processCommand()` 中的每个 `if` 分支体抽成独立类（`GoCommand`、`LookCommand` 等），各自只关心自己的业务逻辑；
3. **命令注册表**：`CommandWords` 由"字符串数组"改为 `Map<String, CommandHandler>`，在 `Game` 初始化时完成注册，运行时通过命令词查表得到处理器；
4. **分发逻辑归零**：`processCommand()` 只保留"判空 → 查表 → 执行"三步，不再包含任何 `if` 分支。

### 2.2 实现说明

```mermaid
classDiagram
    class Game {
        -CommandWords commandWords
        -Parser parser
        +processCommand(Command command) boolean
    }
    class CommandWords {
        -Map~String, CommandHandler~ commands
        +registerCommand(String word, CommandHandler handler) void
        +isCommand(String aString) boolean
        +getCommandHandler(String commandWord) CommandHandler
    }
    class CommandHandler {
        <<interface>>
        +execute(Game game, Command command) boolean
    }
    class GoCommand
    class HelpCommand
    class QuitCommand
    class LookCommand

    Game o-- CommandWords : 注册表
    Game ..> Command : 分发
    CommandWords o-- CommandHandler
    CommandHandler <|.. GoCommand
    CommandHandler <|.. HelpCommand
    CommandHandler <|.. QuitCommand
    CommandHandler <|.. LookCommand
```

`Game` 中的分发逻辑改造后如下，代码中不再出现任何命令相关的 `if` 分支：

```java
public boolean processCommand(Command command)
{
    if (command == null || command.isUnknown()) {
        output("I don't know what you mean...");
        return false;
    }

    CommandHandler handler = commandWords.getCommandHandler(command.getCommandWord());
    if (handler == null) {
        output("I don't know what you mean...");
        return false;
    }
    return handler.execute(this, command);
}
```

### 2.3 改造效果

- **新增命令的成本**由"修改 `Game` 的方法体"降为"新增一个命令类 + 注册一行"，本次扩充的 `take`、`drop`、`items`、`eat` 四个命令即在 `processCommand()` **一行未改**的情况下接入；
- **职责边界清晰**：`Game` 只负责流程调度与注册，各命令类只负责自身业务；
- **可扩展性得到验证**：后续第 3 章的图形界面正是复用同一套命令处理器实现的（见 3.3 节）。

---

## 3. 功能扩充实现说明

按照 README 第 4 条"完成 3 项左右的功能扩充实现"的要求，本次选择了参考清单中的第 1、5、7 项。

### 3.1 扩充项一：房间物品系统与 `look` 命令（参考项 1）

| 子需求 | 实现说明 |
| :--- | :--- |
| 物品可存放任意数量，且有描述和重量 | 新增 `Item` 类，封装 `name`、`description`、`weight` 三个不可变属性，`getDetail()` 生成展示文本 |
| 房间可存放物品 | `Room` 增加 `items` 列表，并提供 `addItem`、`removeItem`、`getItem`、`getItems`、`getTotalItemWeight`、`getItemString` 方法 |
| `look` 命令查看房间信息与物品 | 不带参数输出房间描述、出口与全部物品及总重；带物品名参数输出该物品详情 |

五个房间分别预置了 10 件初始物品（校园地图、装饰石、笔记本、投影仪、咖啡、马克杯、笔记本电脑、U 盘、钥匙、教材），使物品系统一进入游戏即可被感知。

### 3.2 扩充项二：`Player` 类、背包负重与魔法饼干（参考项 5）

README 对该扩充项提出了 5 条子需求，实现情况逐条对应如下：

| 子需求 | 实现说明 |
| :--- | :--- |
| 玩家对象保存姓名等基本信息与当前所在房间 | 新增 `Player` 类，持有 `name`（不可变）与 `currentRoom`；**`Game` 原有的 `currentRoom` 字段被迁移到 `Player`**，`Game.getCurrentRoom()` 改为委托访问，避免两份状态不同步 |
| 随身物品总重量不能超过上限 | `maxWeight` 默认 15kg；`canCarry()` 判断加入后是否超重（**恰好等于上限仍允许携带**）；`pickUp()` 先判重再入包，超重时不改变背包 |
| `take` / `drop` 命令，超重给出提示 | 新增 `TakeCommand`、`DropCommand`（支持 `drop all` 丢弃全部）；超重时输出"无法携带 + 当前负重 + 负重上限"的提示信息 |
| `items` 命令打印房间与随身物品 | 新增 `ItemsCommand`，配合 `Player.getInventoryString()`，同时输出房间物品明细与总重、随身物品明细与负重 |
| 随机房间出现 magic cookie，`eat cookie` 增长负重 | `Game.spawnMagicCookie()` 在随机房间投放重量为 0 的魔法饼干；`Player.eatCookie()` 支持"在房间里直接吃"与"拾取后再吃"两种方式，食用后负重上限 +5kg，并在随机房间补发一块新饼干 |

**可测试性设计**：`Game` 额外提供 `Game(Random random)` 构造器，允许注入固定随机源，使魔法饼干的投放位置在单元测试中可复现（详见第 4 章）。

### 3.3 扩充项三：图形化用户界面（参考项 7）

采用**浏览器图形界面**方案：Java 侧基于 JDK 自带的 `com.sun.net.httpserver` 启动本地服务并提供状态与命令接口，前端为原生 HTML/CSS/JS，**不引入任何第三方依赖**（所有图标均为手写内联 SVG，断网可用）。

**界面组成**：

| 区域 | 内容 |
| :--- | :--- |
| 顶部信息栏 | 玩家昵称、当前位置、负重环（随负重与负重上限实时变化）、新游戏/帮助/退出 |
| 左侧 | 羊皮纸风格校园地图（五个房间与连线，当前房间高亮并**可点击房间直接移动**）、当前房间物品列表 |
| 中间 | 深色终端叙事区（保留 Zork 原作的全黑终端质感，并按命令/成功/错误/系统语义着色）、命令输入框、拾取/丢弃/查看/吃饼干四个行动按钮、方向键与快捷命令 |
| 右侧 | 卡片式背包（图标 + 名称 + 重量）、操作提示 |

![图形化界面](docs/screenshots/ui-web.png)

**架构与关键设计**：界面上的按钮与输入框只负责把用户意图翻译成命令字符串，最终统一交给 `Game.processCommand()` 执行，**界面层不含任何游戏规则**；同时 `Game` 增加了 `Consumer<String>` 输出通道与 `Random` 随机源的注入能力，使控制台版与图形版共用同一套游戏逻辑。

---

## 4. 单元测试设计与执行结果

### 4.1 测试思路

测试围绕"**行为可断言、状态可复现、副作用可捕获**"三条原则设计：

1. **输出可捕获**：`Game` 通过 `Consumer<String>` 注入输出通道，把游戏提示收集到列表中直接断言文本，而不必依赖标准输出；
2. **随机可复现**：注入 `new Random(20261220L)`，使魔法饼干的投放位置在每次测试中一致，避免出现随机失败的用例；
3. **输入源可替换**：`Parser` 增加 `getCommand(String)` 重载，测试可直接把命令文本交给解析器，不必向标准输入写数据。

### 4.2 覆盖情况

| 测试类 | 用例数 | 覆盖内容 |
| :--- | :--: | :--- |
| `ItemTest` | 5 | 构造参数校验（空名称、负重量）、属性读取、展示文本 |
| `RoomTest` | 7 | 出口设置与查询、出口方向集合、物品增删查、重量统计、展示文本 |
| `PlayerTest` | 14 | 姓名与房间、非法参数、默认负重、拾取、超重拒绝、负重边界值、丢弃与丢弃全部、按名查找、负重提升、两种方式吃饼干、背包只读保护 |
| `CommandWordsTest` | 7 | 命令注册与查询、非法注册、命令列表顺序、命令文本解析、未知命令、空命令 |
| `CommandDispatchTest` | 16 | 八条命令的完整流程（`go`/`help`/`quit`/`look`/`take`/`drop`/`items`/`eat`）、超重拒绝、移动后状态同步、房间映射 |
| `WebServerTest` | 5 | 静态资源分发、状态接口、命令接口、未知命令、JSON 转义 |
| **合计** | **54** | — |

### 4.3 执行结果

```text
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 -- in cn.edu.whut.sept.zuul.CommandDispatchTest
Tests run:  7, Failures: 0, Errors: 0, Skipped: 0 -- in cn.edu.whut.sept.zuul.CommandWordsTest
Tests run:  5, Failures: 0, Errors: 0, Skipped: 0 -- in cn.edu.whut.sept.zuul.ItemTest
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0 -- in cn.edu.whut.sept.zuul.PlayerTest
Tests run:  7, Failures: 0, Errors: 0, Skipped: 0 -- in cn.edu.whut.sept.zuul.RoomTest
Tests run:  5, Failures: 0, Errors: 0, Skipped: 0 -- in cn.edu.whut.sept.zuul.web.WebServerTest

Tests run: 54, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

测试通过 Maven Surefire 插件随 `mvn -B clean test` 一起执行，GitHub Actions 的 `Java CI & Checkstyle` 工作流在每次推送与 PR 时自动运行同一套测试，保证主干代码始终处于可交付状态。
