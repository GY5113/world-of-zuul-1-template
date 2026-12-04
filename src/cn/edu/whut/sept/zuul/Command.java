package cn.edu.whut.sept.zuul;

/**
 * 命令值对象：封装用户输入解析后得到的命令词与第二个词。
 * <p>
 * 命令词来自 {@link CommandWords} 中登记的合法命令；若输入无法识别，
 * 命令词为 {@code null}，此时 {@link #isUnknown()} 返回 {@code true}。
 * 第二个词是命令附带的参数，例如 {@code go east} 中的 {@code east}。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */

public class Command
{
    /** 命令词，例如 go、quit、help；无法识别时为 null。 */
    private String commandWord;
    /** 命令的第二个词（参数），不存在时为 null。 */
    private String secondWord;

     /**
     * 根据解析结果创建一个命令对象。
     *
     * @param firstWord  第一个词，即命令词；未识别的命令传入 null
     * @param secondWord 第二个词，即命令参数；没有参数时传入 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     *
     * @return 命令词；若命令无法识别则返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

     /**
     * 返回命令的第二个词。
     *
     * @return 第二个词；若没有第二个词则返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

     /**
     * 判断该命令是否无法识别。
     *
     * @return 若命令词为 null（即未登记的命令）返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
         // 命令词为 null 说明 Parser 未能匹配到合法命令
        return (commandWord == null);
    }

     /**
     * 判断命令是否带有第二个词（参数）。
     *
     * @return 若第二个词不为 null 返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        // 用 null 表示“没有第二个词”，而不是空字符串
        return (secondWord != null);
    }
}
