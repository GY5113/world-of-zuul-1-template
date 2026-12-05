# 软件工程实训报告

## 一.样例工程结构分析

### 1.1工程概述

"World of Zuul" 是一个基于控制台的简单文本冒险游戏。玩家在由若干房间构成的迷宫中移动，通过输入英文命令探索房间、获取帮助并退出游戏。

本项目采用纯 Java 实现，所有源码位于单一包 `cn.edu.whut.sept.zuul` 下，共 6 个类。游戏用「房间—出口」的图结构表示迷宫：`Room` 对象保存描述和方向到相邻房间的映射，`Game` 负责装配迷宫并驱动主循环，`Parser` 把用户输入解析为 `Command` 对象，再由 `Game` 分派执行。

```
world-of-zuul-1-template/
├── README.md                     # 实训任务说明
├── REPORT.md                     # 本报告
├── .gitignore                    # 忽略 out/ 与 .idea/
├── .github/workflows/linter.yml  # super-linter CI 配置
└── src/cn/edu/whut/sept/zuul/
    ├── Main.java                 # 程序入口
    ├── Game.java                 # 游戏主控（已含 Javadoc 标注样例）
    ├── Parser.java               # 输入解析
    ├── CommandWords.java         # 合法命令表
    ├── Command.java              # 命令数据对象
    └── Room.java                 # 房间与出口
```

### 1.2 UML类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +play()
        -createRooms()
        -processCommand(Command)
        -goRoom(Command)
        -printHelp()
        -quit(Command)
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        +setExit(String, Room)
        +getExit(String) Room
        +getShortDescription() String
        +getLongDescription() String
    }
    Main ..> Game : creates / calls play()
    Game *-- Parser : has
    Game *-- Room : has / creates
    Game ..> Command : creates
    Parser *-- CommandWords : has
    Parser ..> Command : creates
```

## 二.基线运行记录

### 2.1 运行环境

- 操作系统：Windows 11（Git Bash / MINGW64）
- JDK：OpenJDK 17.0.20.1（Temurin）
- 项目根目录：`E:/java_software_shijian/world-of-zuul-1-template`

### 2.2 运行结果

```
Welcome to the World of Zuul!
World of Zuul is a new, incredibly boring adventure game.
Type 'help' if you need help.

You are outside the main entrance of the university.
Exits: east south west
> help
You are lost. You are alone. You wander
around at the university.

Your command words are:
go  quit  help
> go east
You are in a lecture theater.
Exits: west
> go west
You are outside the main entrance of the university.
Exits: east south west
> go north
There is no door!
> go
Go where?
> quit now
Quit what?
> xyz
I don't know what you mean...
> quit
Thank you for playing.  Good bye.
```

### 2.3 输入输出对照表

| 序号 | 输入 | 预期输出 | 实际输出 | 是否一致 |
|---|---|---|---|---|
| 1 | `help` | 帮助信息与命令列表 | 帮助信息与命令列表 | 是 |
| 2 | `go east` | You are in a lecture theater. / Exits: west | 同左 | 是 |
| 3 | `go west` | You are outside the main entrance of the university. / Exits: east south west | 同左 | 是 |
| 4 | `go north` | There is no door! | There is no door! | 是 |
| 5 | `go` | Go where? | Go where? | 是 |
| 6 | `quit now` | Quit what? | Quit what? | 是 |
| 7 | `xyz` | I don't know what you mean... | I don't know what you mean... | 是 |
| 8 | `quit` | Thank you for playing.  Good bye. | Thank you for playing.  Good bye. | 是 |

### 2.4.本阶段Git记录

```bash
git add REPORT.md
git commit -m "docs: 添加工程结构分析与UML类图"
git push origin master
```

## 三.代码规范与Javadoc标注

### 3.1标注依据与目标

依据 README 任务 2 的要求，参照 `Game.java` 中的标注样例，对包、类、方法、代码片段、参数和语句等层次进行注释。目标是让代码具备自解释性，并能通过 `javadoc` 工具生成 API 文档。

本次标注覆盖 `Command.java`、`CommandWords.java`、`Parser.java`、`Room.java`、`Main.java` 五个原本无注释的源文件，并新增 `package-info.java` 描述包职责；`Game.java` 作为样例保持原样。

注意：`Game.java` 样例把类注释写在 `package` 语句之前，Javadoc 工具不会把它识别为类文档。本次标注按标准做法处理——类注释紧贴在类声明之前，包注释单独放入 `package-info.java`。

### 3.2 标注层次对照表

| 层次 | 实现方式 | 示例 |
|---|---|---|
| 包 | 新增 `package-info.java`，`/ ** ... * /` 后接 `package` 声明 | 描述本包六个类的职责与协作关系 |
| 类 | 类声明前 `/ ** ... * /`，含职责描述、`@author`、`@version` | `Command` 说明其封装命令词与参数 |
| 方法 | 方法前 `/ ** ... * /`，含功能描述、`@param`、`@return` | `Room.setExit(String, Room)` 说明两个参数含义 |
| 字段 | 字段前 `/ * * ... * /` 单行注释 | `/** 方向名称到相邻房间的映射；没有门的方向不在表中。 */` |
| 代码片段 | 关键逻辑处 `//` 注释，说明意图而非翻译代码 | `// 只有第一个词登记在命令表中才构造有效命令` |
| 参数与语句 | `@param` 逐个说明；关键分支与边界条件加 `//` | `@return 该方向连通的房间；若该方向没有出口则返回 null` |

