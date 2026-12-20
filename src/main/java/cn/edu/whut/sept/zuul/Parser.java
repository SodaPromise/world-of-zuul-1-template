package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.util.Scanner;

/**
 * 该类是“World-of-Zuul”应用程序的命令解析器.
 * 解析器从输入流读取用户输入的一行文本，尝试将其拆分为最多两个单词，
 * 并借助 CommandWords 校验第一个词是否为合法命令词后封装为 Command 对象返回.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.1
 */
public class Parser
{
    private final CommandWords commands;  // 共享的命令注册表
    private final Scanner reader;         // 命令输入流读取器

    /**
     * 使用指定的命令注册表和标准输入流创建一个解析器实例.
     * @param commands 游戏使用的命令注册表.
     */
    public Parser(CommandWords commands)
    {
        this(commands, System.in);
    }

    /**
     * 使用指定的命令注册表和自定义输入流创建一个解析器实例（便于单元测试注入模拟输入）.
     * @param commands 游戏使用的命令注册表.
     * @param inputStream 读取命令的输入流.
     */
    public Parser(CommandWords commands, InputStream inputStream)
    {
        this.commands = commands;
        this.reader = new Scanner(inputStream);
    }

    /**
     * 从输入流读取用户的下一条输入，并将其解析为对应的 Command 对象.
     * 若输入流已结束，返回退出指令；若第一个词不是合法命令词，则返回命令词为 null 的未知命令对象.
     * @return 解析生成的 Command 对象.
     */
    public Command getCommand()
    {
        System.out.print("> ");     // 打印输入提示符

        if (!reader.hasNextLine()) {
            // 输入流到达末尾时安全退出，避免抛出 NoSuchElementException
            return new Command("quit", null);
        }
        return getCommand(reader.nextLine());
    }

    /**
     * 将一行命令文本解析为对应的 Command 对象.
     * 该方法不依赖输入流，可供图形界面直接解析用户输入的命令文本，
     * 从而保证控制台版与图形版共用同一套命令解析规则.
     * @param inputLine 命令文本，为 null 或空白时视为空命令.
     * @return 解析生成的 Command 对象；若命令词非法则返回命令词为 null 的未知命令对象.
     */
    public Command getCommand(String inputLine)
    {
        String word1 = null;
        String word2 = null;

        // 使用 try-with-resources 确保局部 Scanner 正确关闭，避免资源泄漏
        try (Scanner tokenizer = new Scanner(inputLine == null ? "" : inputLine)) {
            if (tokenizer.hasNext()) {
                word1 = tokenizer.next();       // 提取第一个词
                if (tokenizer.hasNext()) {
                    word2 = tokenizer.next();   // 提取第二个词
                }
            }
        }

        // 检查第一个词是否为合法命令词，并构造对应的 Command 对象
        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 打印输出游戏中所有合法的命令词列表.
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
