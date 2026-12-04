# 软件工程实训报告

>当前阶段：步骤一--样例工程结构分析与基线运行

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