### 3.3 新增package-info.java

```java
/**
 * World of Zuul 文本冒险游戏的核心包。
 * <p>
 * 本包包含游戏的入口类、主控类、命令解析相关类以及房间类：
 * {@link Main} 负责启动程序，{@link Game} 装配迷宫并驱动主循环，
 * {@link Parser} 将用户输入解析为 {@link Command}，
 * {@link CommandWords} 维护合法命令列表，{@link Room} 表示迷宫中的房间。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
```

### 3.4 Javadoc文档生成验证

```powershell
javadoc -encoding UTF-8 -charset UTF-8 -d out/doc src/cn/edu/whut/sept/zuul/*.java
```

生成结果：命令正常结束，未出现错误。

### 3.5 回归一致性结论

标注完成后重新编译并以相同的 8 条命令序列运行，输出与第 2 节基线**逐字一致**：

- `go north` 仍为 `There is no door!`
- `go` 仍为 `Go where?`
- `quit now` 仍为 `Quit what?`
- `xyz` 仍为 `I don't know what you mean...`
- `quit` 仍为 `Thank you for playing.  Good bye.`

本次工作仅增加注释，未改变任何程序行为。

### 3.6 本阶段Git记录

```bash
git add -A
git commit -m "docs: 按javadoc规范补全全部源码注释"
git push origin master
git status
```

## 四. 设计缺陷分析与命令分派重构

### 4.1 现有设计的问题

原始 `Game.processCommand()` 通过字符串比较逐条分派命令：

```java
String commandWord = command.getCommandWord();
if (commandWord.equals("help")) {
    printHelp();
}
else if (commandWord.equals("go")) {
    goRoom(command);
}
else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

存在以下缺陷：

1. **违反开闭原则**：每增加一条命令，都要修改 `Game` 的这个方法，在 if 链中增加一个分支。修改越频繁，方法越臃肿，出错概率越高。
2. **违反单一职责原则**：`Game` 既负责迷宫装配、主循环、当前房间状态，又负责所有命令的具体处理逻辑，职责过多。
3. **高耦合**：命令词字符串散落在 `CommandWords.validCommands` 和 `Game.processCommand()` 两处，新增命令必须同步修改两个文件，容易遗漏。
4. **不利于测试**：命令处理逻辑只能通过与 `Game` 完整实例交互来验证，难以独立测试单个命令。

### 4.2 解决思路：命令模式 + 注册表

采用命令模式（Command Pattern）把每条命令的处理逻辑封装成独立对象：

- 定义接口 `CommandAction`，统一方法签名为 `boolean execute(Game game, Command command)`，返回 `true` 表示请求结束游戏。
- 为 `help`、`go`、`quit` 分别建立实现类 `HelpAction`、`GoAction`、`QuitAction`。
- `Game` 持有一个 `Map<String, CommandAction> actions` 注册表，在构造函数中把命令词映射到对应动作对象。
- `processCommand()` 简化为一次查表：先判断是否为未知命令，再调用 `actions.get(commandWord).execute(this, command)`。

重构后，新增命令只需两步：在 `CommandWords.validCommands` 中加入命令词，在 `Game` 构造函数中注册一个 `CommandAction` 实现。`Game.processCommand()` 本身不再改动。

### 4.3 重构前的回归基线

重构前先建立回归测试集，重构后以相同输入重跑，要求输出逐字一致。

### 4.4 重构实现

新增 4 个源文件，修改 1 个源文件：

| 文件 | 变化 | 说明 |
|---|---|---|
| `CommandAction.java` | 新增 | 命令动作接口，声明 `execute(Game, Command)` |
| `HelpAction.java` | 新增 | 实现 help 命令，调用 `game.printHelp()`，返回 false |
| `GoAction.java` | 新增 | 实现 go 命令，调用 `game.goRoom(command)`，返回 false |
| `QuitAction.java` | 新增 | 实现 quit 命令，返回 `game.quit(command)` |
| `Game.java` | 修改 | 增加 `actions` 注册表；`processCommand()` 改为查表分派；`printHelp()`/`goRoom()`/`quit()` 由 `private` 改为包级可见，供动作对象调用，但字段仍保持私有 |

`Game` 构造函数中的注册表初始化：

```java
actions = new HashMap<>();
actions.put("help", new HelpAction());
actions.put("go", new GoAction());
actions.put("quit", new QuitAction());
```

重构后的 `processCommand()`：

```java
private boolean processCommand(Command command)
{
    if(command.isUnknown()) {
        System.out.println("I don't know what you mean...");
        return false;
    }
    CommandAction action = actions.get(command.getCommandWord());
    if(action == null) {
        // Parser 已校验命令词，理论上不会走到这里
        return false;
    }
    return action.execute(this, command);
}
```

### 4.5 重构后的类图

```mermaid
classDiagram
    class CommandAction {
        <<interface>>
        +execute(Game, Command) boolean
    }
    class HelpAction {
        +execute(Game, Command) boolean
    }
    class GoAction {
        +execute(Game, Command) boolean
    }
    class QuitAction {
        +execute(Game, Command) boolean
    }
    class Game {
        -Map~String,CommandAction~ actions
        -processCommand(Command)
        +play()
    }
    CommandAction <|.. HelpAction
    CommandAction <|.. GoAction
    CommandAction <|.. QuitAction
    Game o-- CommandAction : 注册表持有
    Game ..> HelpAction : 创建并注册
    Game ..> GoAction : 创建并注册
    Game ..> QuitAction : 创建并注册
