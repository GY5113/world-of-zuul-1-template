package cn.edu.whut.sept.zuul;

/**
 * 合法命令集合，负责命令词的登记、校验与展示。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords
{
    /** 游戏当前支持的命令词列表。 */
    private static final String[] validCommands = {
        "go", "quit", "help", "look", "back", "take", "drop", "items", "eat"

    };

    public CommandWords()
    {
        // nothing to do at the moment...
    }

    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
