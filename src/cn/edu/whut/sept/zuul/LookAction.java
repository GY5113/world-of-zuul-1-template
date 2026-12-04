package cn.edu.whut.sept.zuul;

/**
 * look 命令的动作实现：打印当前房间信息及房间内所有物品。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class LookAction implements CommandAction
{
    /**
     * 执行 look 命令。
     *
     * @param game    当前游戏实例
     * @param command 待执行的命令，本命令不使用第二个词
     * @return 恒返回 false，look 不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showLook();
        return false;
    }
}
