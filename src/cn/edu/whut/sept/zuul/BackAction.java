package cn.edu.whut.sept.zuul;

/**
 * back 命令的动作实现：把玩家带回上一个房间。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class BackAction implements CommandAction
{
    /**
     * 执行 back 命令。
     *
     * @param game    当前游戏实例
     * @param command 待执行的命令，本命令不使用第二个词
     * @return 恒返回 false，back 命令不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goBack();
        return false;
    }
}
