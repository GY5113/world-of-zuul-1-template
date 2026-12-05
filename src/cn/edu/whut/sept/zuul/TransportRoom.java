package cn.edu.whut.sept.zuul;

import java.util.Random;

/**
 * 传送房间：玩家进入后会被随机传送到其他房间。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class TransportRoom extends Room
{
    /** 可能被传送到的目标房间。 */
    private Room[] destinations;
    /** 随机数发生器。 */
    private Random random;

    /**
     * 创建一个传送房间。
     *
     * @param description  房间描述
     * @param destinations 可能被传送到的房间数组（不含自身）
     */
    public TransportRoom(String description, Room[] destinations)
    {
        super(description);
        this.destinations = destinations;
        random = new Random();
    }

    /**
     * 玩家进入本房间时，随机跳转到某个目标房间。
     *
     * @return 随机选中的房间
     */
    @Override
    public Room uponEntry()
    {
        System.out.println("A strange force sweeps you away!");
        return destinations[random.nextInt(destinations.length)];
    }
}
