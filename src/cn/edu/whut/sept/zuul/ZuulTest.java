package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * World of Zuul 综合单元测试（零依赖，纯 Java main）。
 * 覆盖正常路径与异常路径：Command / CommandWords / Item / Room / Player /
 * Parser / TransportRoom / Game / GameDatabase。
 */
public class ZuulTest
{
    private static int passed = 0;
    private static int failed = 0;
    private static String currentGroup = "";

    // ---------- 断言工具 ----------
    static void group(String name)
    {
        currentGroup = name;
        System.out.println("\n=== " + name + " ===");
    }

    static void check(boolean cond, String msg)
    {
        if (cond) {
            passed++;
            System.out.println("  PASS: " + msg);
        }
        else {
            failed++;
            System.out.println("  FAIL: [" + currentGroup + "] " + msg);
        }
    }

    static void eq(Object expected, Object actual, String msg)
    {
        boolean ok = (expected == null) ? actual == null : expected.equals(actual);
        check(ok, msg + " (期望=" + expected + ", 实际=" + actual + ")");
    }

    static void isNull(Object o, String msg) { check(o == null, msg); }
    static void notNull(Object o, String msg) { check(o != null, msg); }
    static void isTrue(boolean b, String msg) { check(b, msg); }
    static void isFalse(boolean b, String msg) { check(!b, msg); }

