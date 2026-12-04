package cn.edu.whut.sept.zuul;

/**
 * go 命令的动作实现：尝试把玩家移动到指定方向的房间。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class GoAction implements CommandAction
{
    /**
     * 执行 go 命令，委托 Game 完成房间移动。
     *
     * @param game    当前游戏实例
     * @param command 携带方向参数的命令
     * @return 恒返回 false，go 命令不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goRoom(command);
        return false;
    }
}
