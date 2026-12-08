package cn.edu.whut.sept.zuul;

/**
 * 保存“World-of-Zuul”游戏中所有合法命令词的枚举表.
 * 用于在解析用户输入时识别命令词是否有效，并向用户展示所有可用命令.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords
{
    // 保存所有合法命令词的常量数组
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 构造并初始化命令词对象.
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 检查给定的字符串是否为游戏中的合法命令词.
     * @param aString 待检查的字符串.
     * @return 如果是合法命令词则返回true，否则返回false.
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        // 遍历结束仍未找到匹配项，说明不是合法命令
        return false;
    }

    /**
     * 将所有合法的命令词打印输出到标准输出流.
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
