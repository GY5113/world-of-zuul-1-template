package cn.edu.whut.sept.zuul;

/**
 * help 命令的动作实现：打印游戏帮助信息。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class HelpAction implements CommandAction
{
    /**
     * 执行 help 命令，通过 Game 打印帮助信息。
     *
     * @param game    当前游戏实例
     * @param command 待执行的命令，本命令不使用第二个词
     * @return 恒返回 false，help 命令不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.printHelp();
        return false;
    }
}
