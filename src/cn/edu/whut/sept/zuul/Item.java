package cn.edu.whut.sept.zuul;

/**
 * 表示一个可放置在房间中或由玩家携带的物件。
 * 每个物件具有名称、描述和重量三个属性，重量用于后续的负重限制。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class Item
{
    /** 物件名称，用于按名查找。 */
    private String name;
    /** 物件的文字描述。 */
    private String description;
    /** 物件重量。 */
    private int weight;

    /**
     * 创建一个物件。
     *
     * @param name        物件名称
     * @param description 物件描述
     * @param weight      物件重量
     */
    public Item(String name, String description, int weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /** @return 物件名称 */
    public String getName() { return name; }

    /** @return 物件描述 */
    public String getDescription() { return description; }

    /** @return 物件重量 */
    public int getWeight() { return weight; }

    /**
     * @return 形如 "map (weight: 1)" 的简短表示
     */
    @Override
    public String toString()
    {
        return name + " (weight: " + weight + ")";
    }
}
