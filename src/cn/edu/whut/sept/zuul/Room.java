package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * 表示迷宫中的一个房间。
 * <p>
 * 房间保存一段文字描述，以及“方向 → 相邻房间”的出口映射。
 * 玩家通过 {@link #getExit(String)} 查询某个方向的出口，
 * 由 Game 据此决定是否移动当前房间。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Room
{
    /** 房间的简短描述，例如 "in a lecture theater"。 */
    private String description;
    /** 方向名称到相邻房间的映射；没有门的方向不在表中。 */
    private HashMap<String, Room> exits;
    /** 房间内的物件列表。 */
    private List<Item> items;

    /**
     * 创建一个没有任何出口的房间。
     *
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 设置某个方向的出口，连接到相邻房间。
     *
     * @param direction 出口方向名称，例如 east、west
     * @param neighbor  该方向连通的房间对象
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 房间描述字符串
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回房间的完整描述，包含房间说明和所有出口方向。
     *
     * @return 形如 "You are ... .\nExits: ..." 的多行字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成出口方向的列表字符串。
     *
     * @return 以 "Exits:" 开头、后接各方向名称的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        // HashMap 的迭代顺序不保证稳定，输出顺序可能随实现变化
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询指定方向的出口房间。
     *
     * @param direction 出口方向名称
     * @return 该方向连通的房间；若该方向没有出口则返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 玩家进入本房间后实际停留的房间。
     * 普通房间返回自身；传送房间重写此方法随机跳转到其他房间。
     *
     * @return 玩家最终停留的房间
     */
    public Room uponEntry()
    {
        return this;
    }

    /**
     * 向房间中添加一个物件。
     *
     * @param item 待添加的物件
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * @return 房间内所有物件的列表
     */
    public List<Item> getItems()
    {
        return items;
    }

    /**
     * 生成房间内所有物件的清单字符串。
     *
     * @return 物件清单字符串
     */
    public String getItemList()
    {
        if(items.isEmpty()) {
            return "There are no items here.";
        }
        StringBuilder sb = new StringBuilder("Items here:");
        for(Item item : items) {
            sb.append("\n  ").append(item.getName())
              .append(" - ").append(item.getDescription())
              .append(" (weight: ").append(item.getWeight()).append(")");
        }
        sb.append("\nTotal weight: ").append(getTotalWeight());
        return sb.toString();
    }

    /**
     * @return 房间内所有物件的重量之和
     */
    public int getTotalWeight()
    {
        int total = 0;
        for(Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 按名称查找房间内的物品。
     *
     * @param name 物品名称
     * @return 找到的物品；不存在返回 null
     */
    public Item findItem(String name)
    {
        for(Item item : items) {
            if(item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从房间移除一件物品。
     *
     * @param name 物品名称
     * @return 被移除的物品；不存在返回 null
     */
    public Item removeItem(String name)
    {
        for(int i = 0; i < items.size(); i++) {
            if(items.get(i).getName().equals(name)) {
                return items.remove(i);
            }
        }
        return null;
    }

}


