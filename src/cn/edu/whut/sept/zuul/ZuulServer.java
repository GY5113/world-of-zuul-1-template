package cn.edu.whut.sept.zuul;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

/**
 * 网络多人版服务器。
 * 监听固定端口，接受客户端连接，为每个客户端启动一个 ClientHandler 线程。
 * 所有客户端共享同一个迷宫，但各自拥有独立的 Player 对象。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class ZuulServer
{
    /** 服务器监听端口。 */
    public static final int PORT = 12345;
    /** 在线玩家表：用户名 → 玩家对象。 */
    private final Map<String, Player> players = new HashMap<>();
    /** 共享迷宫的起点房间。 */
    private Room startRoom;
    /** 保护共享状态的锁。 */
    private final Object lock = new Object();

    /** 数据库访问层，保存玩家状态与用户设置。 */
    private GameDatabase database;
    /** 房间描述到房间对象的映射，用于从数据库恢复玩家所在房间。 */
    private final Map<String, Room> roomsByDescription = new HashMap<>();

    public ZuulServer()
    {
        createRooms();
        database = new GameDatabase();

    }

    /**
     * 创建共享迷宫及各房间物品（与单机版布局一致）。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        outside.addItem(new Item("map", "a folded campus map", 1));
        theater.addItem(new Item("ticket", "a lecture ticket", 1));
        pub.addItem(new Item("mug", "a coffee mug", 2));
        lab.addItem(new Item("laptop", "a heavy laptop", 6));
        office.addItem(new Item("key", "an office key", 1));

        startRoom = outside;
        // 建立描述到房间的索引，供数据库恢复玩家位置使用
        roomsByDescription.put(outside.getShortDescription(), outside);
        roomsByDescription.put(theater.getShortDescription(), theater);
        roomsByDescription.put(pub.getShortDescription(), pub);
        roomsByDescription.put(lab.getShortDescription(), lab);
        roomsByDescription.put(office.getShortDescription(), office);

    }

    public Object getLock() { return lock; }
    public Room getStartRoom() { return startRoom; }
    public Map<String, Player> getPlayers() { return players; }
  
    public GameDatabase getDatabase() { return database; }
    public Map<String, Room> getRoomsByDescription() { return roomsByDescription; }


    public static void main(String[] args)
    {
        ZuulServer server = new ZuulServer();
        System.out.println("Zuul server started on port " + PORT);
        try (ServerSocket listener = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = listener.accept();
                System.out.println("Client connected: " + socket.getInetAddress());
                new Thread(new ClientHandler(socket, server)).start();
            }
        }
        catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}
