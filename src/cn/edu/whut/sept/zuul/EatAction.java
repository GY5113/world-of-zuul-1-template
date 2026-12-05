package cn.edu.whut.sept.zuul;

/**
 * eat 命令的动作实现：吃掉魔法饼干提升负重能力。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class EatAction implements CommandAction
{
    @Override
    public boolean execute(Game game, Command command)
    {
        game.eat(command);
        return false;
    }
}
