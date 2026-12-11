package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 该类是“World-of-Zuul”游戏的命令注册表.
 * 使用 Map 维护合法命令词与对应 CommandHandler 实现类的映射关系，
 * 替代了原有的静态字符串数组，支持在运行时灵活注册与扩展新命令.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.1
 */
public class CommandWords
{
    // 保存命令词与对应命令处理器的映射表（使用 LinkedHashMap 保持注册顺序）
    private final Map<String, CommandHandler> commands;

    /**
     * 构造并初始化空的命令注册表.
     */
    public CommandWords()
    {
        this.commands = new LinkedHashMap<>();
    }

    /**
     * 向注册表中注册一条新命令及其对应的处理器.
     * @param word 命令词（如 "go"、"help"、"quit"）.
     * @param handler 该命令对应的处理器实现.
     */
    public void registerCommand(String word, CommandHandler handler)
    {
        if (word != null && !word.isEmpty() && handler != null) {
            commands.put(word, handler);
        }
    }

    /**
     * 检查给定的字符串是否为已注册的合法命令词.
     * @param aString 待检查的字符串.
     * @return 如果是合法命令词则返回 true，否则返回 false.
     */
    public boolean isCommand(String aString)
    {
        return aString != null && commands.containsKey(aString);
    }

    /**
     * 根据命令词获取对应的命令处理器实例.
     * @param commandWord 命令词字符串.
     * @return 对应的 CommandHandler 对象；若未注册则返回 null.
     */
    public CommandHandler getCommandHandler(String commandWord)
    {
        if (commandWord == null) {
            return null;
        }
        return commands.get(commandWord);
    }

    /**
     * 获取所有已注册合法命令词拼接而成的展示字符串（解耦控制台输出，便于测试复用）.
     * @return 以空格分隔的所有合法命令词字符串.
     */
    public String getCommandList()
    {
        return String.join("  ", commands.keySet());
    }

    /**
     * 将所有合法的命令词打印输出到标准输出流（终端）.
     */
    public void showAll()
    {
        System.out.println(getCommandList());
    }
}
