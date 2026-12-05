package cn.edu.whut.sept.zuul;

/**
 * take 命令的动作实现：拾取当前房间内的指定物品。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class TakeAction implements CommandAction
{
    @Override
    public boolean execute(Game game, Command command)
    {
        game.take(command);
        return false;
    }
}