    /** 捕获一段代码执行时的标准输出。 */
    static String capture(Runnable r)
    {
        PrintStream old = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));
            r.run();
        }
        finally {
            System.setOut(old);
        }
        return baos.toString(StandardCharsets.UTF_8);
    }

    /** 反射读取 Game 的私有字段。 */
    static Object field(Game game, String name) throws Exception
    {
        Field f = Game.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(game);
    }

    // ================= Command =================
    static void testCommand()
    {
        group("Command 命令值对象");
        Command c = new Command("go", "east");
        eq("go", c.getCommandWord(), "构造后命令词正确");
        eq("east", c.getSecondWord(), "构造后第二词正确");
        isFalse(c.isUnknown(), "合法命令 isUnknown=false");
        isTrue(c.hasSecondWord(), "有第二词 hasSecondWord=true");

        Command noArg = new Command("quit", null);
        isFalse(noArg.isUnknown(), "quit 是合法命令");
        isFalse(noArg.hasSecondWord(), "无第二词 hasSecondWord=false");
        isNull(noArg.getSecondWord(), "无第二词时 getSecondWord=null");

        Command unknown = new Command(null, "xyz");
        isTrue(unknown.isUnknown(), "命令词为 null 时 isUnknown=true");
        isTrue(unknown.hasSecondWord(), "未知命令仍可有第二词");

        Command empty = new Command(null, null);
        isTrue(empty.isUnknown(), "全空命令 isUnknown=true");
        isFalse(empty.hasSecondWord(), "全空命令 hasSecondWord=false");
    }

    // ================= CommandWords =================
    static void testCommandWords()
    {
        group("CommandWords 命令词表");
        CommandWords cw = new CommandWords();
        String[] valid = {"go", "quit", "help", "look", "back", "take", "drop", "items", "eat"};
        for (String v : valid) {
            isTrue(cw.isCommand(v), "合法命令 '" + v + "' 被识别");
        }
        isFalse(cw.isCommand("xyz"), "非法命令 'xyz' 不被识别");
        isFalse(cw.isCommand("GO"), "大小写敏感：GO 不被识别");
        isFalse(cw.isCommand(""), "空字符串不被识别");
        isFalse(cw.isCommand(null), "null 不被识别且无异常");
        String out = capture(cw::showAll);
        for (String v : valid) {
            isTrue(out.contains(v), "showAll 输出包含 '" + v + "'");
        }
    }

    // ================= Item =================
    static void testItem()
    {
        group("Item 物品");
        Item map = new Item("map", "a folded campus map", 1);
        eq("map", map.getName(), "getName 正确");
        eq("a folded campus map", map.getDescription(), "getDescription 正确");
        eq(1, map.getWeight(), "getWeight 正确");
        eq("map (weight: 1)", map.toString(), "toString 格式正确");

        Item cookie = new Item("cookie", "a magic cookie", 0);
        eq(0, cookie.getWeight(), "零重量物品（cookie）weight=0");
        Item heavy = new Item("laptop", "a heavy laptop", 6);
        eq(6, heavy.getWeight(), "大重量物品 weight=6");
    }

    // ================= Room =================
    static void testRoom()
    {
        group("Room 房间");
        Room r = new Room("outside the main entrance");
        eq("outside the main entrance", r.getShortDescription(), "getShortDescription 正确");
        isNull(r.getExit("north"), "新房间无出口：getExit 返回 null（异常路径）");

        Room theater = new Room("in a lecture theater");
        r.setExit("east", theater);
        eq(theater, r.getExit("east"), "setExit 后 getExit 返回目标房间");
        isNull(r.getExit("west"), "未设置的方向出口为 null");
        r.setExit("east", new Room("overwritten"));
        isFalse(r.getExit("east") == theater, "setExit 覆盖同名方向");

        String longDesc = r.getLongDescription();
        isTrue(longDesc.contains("You are outside the main entrance."), "长描述含房间说明");
        isTrue(longDesc.contains("Exits:"), "长描述含出口列表");
        isTrue(longDesc.contains("east"), "长描述含出口方向 east");

        eq(r, r.uponEntry(), "普通房间 uponEntry 返回自身");

        eq("There are no items here.", r.getItemList(), "空房间物品清单提示");
        eq(0, r.getTotalWeight(), "空房间总重量为 0");
        isNull(r.findItem("map"), "空房间 findItem 返回 null（异常路径）");
        isNull(r.removeItem("map"), "空房间 removeItem 返回 null（异常路径）");

        Item map = new Item("map", "campus map", 1);
        Item mug = new Item("mug", "coffee mug", 2);
        r.addItem(map);
        r.addItem(mug);
        eq(2, r.getItems().size(), "addItem 后物品数量为 2");
        eq(3, r.getTotalWeight(), "总重量累加正确 1+2=3");
        String list = r.getItemList();
        isTrue(list.contains("map") && list.contains("mug"), "物品清单含所有物品名");
        isTrue(list.contains("Total weight: 3"), "物品清单含总重量 3");

        eq(map, r.findItem("map"), "findItem 找到存在的物品");
        isNull(r.findItem("none"), "findItem 找不存在的物品返回 null（异常路径）");
        eq(map, r.removeItem("map"), "removeItem 返回被移除的物品");
        eq(1, r.getItems().size(), "removeItem 后数量减 1");
        isNull(r.removeItem("map"), "重复 removeItem 返回 null（异常路径）");
    }

    // ================= Player =================
    static void testPlayer()
    {
        group("Player 玩家与负重");
        Room room = new Room("outside");
        Player p = new Player("alice", room);
        eq("alice", p.getName(), "getName 正确");
        eq(room, p.getCurrentRoom(), "初始房间正确");
        eq(5, p.getMaxWeight(), "初始负重上限为 5");
        eq(0, p.getTotalWeight(), "空背包总重量为 0");
        eq(0, p.getItems().size(), "初始背包为空");

        Room lab = new Room("lab");
        p.setCurrentRoom(lab);
        eq(lab, p.getCurrentRoom(), "setCurrentRoom 生效");

        isTrue(p.addItem(new Item("map", "map", 4)), "拾取 4（<=5）成功");
        eq(4, p.getTotalWeight(), "背包总重量更新为 4");
        isFalse(p.addItem(new Item("mug", "mug", 2)), "再拾取 2 会超重被拒绝（异常路径）");
        eq(4, p.getTotalWeight(), "超重被拒后总重量不变");
        eq(1, p.getItems().size(), "超重被拒后物品数不变");

        Player p2 = new Player("bob", room);
        isTrue(p2.addItem(new Item("exact", "exact 5", 5)), "重量恰好等于上限 5 可拾取（边界）");
        isTrue(p2.addItem(new Item("zero", "zero", 0)), "零重量物品可拾取");

        Player p3 = new Player("carol", room);
        p3.increaseMaxWeight(5);
        eq(10, p3.getMaxWeight(), "提升上限后为 10");
        isTrue(p3.addItem(new Item("laptop", "laptop", 6)), "提升上限后可拾取 6");
        p3.increaseMaxWeight(-3);
        eq(7, p3.getMaxWeight(), "负数调整上限为 7（边界）");

        isNull(p2.removeItem("none"), "removeItem 不存在返回 null（异常路径）");
        eq("exact", p2.removeItem("exact").getName(), "removeItem 存在时返回该物品");
        List<Item> all = p2.removeAllItems();
        eq(1, all.size(), "removeAllItems 返回剩余全部 1 件");
        eq(0, p2.getItems().size(), "removeAllItems 后背包清空");
        eq(0, p2.removeAllItems().size(), "空背包 removeAllItems 返回空列表（异常路径）");

        String emptyList = new Player("c", room).getItemList();
        eq("You are carrying nothing.", emptyList, "空背包清单提示");
        String full = new Player("d", room) {{ addItem(new Item("key", "key", 1)); }}.getItemList();
        isTrue(full.contains("key") && full.contains("1 / 5"), "背包清单含物品与 当前/上限");
    }

    // ================= Parser =================
    static void testParser()
    {
        group("Parser 解析器");
        Parser p1 = new Parser(new Scanner("go east\n"));
        Command c1 = p1.getCommand();
        eq("go", c1.getCommandWord(), "解析 'go east' 命令词");
        eq("east", c1.getSecondWord(), "解析 'go east' 第二词");

        Parser p2 = new Parser(new Scanner("quit\n"));
        Command c2 = p2.getCommand();
        eq("quit", c2.getCommandWord(), "解析单词命令 quit");
        isFalse(c2.hasSecondWord(), "quit 无第二词");

        Parser p3 = new Parser(new Scanner("xyz east\n"));
        Command c3 = p3.getCommand();
        isTrue(c3.isUnknown(), "未知命令解析为 unknown（异常路径）");

        Parser p4 = new Parser(new Scanner("\n"));
        Command c4 = p4.getCommand();
        isTrue(c4.isUnknown(), "空行解析为 unknown（异常路径）");
        isFalse(c4.hasSecondWord(), "空行无第二词");

        Parser p5 = new Parser(new Scanner("go east now west\n"));
        Command c5 = p5.getCommand();
        eq("east", c5.getSecondWord(), "多词输入只取前两个词");

        Parser p6 = new Parser(new Scanner("GO east\n"));
        isTrue(p6.getCommand().isUnknown(), "大小写不符解析为 unknown（异常路径）");
    }

    // ================= TransportRoom =================
    static void testTransportRoom()
    {
        group("TransportRoom 传送房间");
        Room a = new Room("a");
        Room b = new Room("b");
        Room c = new Room("c");
        TransportRoom t = new TransportRoom("portal", new Room[]{a, b, c});
        eq("portal", t.getShortDescription(), "传送房间继承描述");
        boolean allInSet = true;
        for (int i = 0; i < 50; i++) {
            final Room[] holder = new Room[1];
            capture(() -> holder[0] = t.uponEntry());
            Room dest = holder[0];
            if (dest != a && dest != b && dest != c) allInSet = false;
        }
        isTrue(allInSet, "多次 uponEntry 结果都在目标集合内");

        TransportRoom single = new TransportRoom("one", new Room[]{a});
        final Room[] one = new Room[1];
        capture(() -> one[0] = single.uponEntry());
        eq(a, one[0], "单目标传送房间总是返回该目标（边界）");
    }

    // ================= Game =================
    static void testGame() throws Exception
    {
        group("Game 命令处理");
        Game g = new Game();

        isTrue(g.quit(new Command("quit", null)), "quit 无参数返回 true（正常退出）");
        String quitOut = capture(() -> isFalse(g.quit(new Command("quit", "now")), "quit 带参数返回 false（异常路径）"));
        isTrue(quitOut.contains("Quit what?"), "quit 带参数输出 Quit what?");

        String goNoArg = capture(() -> g.goRoom(new Command("go", null)));
        isTrue(goNoArg.contains("Go where?"), "go 无参数输出 Go where?（异常路径）");

        String goBad = capture(() -> g.goRoom(new Command("go", "north")));
        isTrue(goBad.contains("There is no door!"), "go 无门方向输出 There is no door!（异常路径）");

        capture(() -> g.goRoom(new Command("go", "east")));
        Room afterEast = (Room) field(g, "currentRoom");
        isTrue(afterEast.getShortDescription().contains("lecture theater"), "go east 后进入 theater");
        Player gp = (Player) field(g, "player");
        eq(afterEast, gp.getCurrentRoom(), "go 后玩家房间同步");

        String backOut = capture(g::goBack);
        Room afterBack = (Room) field(g, "currentRoom");
        isTrue(afterBack.getShortDescription().contains("outside"), "back 后回到起点房间");
        isTrue(backOut.contains("outside"), "back 输出新房间描述");
        String backAgain = capture(g::goBack);
        isTrue(backAgain.contains("You cannot go back."), "无历史时 back 输出提示（异常路径）");

        String takeNoArg = capture(() -> g.take(new Command("take", null)));
        isTrue(takeNoArg.contains("Take what?"), "take 无参数输出 Take what?（异常路径）");
        String takeNone = capture(() -> g.take(new Command("take", "none")));
        isTrue(takeNone.contains("There is no none here."), "take 不存在物品输出提示（异常路径）");
        String takeOk = capture(() -> g.take(new Command("take", "map")));
        isTrue(takeOk.contains("You took the map."), "take 存在物品成功");
        isTrue(gp.getItems().stream().anyMatch(i -> i.getName().equals("map")), "take 后玩家背包含 map");

        // 超重：lab 房间 laptop 重 6，此时背包已有 map(1)，总重 7 > 5
        capture(() -> g.goRoom(new Command("go", "south"))); // outside -> lab
        String overweight = capture(() -> g.take(new Command("take", "laptop")));
        isTrue(overweight.contains("You cannot carry that much weight."), "take 超重输出提示（异常路径）");

        String dropNone = capture(() -> g.drop(new Command("drop", "ghost")));
        isTrue(dropNone.contains("You are not carrying a ghost."), "drop 不在背包的物品输出提示（异常路径）");
        String dropOne = capture(() -> g.drop(new Command("drop", "map")));
        isTrue(dropOne.contains("You dropped the map."), "drop 指定物品成功");
        String dropAll = capture(() -> g.drop(new Command("drop", null)));
        isTrue(dropAll.contains("You dropped all your items.") || dropAll.contains("You are carrying nothing."), "drop 无参数分支正常");

        String eatNoArg = capture(() -> g.eat(new Command("eat", null)));
        isTrue(eatNoArg.contains("Eat what?"), "eat 无参数输出 Eat what?（异常路径）");
        String eatWrong = capture(() -> g.eat(new Command("eat", "apple")));
        isTrue(eatWrong.contains("Eat what?"), "eat 非 cookie 输出 Eat what?（异常路径）");
        String eatNone = capture(() -> g.eat(new Command("eat", "cookie")));
        isTrue(eatNone.contains("You have no cookie to eat."), "无饼干时 eat 输出提示（异常路径）");
        gp.addItem(new Item("cookie", "a magic cookie", 0));
        int before = gp.getMaxWeight();
        String eatOk = capture(() -> g.eat(new Command("eat", "cookie")));
        isTrue(eatOk.contains("You ate the magic cookie!"), "吃饼干成功输出提示");
        eq(before + 5, gp.getMaxWeight(), "吃饼干后上限 +5");

        isTrue(capture(g::showLook).contains("You are"), "showLook 输出房间信息");
        isTrue(capture(g::showItems).contains("You are carrying"), "showItems 输出背包信息");
        isTrue(capture(g::printHelp).contains("Your command words are:"), "printHelp 输出命令列表");
    }

    // ================= GameDatabase =================
    static void testGameDatabase()
    {
        group("GameDatabase 数据库 CRUD");
        GameDatabase db = new GameDatabase("jdbc:sqlite::memory:");
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Map<String, Room> rooms = new HashMap<>();
        rooms.put(outside.getShortDescription(), outside);
        rooms.put(theater.getShortDescription(), theater);

        isNull(db.loadPlayer("nobody", outside, rooms), "加载不存在玩家返回 null（异常路径）");
        eq(0, db.listPlayers().size(), "初始玩家列表为空");

        Player p = new Player("alice", theater);
        p.increaseMaxWeight(5); // 10
        p.addItem(new Item("map", "a folded campus map", 1));
        p.addItem(new Item("ticket", "a lecture ticket", 1));
        db.savePlayer(p);

        Player loaded = db.loadPlayer("alice", outside, rooms);
        notNull(loaded, "保存后可加载玩家");
        eq("alice", loaded.getName(), "加载玩家姓名正确");
        eq(theater, loaded.getCurrentRoom(), "加载玩家房间正确");
        eq(10, loaded.getMaxWeight(), "加载玩家负重上限正确（>5 恢复路径）");
        eq(2, loaded.getItems().size(), "加载玩家背包物品数正确");
        isTrue(loaded.getItems().stream().anyMatch(i -> i.getName().equals("map")), "加载背包含 map");
        isTrue(db.listPlayers().contains("alice"), "玩家列表含 alice");

        // 覆盖保存：先删后插，物品数不累积
        Player p2 = new Player("alice", outside);
        p2.addItem(new Item("key", "an office key", 1));
        db.savePlayer(p2);
        Player reloaded = db.loadPlayer("alice", outside, rooms);
        eq(1, reloaded.getItems().size(), "覆盖保存后物品数不累积");
        eq(5, reloaded.getMaxWeight(), "覆盖保存后上限更新为 5");

        // 房间描述找不到时回退起点
        Player inUnknown = new Player("ghost", new Room("unknown-place"));
        db.savePlayer(inUnknown);
        Player fallback = db.loadPlayer("ghost", outside, rooms);
        eq(outside, fallback.getCurrentRoom(), "房间找不到时回退 startRoom（异常路径）");

        // 设置 CRUD
        isNull(db.loadSetting("missing"), "加载不存在设置返回 null（异常路径）");
        eq(0, db.listSettings().size(), "初始设置为空");
        db.saveSetting("theme", "dark");
        eq("dark", db.loadSetting("theme"), "保存并加载设置");
        db.saveSetting("theme", "light");
        eq("light", db.loadSetting("theme"), "覆盖设置生效");
        db.saveSetting("lang", "zh");
        eq(2, db.listSettings().size(), "设置列表包含 2 项");
        isTrue(db.listSettings().contains("theme=light") && db.listSettings().contains("lang=zh"), "设置列表格式正确");
    }

    // ================= 入口 =================
    public static void main(String[] args) throws Exception
    {
        System.out.println("########## World of Zuul 综合单元测试 ##########");
        testCommand();
        testCommandWords();
        testItem();
        testRoom();
        testPlayer();
        testParser();
        testTransportRoom();
        testGame();
        testGameDatabase();
        System.out.println("\n########## 测试结果 ##########");
        System.out.println("通过: " + passed + " / " + (passed + failed));
        System.out.println("失败: " + failed);
        if (failed > 0) {
            System.out.println("结论: 存在失败用例");
            System.exit(1);
        }
        else {
            System.out.println("结论: 全部用例通过");
        }
    }
}
