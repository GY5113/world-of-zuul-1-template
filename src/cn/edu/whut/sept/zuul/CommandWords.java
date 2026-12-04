package cn.edu.whut.sept.zuul;

/**
 * 合法命令集合，负责命令词的登记、校验与展示。
 * <p>
 * 当前版本用静态字符串数组保存命令；新增命令时需要在此数组中添加字符串，
 * 同时还要在 Game 的命令分派逻辑中增加对应分支，这是后续重构要解决的改进点。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords
{
     /** 游戏当前支持的命令词列表。 */
    private static final String[] validCommands = {
            "go", "quit", "help", "look"
    };

     /**
     * 构造命令词表。当前无需初始化额外状态。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定字符串是否为已登记的命令。
     *
     * @param aString 待校验的字符串，可以为 null
     * @return 若字符串与列表中的某个命令完全相同则返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
             // 使用 equals 做精确匹配，因此大小写、全角字符都会导致不匹配
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

     /**
     * 在标准输出上打印所有合法命令，命令之间用两个空格分隔。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
