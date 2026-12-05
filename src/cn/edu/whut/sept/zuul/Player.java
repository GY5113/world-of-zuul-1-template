package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示游戏中的玩家。
 * 玩家保存姓名、当前所在房间、随身携带的物品以及负重上限。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class Player
{
    /** 玩家姓名。 */
    private String name;
    /** 玩家当前所在的房间。 */
    private Room currentRoom;
    /** 玩家随身携带的物品。 */
    private List<Item> items;
    /** 玩家可携带的最大重量。 */
    private int maxWeight;

    /**
     * 创建玩家。
     *
     * @param name        玩家姓名
     * @param currentRoom 玩家初始所在的房间
     */
    public Player(String name, Room currentRoom)
    {
        this.name = name;
        this.currentRoom = currentRoom;
        items = new ArrayList<>();
        maxWeight = 5;
    }

    /** @return 玩家姓名 */
    public String getName() { return name; }

    /** @return 玩家当前所在的房间 */
    public Room getCurrentRoom() { return currentRoom; }

    /**
     * 设置玩家当前所在的房间。
     *
     * @param currentRoom 新的房间
     */
    public void setCurrentRoom(Room currentRoom) { this.currentRoom = currentRoom; }

    /** @return 负重上限 */
    public int getMaxWeight() { return maxWeight; }

    /** @return 玩家携带的所有物品 */
    public List<Item> getItems() { return items; }

    /**
     * 计算当前携带物品的总重量。
     *
     * @return 总重量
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
     * 尝试把物品放入背包。若超过负重上限则拒绝。
     *
     * @param item 待拾取的物品
     * @return 成功返回 true，超重返回 false
     */
    public boolean addItem(Item item)
    {
        if(getTotalWeight() + item.getWeight() > maxWeight) {
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * 按名称移除一件物品。
     *
     * @param name 物品名称
     * @return 被移除的物品；若不存在返回 null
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

    /** @return 移除并返还全部携带的物品 */
    public List<Item> removeAllItems()
    {
        List<Item> removed = new ArrayList<>(items);
        items.clear();
        return removed;
    }

    /**
     * 提升负重上限。
     *
     * @param amount 增加量
     */
    public void increaseMaxWeight(int amount)
    {
        maxWeight += amount;
    }

    /**
     * 生成背包清单。
     *
     * @return 背包清单字符串
     */
    public String getItemList()
    {
        if(items.isEmpty()) {
            return "You are carrying nothing.";
        }
        StringBuilder sb = new StringBuilder("You are carrying:");
        for(Item item : items) {
            sb.append("\n  ").append(item.getName())
              .append(" - ").append(item.getDescription())
              .append(" (weight: ").append(item.getWeight()).append(")");
        }
        sb.append("\nTotal weight: ").append(getTotalWeight())
          .append(" / ").append(maxWeight);
        return sb.toString();
    }
}
