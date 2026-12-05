package cn.edu.whut.sept.zuul;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * 服务端的客户端处理线程。
 * 负责玩家登录、命令解析与执行，并把结果写回客户端。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class ClientHandler implements Runnable
{
    /** 响应结束标记，客户端据此判断一次响应已发完。 */
    private static final String END = "<<END>>";
    private final Socket socket;
    private final ZuulServer server;
    private BufferedReader in;
    private PrintWriter out;
    private Player player;
    /** 每个玩家独立的回退历史栈。 */
    private final Deque<Room> history = new ArrayDeque<>();

    public ClientHandler(Socket socket, ZuulServer server)
    {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run()
    {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            // 登录：读取用户名，重名则自动加后缀
            send("Enter your name:");
            send(END);
            String rawName = in.readLine();
            if (rawName == null) return;
            String name = rawName.trim();
            if (name.isEmpty()) name = "Anonymous";
            synchronized (server.getLock()) {
                if (server.getPlayers().containsKey(name)) {
                    name = name + (int)(Math.random() * 1000);
                }
                // 先尝试从数据库恢复存档，没有则新建玩家
                player = server.getDatabase().loadPlayer(
                        name, server.getStartRoom(), server.getRoomsByDescription());
                if (player == null) {
                    player = new Player(name, server.getStartRoom());
                    send("新玩家已创建。");
                } else {
                    send("已从数据库恢复存档。");
                }
                server.getPlayers().put(name, player);

            }
            send("Welcome, " + name + "! Type 'help' for commands.");
            send(player.getCurrentRoom().getLongDescription());
            send(player.getItemList());

            send(END);

            // 命令循环
            String line;
            while ((line = in.readLine()) != null) {
                String result = handle(line.trim());
                send(result);
                send(END);
                if (result.equals("Goodbye!")) break;
            }
        }
        catch (IOException e) {
            System.out.println("Connection closed: " + e.getMessage());
        }
        finally {
            if (player != null) {
                synchronized (server.getLock()) {
                    // 退出时自动保存玩家状态到数据库
                    server.getDatabase().savePlayer(player);
                    server.getPlayers().remove(player.getName());
                }
            }

            try { socket.close(); } catch (IOException ignored) { }
            System.out.println("Client left: " + (player == null ? "?" : player.getName()));
        }
    }

    /** 向客户端发送一行文本。 */
    private void send(String s)
    {
        out.println(s);
    }

    /**
     * 解析并执行一条命令，返回要回写给客户端的结果文本。
     * 对共享状态的访问用服务器锁保护，避免并发冲突。
     */
    private String handle(String line)
    {
        if (line.isEmpty()) return "";
        String[] words = line.split("\\s+");
        String cmd = words[0];
        String arg = words.length > 1 ? words[1] : null;

        synchronized (server.getLock()) {
            switch (cmd) {
                case "help":
                    return "Commands: help, go <direction>, look, items, take <item>, drop [item], back, who, save, saved, set <key=value>, setting [key], quit";

                case "go":
                    if (arg == null) return "Go where?";
                    Room next = player.getCurrentRoom().getExit(arg);
                    if (next == null) return "There is no door!";
                    history.push(player.getCurrentRoom());
                    player.setCurrentRoom(next.uponEntry());
                    return player.getCurrentRoom().getLongDescription();
                case "look":
                    return player.getCurrentRoom().getLongDescription() + "\n"
                            + player.getCurrentRoom().getItemList();
                case "items":
                    return player.getCurrentRoom().getItemList() + "\n\n" + player.getItemList();
                case "take":
                    if (arg == null) return "Take what?";
                    Item item = player.getCurrentRoom().findItem(arg);
                    if (item == null) return "There is no " + arg + " here.";
                    if (!player.addItem(item)) return "You cannot carry that much weight.";
                    player.getCurrentRoom().removeItem(arg);
                    return "You took the " + arg + ".";
                case "drop":
                    if (arg == null) {
                        List<Item> dropped = player.removeAllItems();
                        if (dropped.isEmpty()) return "You are carrying nothing.";
                        for (Item it : dropped) player.getCurrentRoom().addItem(it);
                        return "You dropped all your items.";
                    }
                    Item it = player.removeItem(arg);
                    if (it == null) return "You are not carrying a " + arg + ".";
                    player.getCurrentRoom().addItem(it);
                    return "You dropped the " + arg + ".";
                case "back":
                    if (history.isEmpty()) return "You cannot go back.";
                    player.setCurrentRoom(history.pop());
                    return player.getCurrentRoom().getLongDescription();
                                case "save":
                    server.getDatabase().savePlayer(player);
                    return "Game state saved to database.";
                case "saved":
                    List<String> saved = server.getDatabase().listPlayers();
                    if (saved.isEmpty()) return "No saved players.";
                    StringBuilder sb3 = new StringBuilder("Saved players:");
                    for (String n : saved) sb3.append("\n  ").append(n);
                    return sb3.toString();
                case "set":
                    if (arg == null || !arg.contains("=")) return "Usage: set key=value";
                    String[] kv = arg.split("=", 2);
                    server.getDatabase().saveSetting(kv[0], kv[1]);
                    return "Setting saved: " + kv[0] + "=" + kv[1];
                case "setting":
                    if (arg == null) {
                        List<String> all = server.getDatabase().listSettings();
                        if (all.isEmpty()) return "No settings saved.";
                        StringBuilder sb4 = new StringBuilder("Settings:");
                        for (String s : all) sb4.append("\n  ").append(s);
                        return sb4.toString();
                    }
                    String v = server.getDatabase().loadSetting(arg);
                    return v == null ? "No such setting: " + arg : arg + "=" + v;

                case "who":
                    StringBuilder sb = new StringBuilder("Online players:");
                    for (String n : server.getPlayers().keySet()) {
                        sb.append("\n  ").append(n).append(" - ")
                          .append(server.getPlayers().get(n).getCurrentRoom().getShortDescription());
                    }
                    return sb.toString();
                case "quit":
                    return "Goodbye!";
                default:
                    return "I don't know what you mean...";
            }
        }
    }
}
