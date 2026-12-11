package cn.edu.whut.sept.zuul;

/**
 * 该类用于封装用户输入的游戏指令信息.
 * 一条指令目前由两个字符串组成：commandWord和secondWord.
 * <p>
 * 在创建该类实例前，命令词的有效性已经过检查；如果用户输入了无效命令，
 * 则命令词会被设为null；如果命令只包含一个词，则第二个词为null.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Command
{
    private final String commandWord;
    private final String secondWord;

    /**
     * 创建一个命令对象，需提供第一个词和第二个词（其中一个或两个均可为null）.
     * @param firstWord 命令的第一个词；若命令不被游戏识别则为null.
     * @param secondWord 命令的第二个词（参数）；若无第二个词则为null.
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回该命令的命令词.
     * 如果该命令未被识别，则返回null.
     * @return 命令词字符串，未知命令时返回null.
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回该命令的第二个词.
     * 如果命令中没有第二个词，则返回null.
     * @return 命令的第二个词，不存在时返回null.
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否为未知命令.
     * @return 如果命令无法识别则返回true，否则返回false.
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断该命令是否包含第二个词.
     * @return 如果包含第二个词则返回true，否则返回false.
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
