package cn.edu.whut.sept.zuul;

/**
 * quit 命令的动作实现：请求结束游戏。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class QuitAction implements CommandAction
{
    /**
     * 执行 quit 命令，由 Game 判定是否真的退出。
     *
     * @param game    当前游戏实例
     * @param command 可能带有第二个词的命令
     * @return 若游戏应结束则返回 true，否则返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        return game.quit(command);
    }
}
