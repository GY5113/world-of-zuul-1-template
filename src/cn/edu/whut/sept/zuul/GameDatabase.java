package cn.edu.whut.sept.zuul;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 游戏数据库访问层：基于 SQLite 持久化玩家状态与用户设置。
 * 数据库文件为项目根目录下的 zuul.db，首次运行时自动创建。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class GameDatabase
{
    /** 数据库连接 URL。SQLite 以本地文件作为数据库。 */
    private static final String URL = "jdbc:sqlite:zuul.db";
    /** 数据库连接，整个服务器生命周期内复用。 */
    private final Connection connection;

    
    /** 使用项目默认 SQLite 数据库创建数据库对象。 */
    public GameDatabase()
    {
        try {
            connection = DriverManager.getConnection(URL);
            createTables();
        }
        catch (SQLException e) {
            throw new RuntimeException("数据库初始化失败：" + e.getMessage(), e);
        }
    }

    /**
     * 使用指定 JDBC URL 创建数据库对象，供单元测试使用内存数据库。
     *
     * @param url JDBC 连接地址
     */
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


    /** 创建 players、player_items、settings 三张表（若不存在）。 */
    private void createTables() throws SQLException
    {
        Statement stmt = connection.createStatement();
        stmt.execute("CREATE TABLE IF NOT EXISTS players ("
                + "name TEXT PRIMARY KEY, "
                + "current_room TEXT NOT NULL, "
                + "max_weight INTEGER NOT NULL)");
        stmt.execute("CREATE TABLE IF NOT EXISTS player_items ("
                + "player_name TEXT NOT NULL, "
                + "item_name TEXT NOT NULL, "
                + "item_description TEXT, "
                + "item_weight INTEGER, "
                + "PRIMARY KEY (player_name, item_name))");
        stmt.execute("CREATE TABLE IF NOT EXISTS settings ("
                + "key TEXT PRIMARY KEY, value TEXT)");
        stmt.close();
    }

    /**
     * 保存玩家状态与背包：先覆盖基本信息，再删除旧物品后逐条写入。
     *
     * @param player 待保存的玩家
     */
    public void savePlayer(Player player)
    {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR REPLACE INTO players(name,current_room,max_weight) VALUES(?,?,?)");
            ps.setString(1, player.getName());
            ps.setString(2, player.getCurrentRoom().getShortDescription());
            ps.setInt(3, player.getMaxWeight());
            ps.executeUpdate();
            ps.close();

            ps = connection.prepareStatement("DELETE FROM player_items WHERE player_name=?");
            ps.setString(1, player.getName());
            ps.executeUpdate();
            ps.close();

            ps = connection.prepareStatement(
                    "INSERT INTO player_items(player_name,item_name,item_description,item_weight) VALUES(?,?,?,?)");
            for (Item item : player.getItems()) {
                ps.setString(1, player.getName());
                ps.setString(2, item.getName());
                ps.setString(3, item.getDescription());
                ps.setInt(4, item.getWeight());
                ps.executeUpdate();
            }
            ps.close();
        }
        catch (SQLException e) {
            System.err.println("保存玩家失败：" + e.getMessage());
        }
    }

    /**
     * 按姓名加载玩家状态；无存档返回 null。
     *
     * @param name      玩家姓名
     * @param startRoom 房间描述找不到时的默认房间
     * @param rooms     房间描述到房间对象的映射
     * @return 恢复后的玩家对象，或 null
     */
    public Player loadPlayer(String name, Room startRoom, Map<String, Room> rooms)
    {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT current_room,max_weight FROM players WHERE name=?");
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                ps.close();
                return null;
            }
            String roomDesc = rs.getString("current_room");
            int maxWeight = rs.getInt("max_weight");
            rs.close();
            ps.close();

            Room room = rooms.get(roomDesc);
            if (room == null) room = startRoom;
            Player player = new Player(name, room);
            // Player 构造时负重上限为 5，补差到存档值
            if (maxWeight > 5) {
                player.increaseMaxWeight(maxWeight - 5);
            }

            ps = connection.prepareStatement(
                    "SELECT item_name,item_description,item_weight FROM player_items WHERE player_name=?");
            ps.setString(1, name);
            rs = ps.executeQuery();
            while (rs.next()) {
                // 直接加入列表：存档本身已通过负重检查，无需再校验
                player.getItems().add(new Item(rs.getString("item_name"),
                        rs.getString("item_description"), rs.getInt("item_weight")));
            }
            rs.close();
            ps.close();
            return player;
        }
        catch (SQLException e) {
            System.err.println("加载玩家失败：" + e.getMessage());
            return null;
        }
    }

    /** @return 所有有存档的玩家姓名 */
    public List<String> listPlayers()
    {
        List<String> names = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT name FROM players ORDER BY name");
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
            rs.close();
            stmt.close();
        }
        catch (SQLException e) {
            System.err.println("查询存档失败：" + e.getMessage());
        }
        return names;
    }

    /** 保存一项用户设置。 */
    public void saveSetting(String key, String value)
    {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR REPLACE INTO settings(key,value) VALUES(?,?)");
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
            ps.close();
        }
        catch (SQLException e) {
            System.err.println("保存设置失败：" + e.getMessage());
        }
    }

    /** @return 指定设置的值；不存在返回 null */
    public String loadSetting(String key)
    {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT value FROM settings WHERE key=?");
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            String value = rs.next() ? rs.getString("value") : null;
            rs.close();
            ps.close();
            return value;
        }
        catch (SQLException e) {
            System.err.println("读取设置失败：" + e.getMessage());
            return null;
        }
    }

    /** @return 全部设置，形如 key=value 的行列表 */
    public List<String> listSettings()
    {
        List<String> result = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT key,value FROM settings ORDER BY key");
            while (rs.next()) {
                result.add(rs.getString("key") + "=" + rs.getString("value"));
            }
            rs.close();
            stmt.close();
        }
        catch (SQLException e) {
            System.err.println("查询设置失败：" + e.getMessage());
        }
        return result;
    }
}
