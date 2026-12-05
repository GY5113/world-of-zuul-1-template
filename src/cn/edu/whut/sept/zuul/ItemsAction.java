package cn.edu.whut.sept.zuul;

/**
 * items 命令的动作实现：打印房间与玩家的物品清单。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class ItemsAction implements CommandAction
{
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showItems();
        return false;
    }
}