```

与第 1.2 节原始类图相比，`Game` 不再直接承担命令分派职责，命令处理逻辑被分散到实现同一接口的多个类中。新增命令时只需增加实现类并注册，无需修改 `processCommand()`。

### 4.6 测试与回归结果

编译与运行命令：

```powershell
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java
java -cp out cn.edu.whut.sept.zuul.Main
```

以与第 2 节相同的 8 条命令重跑，结果如下：

| 序号 | 输入 | 输出 | 与基线一致 |
|---|---|---|---|
| 1 | `help` | 帮助信息与 `go  quit  help` | 是 |
| 2 | `go east` | You are in a lecture theater. / Exits: west | 是 |
| 3 | `go west` | You are outside the main entrance of the university. / Exits: east south west | 是 |
| 4 | `go north` | There is no door! | 是 |
| 5 | `go` | Go where? | 是 |
| 6 | `quit now` | Quit what? | 是 |
| 7 | `xyz` | I don't know what you mean... | 是 |
| 8 | `quit` | Thank you for playing.  Good bye. | 是 |

另外执行 `javadoc -encoding UTF-8 -charset UTF-8 -d out/doc src/cn/edu/whut/sept/zuul/*.java`，新增的 4 个类文档均正常生成，无错误。

结论：重构未改变任何外部可观察行为，回归测试通过；命令处理已模块化，新增命令的成本从"修改 `Game` 的 if 链 + 命令词表两处"降低为"增加实现类 + 注册 + 命令词表三处，但 `Game` 的核心分派逻辑保持稳定"。

### 4.7 本阶段Git记录

```bash
git add -A
git commit -m "refactor: 用命令模式替换processCommand的if-else分派"
git push origin master
git status
```

## 五.功能扩充

### 5.1 房间物品与look命令

**需求**：一个房间可存放任意数量的物件，每个物件有描述和重量；玩家可用 look 命令查看当前房间及房间内所有物品。

**实现**：

| 文件 | 变化 |
|---|---|
| `Item.java` | 新增，封装名称、描述、重量三个属性 |
| `Room.java` | 增加 `List<Item> items` 及 `addItem()`、`getItems()`、`getItemList()`、`getTotalWeight()` |
| `LookAction.java` | 新增，实现 `CommandAction`，调用 `game.showLook()` |
| `Game.java` | 注册 look 命令，新增 `showLook()`，在 `createRooms()` 中为每个房间放置物品 |
| `CommandWords.java` | 合法命令表增加 `look` |

保持 `Room.getLongDescription()` 不变，使进入房间时的输出与基线一致；物品清单由 look 命令单独打印，从而将回归差异限制在 help 命令列表。

**运行示例**：

```

>look
You are outside the main entrance of the university.
Exits: east south west
Items here:
  map - a folded campus map (weight: 1)
Total weight: 1
>go east
You are in a lecture theater.
Exits: west
>look
You are in a lecture theater.
Exits: west
Items here:
  ticket - a lecture ticket (weight: 1)
Total weight: 1
```


**回归结论**：除 help 列表新增 look 外，原有 8 条基线命令输出保持不变。

### 5.1.1 本阶段Git记录

```bash
git add -A
git commit -m "feat: 增加房间物品与look命令"
git push origin master
```

### 5.2 功能二：back 命令

**需求**：玩家输入 back 命令后返回上一个房间；若没有可回退的房间，给出提示。

**实现**：

| 文件 | 变化 |
|---|---|
| `BackAction.java` | 新增，实现 `CommandAction`，调用 `game.goBack()` |
| `Game.java` | 新增 `previousRoom` 字段；`goRoom()` 在移动成功前记录当前房间；新增 `goBack()`；注册 back 命令 |
| `CommandWords.java` | 合法命令表增加 `back` |

**关键代码**：

```java
// goRoom() 中，移动成功前记录来源房间
previousRoom = currentRoom;
currentRoom = nextRoom;

// goBack()：一步回退
if(previousRoom == null) {
    System.out.println("You cannot go back.");
    return;
}
currentRoom = previousRoom;
previousRoom = null;
```

**运行示例**：

```
> go east
You are in a lecture theater.
Exits: west
> back
You are outside the main entrance of the university.
Exits: east south west
> back
You cannot go back.
> go south
You are in a computing lab.
Exits: east north
> back
You are outside the main entrance of the university.
Exits: east south west
```

**设计说明**：本版本用单个 `previousRoom` 字段实现，只能回退一步。

**回归结论**：除 help 列表新增 back 外，原有 8 条基线命令输出保持不变。

### 5.2.1 git 提交记录

```bash
git add -A
git commit -m "feat: back支持逐层回退"
git push origin master
```

### 5.3 随机传送房间

**需求**：增加具有传输功能的房间，玩家进入后被随机传送到另一个房间。

**实现**：采用继承与多态。在 `Room` 中新增 `uponEntry()` 方法，默认返回自身；新建 `TransportRoom` 继承 `Room` 并重写该方法，用 `Random` 从目标房间数组中随机选一个返回。`Game.goRoom()` 中把 `currentRoom = nextRoom` 改为 `currentRoom = nextRoom.uponEntry()`，普通房间行为不变，传送房间自动触发跳转。

| 文件 | 变化 |
|---|---|
| `TransportRoom.java` | 新增，继承 `Room`，重写 `uponEntry()` 实现随机传送 |
| `Room.java` | 新增 `uponEntry()` 默认实现，返回自身 |
| `Game.java` | 把 office 创建为 `TransportRoom` 并传入候选房间；`goRoom()` 调用 `uponEntry()` |

**关键代码**：

```java
// Room.java：默认实现，普通房间进入后原地停留
public Room uponEntry()
{
    return this;
}

// TransportRoom.java：重写，随机跳转
@Override
public Room uponEntry()
{
    System.out.println("A strange force sweeps you away!");
    return destinations[random.nextInt(destinations.length)];
}

// Game.goRoom()：移动时调用，多态决定实际停留的房间
currentRoom = nextRoom.uponEntry();
```

**运行示例**：

```
> go south
You are in a computing lab.
Exits: east north
> go east
A strange force sweeps you away!
You are in the campus pub.
Exits: east
> look
You are in the campus pub.
Exits: east
Items here:
  mug - a coffee mug (weight: 2)
Total weight: 2
```

**设计说明**：用多态替代 `if (room instanceof TransportRoom)` 的类型判断，符合开闭原则——今后新增其他特殊房间只需继承 `Room` 并重写 `uponEntry()`，`Game.goRoom()` 无需修改。选择 office 作为传送房间，使基线 8 条命令（均不经过 office）输出保持不变。传送目标随机，每次进入结果可能不同。

**问题记录**：初次编写时 `TransportRoom.java` 被误放在 `src\cn\edu\` 目录下，与其声明的包 `cn.edu.whut.sept.zuul` 不匹配，导致 `Room cannot be resolved to a type` 等一系列编译错误。将文件移入正确包目录 `src\cn\edu\whut\sept\zuul\` 后全部消除。这说明 Java 要求源文件的物理路径必须与 `package` 声明一致。

**回归结论**：原有 8 条基线命令输出保持不变；随机传送功能单独验证通过。

### 5.3.1 本阶段Git记录

```bash
git add -A
git commit -m "feat: 增加随机传送房间"
git push origin master
```

### 5.4 Player 类与背包系统

**需求**：新建独立的 Player 类表示玩家，保存姓名、当前房间与随身物品；物品总重不能超过上限；增加 take、drop、items、eat 命令；房间中随机放置 magic cookie，吃掉后提升负重能力。

**实现**：

| 文件 | 变化 |
|---|---|
| `Player.java` | 新增，封装姓名、当前房间、物品列表、负重上限（初始 5），提供 `addItem()`（超重拒绝）、`removeItem()`、`removeAllItems()`、`increaseMaxWeight()` |
| `Room.java` | 新增 `findItem(String)`、`removeItem(String)`，支持按名称查找与取走物品 |
| `TakeAction.java` | 新增，调用 `game.take(command)` |
| `DropAction.java` | 新增，调用 `game.drop(command)` |
| `ItemsAction.java` | 新增，调用 `game.showItems()` |
| `EatAction.java` | 新增，调用 `game.eat(command)` |
| `Game.java` | 持有 `player` 字段并注册 4 个新命令；移动/回退时同步玩家房间；`createRooms()` 随机放置 magic cookie；实现 `take()`/`drop()`/`showItems()`/`eat()` |
| `CommandWords.java` | 合法命令表增加 `take`、`drop`、`items`、`eat` |

**关键代码**：

```java
// Player.addItem()：超重拒绝
public boolean addItem(Item item)
{
    if(getTotalWeight() + item.getWeight() > maxWeight) {
        return false;
    }
    items.add(item);
    return true;
}

// Game.take()：拾取并检查负重
if(player.addItem(item)) {
    currentRoom.removeItem(itemName);
    System.out.println("You took the " + itemName + ".");
}
else {
    System.out.println("You cannot carry that much weight.");
}

// Game.eat()：eat cookie 提升上限 5
player.increaseMaxWeight(5);
```

**运行示例**（本次验证实际输出，magic cookie 随机落在起点）：

```
> help
Your command words are:
go  quit  help  look  back  take  drop  items  eat
> take map
You took the map.
> items
Items here:
  cookie - a magic cookie (weight: 0)
Total weight: 0

You are carrying:
  map - a folded campus map (weight: 1)
Total weight: 1 / 5
```

**负重上限验证**：laptop 位于 lab 房间，需先 `go south` 到达后再 `take laptop`。此时背包已有 map(1)，laptop 重 6，总重 7 > 上限 5，系统输出 `You cannot carry that much weight.`，超重拒绝生效。拾取 `cookie` 后执行 `eat cookie`，上限由 5 提升到 10，再拾取 laptop 即可成功。

**设计说明**：`eat cookie` 按 Parser 的两词解析规则处理——命令词为 `eat`，第二个词为 `cookie`，`EatAction` 委托 `Game.eat()` 校验第二词并消耗玩家背包中的饼干。四个新命令沿用功能三的命令模式注册表，新增命令无需改动 `processCommand()`。玩家的当前房间由 `Game` 在移动/回退时通过 `player.setCurrentRoom()` 同步，满足“玩家对象保存当前所在房间”的需求。magic cookie 用 `Random` 从四个普通房间中随机选一个放置，重玩性更强。

**回归结论**：原有 8 条基线命令输出保持不变；背包拾取、物品清单、负重上限均验证通过。

### 5.4.1 git提交记录

```bash
git add -A
git commit -m "feat: 增加Player类与背包命令"
git push origin master
```

### 5.5 网络多人模式与玩家登录

**需求**：扩充游戏架构，支持网络多人游戏，具备玩家登录功能。

**实现**：采用 C/S 架构与多线程，新建三个独立文件，不改动单机版代码（保证原有回归基线不受影响）。

| 文件 | 变化 |
|---|---|
| `ZuulServer.java` | 新增，监听 12345 端口；创建共享迷宫；每接受一个连接启动一个 `ClientHandler` 线程；维护在线玩家表 |
| `ClientHandler.java` | 新增，处理登录（用户名，重名自动加后缀）、命令解析与执行；每个玩家独立 `Player` 与回退栈；用服务器锁保护共享状态 |
| `ZuulClient.java` | 新增，连接服务器、登录、收发命令；用 `<<END>>` 标记判断一次响应结束 |

**命令集**：`help`、`go <方向>`、`look`、`items`、`take <物品>`、`drop [物品]`、`back`、`who`、`quit`。其中 `who` 用于查看在线玩家及其所在房间，体现多人特性。

**关键代码**：

```java
// ZuulServer：接受连接，每客户端一个线程
while (true) {
    Socket socket = listener.accept();
    new Thread(new ClientHandler(socket, server)).start();
}

// ClientHandler：登录并登记玩家
player = new Player(name, server.getStartRoom());
server.getPlayers().put(name, player);

// ClientHandler：共享状态加锁保护
synchronized (server.getLock()) {
    // 命令处理...
}
```

**运行示例**：启动服务器后，开两个客户端分别以 `wd`、`zgy` 登录。

客户端一（`wd`）：

```
Enter your name:
> wd
Welcome, wd! Type 'help' for commands.
You are outside the main entrance of the university.
Exits: east south west
> go east
You are in a lecture theater.
Exits: west
> look
You are in a lecture theater.
Exits: west
Items here:
  ticket - a lecture ticket (weight: 1)
Total weight: 1
> take ticket
You took the ticket.
> items
There are no items here.

You are carrying:
  ticket - a lecture ticket (weight: 1)
Total weight: 1 / 5
> who
Online players:
  wd - in a lecture theater
> back
You are outside the main entrance of the university.
Exits: east south west
> quit
Goodbye!
```

客户端二（`zgy`，在 `wd` 拿走物品后进入同一房间）：

```
Enter your name:
> zgy
Welcome, zgy! Type 'help' for commands.
You are outside the main entrance of the university.
Exits: east south west
> go east
You are in a lecture theater.
Exits: west
> look
You are in a lecture theater.
Exits: west
There are no items here.
> take ticket
There is no ticket here.
> items
There are no items here.

You are carrying nothing.
> who
Online players:
  zgy - in a lecture theater
> back
You are outside the main entrance of the university.
Exits: east south west
> quit
Goodbye!
```

**多人特性验证**：

1. **共享迷宫**：`wd` 从 lecture theater 拿走 ticket 后，`zgy` 进入同一房间 `look` 显示 `There are no items here.`，说明房间对象是所有客户端共享的。
2. **玩家状态隔离**：`wd` 的背包中有 ticket，`zgy` 的 `items` 显示 `You are carrying nothing.`，说明每个客户端拥有独立的 `Player` 对象。
3. **在线玩家管理**：`who` 命令列出当前在线玩家及其房间；`wd` 退出后 `zgy` 的 `who` 只显示自己，说明登录/退出会动态维护在线玩家表。
4. **独立回退栈**：两个客户端各自 `back`，互不影响。

**设计说明**：网络版复用 `Room`、`Item`、`Player` 等模型类，但没有复用 `Game` 的命令打印逻辑——因为后者写死在 `System.out`，直接复用会破坏单机版行为。网络版将命令执行结果作为字符串回写客户端，所有共享状态（迷宫、在线玩家表）用同一把锁保护，避免多线程并发冲突。这与单机版形成"同一领域模型、两套交互外壳"的结构。

**回归结论**：单机版 8 条基线命令输出保持不变；网络版登录、多客户端、共享迷宫与 `who` 命令验证通过。

### 5.5.1 本阶段Git记录

```bash
git add -A
git commit -m "feat: 实现网络多人模式"
git push origin master
```

### 5.6 图形化用户界面

**需求**：为网络版游戏增加图形化用户界面，用户可以通过图形化界面执行游戏功能。

**实现**：新建独立的 Swing 客户端 `ZuulGui.java`，复用功能六的服务端与 `<<END>>` 通信协议，不改动任何已有文件。

| 文件 | 变化 |
|---|---|
| `ZuulGui.java` | 新增，Swing 图形界面客户端：登录对话框、只读输出区、命令输入框与发送按钮、12 个快捷命令按钮 |

**界面组成**：

- 输出区：`JTextArea` 只读、自动换行、带滚动条，显示服务器响应，追加后自动滚到底部。
- 输入区：`JTextField` + 发送按钮，回车也可发送。
- 快捷按钮：`go north`、`go east`、`go south`、`go west`、`look`、`items`、`take map`、`drop`、`back`、`who`、`help`、`quit`。

**关键代码**：

```java
// 网络连接与登录放在独立线程，避免阻塞界面
new Thread(() -> {
    socket = new Socket(host, ZuulServer.PORT);
    in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    readResponse();          // 读掉服务器的姓名提示，保持协议对齐
    send(name);              // 发送用户名登录
    append(readResponse());  // 显示欢迎信息与初始房间
    running = true;
    setConnected(true);
    readLoop();
}, "zuul-gui-network").start();

// 网络线程更新界面必须切回事件派发线程（EDT）
private void append(String text)
{
    SwingUtilities.invokeLater(() -> {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    });
}

// 读到 Goodbye! 说明服务器已确认退出，关闭窗口
if (response.contains("Goodbye!")) {
    running = false;
    SwingUtilities.invokeLater(() -> {
        JOptionPane.showMessageDialog(this, "游戏结束，感谢游玩！");
        dispose();
    });
}
```

**运行示例**：启动 `ZuulServer` 后运行 `ZuulGui`，输入用户名登录，点击 `go east`、`look`、`who`、`quit` 按钮，界面实际效果如下。

![图 5-1 图形界面客户端运行截图](images/gui-client.png)

图 5-1　图形界面客户端运行截图。输出区显示命令回显与服务器响应，底部为 12 个快捷命令按钮；`quit` 后弹出"游戏结束，感谢游玩！"提示。

截图中输出区对应的文字内容：

```
You are outside the main entrance of the university.
Exits: east south west
已连接服务器，可以开始游戏。
> go east
You are in a lecture theater.
Exits: west
> look
You are in a lecture theater.
Exits: west
There are no items here.
> who
Online players:
  wd - in a lecture theater
> quit
Goodbye!
```

**多人特性验证**：截图中 `who` 命令列出了另一个在线玩家 `wd`，且 `wd` 与当前玩家同在 lecture theater。由于 `wd` 已先取走该房间的 ticket，当前玩家 `look` 显示 `There are no items here.`——这与功能六的结论一致：房间物品由所有客户端共享，玩家背包各自独立。该截图同时证明了 GUI 客户端已正确接入多人网络模式。

**设计说明**：GUI 作为"第三种交互外壳"接入同一套领域模型——单机版用 `System.out` 直接打印，命令行网络版把响应打印到控制台，GUI 版把响应渲染到文本区。三者共享 `Room`、`Item`、`Player` 等模型类与网络协议，互不干扰。登录阶段必须先读掉服务器的姓名提示再发用户名，否则协议错位；网络线程不能直接在 `JTextArea` 上追加文本，必须通过 `SwingUtilities.invokeLater` 切回 EDT，否则会出现界面假死或并发异常。

**回归结论**：单机版 8 条基线命令输出保持不变；命令行版 `ZuulClient` 不受影响；GUI 版登录、命令按钮、文字输入、多窗口 `who` 均验证通过。

### 5.6.1 本阶段Git记录

```bash
git add -A
git commit -m "feat: 增加图形用户界面客户端"
git push origin master
```

### 5.7 数据库持久化

**需求**：为游戏增加数据库功能，用于保存游戏状态和用户设置。

**实现**：采用 SQLite + JDBC。新增 `GameDatabase.java` 作为数据访问层，数据库文件为项目根目录的 `zuul.db`，首次运行自动建表。服务端在玩家登录时自动读取存档、退出时自动保存；客户端新增 save / saved / set / setting 四条命令。

**表结构**：

| 表 | 字段 | 用途 |
|---|---|---|
| `players` | name(主键), current_room, max_weight | 玩家身份、所在房间与负重上限 |
| `player_items` | player_name, item_name, item_description, item_weight | 玩家背包物品 |
| `settings` | key(主键), value | 用户设置 |

**关键代码**：

```java
// 保存玩家：覆盖基本信息 + 删除旧物品后重写，实现幂等存档
ps = connection.prepareStatement("DELETE FROM player_items WHERE player_name=?");

// 加载玩家：按描述找回 Room 对象，重建 Player 与背包
Room room = rooms.get(roomDesc);
if (room == null) room = startRoom;
Player player = new Player(name, room);
player.getItems().add(new Item(...));  // 存档已合法，不再校验负重

// 登录时自动恢复
player = server.getDatabase().loadPlayer(name, server.getStartRoom(), server.getRoomsByDescription());
```

**运行示例**：

```
Welcome, alice! Type 'help' for commands.
已从数据库恢复存档。
You are in a lecture theater.
Exits: west
Items here:
  ticket - a lecture ticket (weight: 1)
Total weight: 1
You are carrying:
  ticket - a lecture ticket (weight: 1)
Total weight: 1 / 5
> saved
Saved players:
  alice
> set theme=dark
Setting saved: theme=dark
> setting
Settings:
  theme=dark
```

**设计说明**：`GameDatabase` 把 SQL 细节封装在内部，服务端只调用 `savePlayer` / `loadPlayer` 等语义化方法。所有数据库访问都放在 `synchronized (server.getLock())` 临界区内，避免多线程并发冲突。玩家位置用房间描述字符串存取，通过 `roomsByDescription` 索引还原为 Room 对象；若房间布局变化导致匹配失败则回退到起点，保证健壮性。运行生成的 `zuul.db` 已加入 `.gitignore`，不纳入版本库。

**回归结论**：单机版 8 条基线命令输出保持不变；网络版登录、多人、共享迷宫功能不受影响；存档恢复、玩家列表、用户设置读写均验证通过。

## 六.单元测试

### 6.1 测试目标与方案

根据 README 任务 5 的要求，针对功能改进和扩充编写单元测试。由于本项目是纯源码工程，没有 Maven / Gradle 构建工具，因此采用**零依赖的纯 Java 测试类**，不引入 JUnit，避免改变现有工程结构。

测试文件：

```text
src/cn/edu/whut/sept/zuul/ZuulTest.java
```

测试入口为 `main()` 方法，内部自定义 `check()`、`eq()`、`isNull()`、`notNull()`、`isTrue()`、`isFalse()` 六类断言，并统计通过数、失败数。测试范围覆盖正常路径、异常路径和边界条件。

### 6.2 为可测试性所做的调整

为了让测试能够注入模拟输入和独立数据库，向两个已有类增加了重载构造方法；原有构造方法和外部行为保持不变。

| 文件 | 调整 | 目的 |
|---|---|---|
| `Parser.java` | 新增 `Parser(Scanner reader)` | 测试时传入字符串扫描器，不读取标准输入 |
| `GameDatabase.java` | 新增 `GameDatabase(String url)` | 测试时传入 `jdbc:sqlite::memory:`，使用内存数据库，不污染 `zuul.db` |

关键代码：

```java
// Parser.java
public Parser(Scanner reader)
{
    commands = new CommandWords();
    this.reader = reader;
}

// GameDatabase.java
public GameDatabase(String url)
{
    try {
        connection = DriverManager.getConnection(url);
        createTables();
    }
    catch (SQLException e) {
        throw new RuntimeException("数据库初始化失败：" + e.getMessage(), e);
    }
}
```

### 6.3 测试覆盖设计

| 被测类 | 断言数 | 覆盖重点 |
|---|---:|---|
| `Command` | 11 | 合法命令、无参命令、未知命令、全空命令，`isUnknown()` 与 `hasSecondWord()` |
| `CommandWords` | 22 | 9 个合法命令、非法命令、大小写、空字符串、`null`、`showAll()` 输出 |
| `Item` | 6 | 名称、描述、重量、`toString()`，以及零重量和大重量物品 |
| `Room` | 22 | 出口设置与覆盖、不存在的方向、长描述、`uponEntry()`、物品增删改查与总重量 |
| `Player` | 23 | 姓名、当前房间、背包、负重上限、超重拒绝、边界重量 5、上限增减 |
| `Parser` | 9 | 正常解析、单词命令、未知命令、空行、多词截断、大小写敏感 |
| `TransportRoom` | 3 | 继承房间描述、50 次随机传送目标验证、单目标边界 |
| `Game` | 26 | `quit`、`go`、`back`、`take`、`drop`、`eat`、`look`、`items`、`help`，以及缺参、无门、无历史、无物品、超重等异常路径 |
| `GameDatabase` | 18 | 玩家存档 CRUD、背包恢复、覆盖保存、未知房间回退、设置读写与空结果 |
| **合计** | **140** | 覆盖正常路径、异常路径与边界条件 |

测试实现中使用了以下技术：

1. **输出捕获**：通过替换 `System.out` 为 `ByteArrayOutputStream`，验证命令行输出内容，并在 `finally` 中恢复原输出流。
2. **反射读取私有字段**：用 `Field.setAccessible(true)` 读取 `Game.currentRoom` 和 `Game.player`，验证状态变化而不破坏封装。
3. **内存数据库**：使用 `jdbc:sqlite::memory:`，保证数据库测试独立、可重复，不影响真实存档。
4. **随机逻辑重复验证**：对传送房间连续执行 50 次 `uponEntry()`，确认每次结果都落在目标房间集合内。

### 6.4 编译与运行

在项目根目录执行：

```powershell
javac -encoding UTF-8 -cp "lib/sqlite-jdbc-3.45.3.0.jar;lib/slf4j-api.jar" -d out src/cn/edu/whut/sept/zuul/*.java
```

运行测试：

```powershell
java -cp "out;lib/sqlite-jdbc-3.45.3.0.jar;lib/slf4j-api.jar" cn.edu.whut.sept.zuul.ZuulTest
```

### 6.5 运行结果

测试逐组输出 `PASS` 信息，最终结果如下：

```text
########## 测试结果 ##########
通过: 140 / 140
失败: 0
结论: 全部用例通过
```

运行数据库测试时会出现如下 SLF4J 提示：

```text
SLF4J(W): No SLF4J providers were found.
SLF4J(W): Defaulting to no-operation (NOP) logger implementation
SLF4J(W): See https://www.slf4j.org/codes.html#noProviders for further details.
```

该信息来自 `sqlite-jdbc` 的传递依赖 `slf4j-api`：项目只提供了日志 API，没有提供具体日志实现，因此 SLF4J 使用空实现。它只是警告，不影响 JDBC 连接和测试结果。

### 6.6 问题记录与结论

首次编译时出现 `The constructor Parser(Scanner) is undefined` 和 `The constructor GameDatabase(String) is undefined` 错误，原因是测试代码使用了带参数构造方法，但项目源码中尚未同步加入这两个重载。补入后编译和运行均正常。

结论：140 个断言全部通过，覆盖了已实现功能改进与扩充的正常路径、异常路径和边界条件。测试过程中没有改变原有功能行为，单机版 8 条基线命令、网络版、GUI 版和数据库功能均未受到影响。

### 6.7 本阶段 Git 记录

```bash
git add -A
git commit -m "test: 添加覆盖正常与异常路径的综合单元测试"
git push origin master
```

## 七.实验总结

### 7.1 整体完成情况

本实验以 `world-of-zuul` 样例工程为起点，按照 README 给出的任务路线，依次完成了工程结构分析、基线运行、源代码标注、设计缺陷重构、功能扩充和单元测试。整个过程坚持“先建立基线、再逐步修改、每步回归验证、及时提交版本”的做法，保证每次扩充都能追溯到明确的提交记录。

| README 任务 | 对应章节 | 完成情况 |
|---|---|---|
| 工程结构分析与 UML 建模 | 第一章 | 完成，梳理核心类职责与调用关系 |
| 编译运行并建立基线 | 第二章 | 完成，固定 8 条输入作为回归基线 |
| 源代码标注与 Javadoc | 第三章 | 完成，补充类注释、字段注释与方法注释 |
| 设计缺陷分析与重构 | 第四章 | 完成，用命令模式替换 `processCommand()` 的 if 分派 |
| 功能扩充 | 第五章 | 完成物品、回退、传送、背包、网络、GUI、数据库等扩充 |
| 编写并运行单元测试 | 第六章 | 完成，140 个断言全部通过 |

### 7.2 工程演进路线

1. **基线阶段**：用固定 8 条命令记录样例工程原始行为，为后续所有修改提供对照标准。
2. **规范阶段**：为源代码补充 Javadoc 与 `package-info.java`，使类、字段和方法的职责更加清晰。
3. **重构阶段**：引入 `CommandAction` 接口和命令注册表，把“命令词到行为”的映射从条件分支改为对象分派，新增命令不再需要修改 `Game` 的核心分派逻辑。
4. **扩充阶段**：在保持单机版行为稳定的前提下，逐步加入房间物品、`look`、`back`、随机传送房间、`Player` 背包、网络多人、Swing GUI 与 SQLite 持久化；网络版和 GUI 版作为独立交互外壳，复用同一套领域模型。
5. **验证阶段**：编写零依赖综合测试类，覆盖正常路径、异常路径与边界条件；所有测试通过后再统一提交。

### 7.3 关键技术与设计收获

- **命令模式**：用 `CommandAction` 接口和 `Map<String, CommandAction>` 注册表替代长 if 链，体现了开闭原则与单一职责原则。
- **继承与多态**：`TransportRoom` 继承 `Room` 并重写 `uponEntry()`，普通房间与特殊房间的进入逻辑由对象自身决定，避免出现 `instanceof` 类型判断。
- **面向对象建模**：把玩家状态从 `Game` 中分离到 `Player`，用 `Item` 统一描述物品，使领域模型更加接近真实概念。
- **网络与并发**：使用 C/S 架构、每客户端一个线程、`<<END>>` 协议边界和共享锁管理在线玩家与迷宫状态。
- **图形界面**：使用 Swing 构建客户端，并通过 `SwingUtilities.invokeLater` 在网络线程中安全更新界面。
- **持久化**：使用 SQLite + JDBC 保存玩家状态与用户设置，通过房间描述映射恢复 `Room` 对象。
- **测试技术**：使用输出捕获、反射读取私有字段和内存数据库，在没有测试框架的条件下完成较全面的自动化验证。

### 7.4 最终验证结果

| 验证项 | 结果 |
|---|---|
| 8 条基线命令回归 | 各阶段均与初始基线一致 |
| Javadoc 生成 | 无错误 |
| 命令模式重构回归 | 通过，外部行为未改变 |
| 物品与 `look` | 通过 |
| `back` 命令 | 通过 |
| 随机传送房间 | 通过 |
| `Player` 背包、负重与 `eat cookie` | 通过 |
| 网络多人、登录与 `who` | 通过 |
| Swing GUI 客户端 | 通过，运行截图已纳入报告 |
| SQLite 存档与设置读写 | 通过 |
| 综合单元测试 | `140 / 140` 通过，失败 `0` |

### 7.5 问题记录与后续改进

实验过程中遇到过基线输入字符不干净、`TransportRoom.java` 放置目录与包名不一致、GUI 截图未进入仓库、SQLite 缺少 `slf4j-api` 传递依赖、测试构造方法未同步等问题，均已逐一定位并解决。这些经历说明：Java 工程的包路径、依赖完整性、版本库内容和工作区状态都需要逐项核对，不能只看本地运行结果。

后续还可以在以下方向继续完善：

1. 将当前单步 `back` 扩展为栈式逐层回退，以更完整地覆盖 README 中“更高级的 back”设想。
2. 为网络版补充更明确的协议文档与异常断线处理。
3. 为数据库访问增加更完整的关闭资源与异常恢复机制。
4. 在引入构建工具后迁移到 JUnit，进一步自动化重复执行测试。

### 7.6 总结

通过本次实验，完成了从样例工程分析、基线建立、源码规范标注、设计重构、功能扩充到综合测试的完整开发流程。工程在功能上从单机文字冒险扩展为支持物品管理、玩家背包、随机传送、网络多人、图形界面和数据库持久化的综合系统；在结构上从集中式条件分派演进为基于接口的命令注册表与分层交互结构；在质量保障上通过固定基线和 140 个自动化断言验证所有改动。各阶段修改均已通过 Git 提交并推送，形成了可追溯的开发记录。

### 7.7 最终提交

```bash
git add REPORT.md
git commit -m "docs: 添加实验总结与整体回顾"
git push origin master
```






