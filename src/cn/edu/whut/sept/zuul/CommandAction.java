package cn.edu.whut.sept.zuul;

/**
 * 命令动作接口：把一条命令的处理逻辑封装为独立对象。
 * <p>
 * 引入该接口后，Game 不再需要用 if/else 判断命令词，
 * 而是通过注册表把命令词映射到对应的动作对象。
 * 新增命令时只需实现本接口并在 Game 中注册，符合开闭原则。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public interface CommandAction
{
    /**
     * 执行该命令对应的动作。
     *
     * @param game    当前游戏实例，提供房间、解析器等上下文
     * @param command 待执行的命令，携带命令词和参数
     * @return 若该命令要求结束游戏则返回 true，否则返回 false
     */
    boolean execute(Game game, Command command);
}
