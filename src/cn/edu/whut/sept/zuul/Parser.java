package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 命令解析器：从标准输入读取一行文字，拆分后转换为 {@link Command} 对象。
 * <p>
 * 解析器只取一行中的前两个词：第一个作为命令词，第二个作为命令参数。
 * 命令词是否合法由 {@link CommandWords} 判定；不合法时返回未知命令。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser
{
    /** 命令词表，用于校验第一个词是否为合法命令。 */
    private CommandWords commands;
     /** 从标准输入读取用户命令的扫描器。 */
    private Scanner reader;

    /**
     * 创建一个从标准输入读取命令的解析器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }
        /**
     * 创建使用指定输入源的解析器，供单元测试注入模拟输入。
     *
     * @param reader 指定的输入扫描器
     */
    public Parser(Scanner reader)
    {
        commands = new CommandWords();
        this.reader = reader;
    }


     /**
     * 读取并解析用户输入的一行命令。
     * <p>
     * 输入行按空白拆词，最多取前两个词。若第一个词是合法命令，
     * 返回包含该命令的对象；否则返回命令词为 null 的未知命令。
     * </p>
     *
     * @return 解析得到的 Command 对象，调用方可用 isUnknown() 判断是否合法
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;
 
         // 打印提示符，然后阻塞等待用户输入一行
        System.out.print("> ");

        inputLine = reader.nextLine();

         // 按空白拆词；只关心前两个词，其余词被忽略
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 只有第一个词登记在命令表中才构造有效命令
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
             // 用 null 作为命令词，标记这是一个无法识别的命令
            return new Command(null, word2);
        }
    }

     /**
     * 通过命令词表打印所有可用命令，供 help 命令调用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
