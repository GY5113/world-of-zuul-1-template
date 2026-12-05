package cn.edu.whut.sept.zuul;

/**
 * drop 命令的动作实现：丢弃身上的某件或全部物品。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class DropAction implements CommandAction
{
    @Override
    public boolean execute(Game game, Command command)
    {
        game.drop(command);
        return false;
    }
}
