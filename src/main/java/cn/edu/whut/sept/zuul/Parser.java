package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类是“World-of-Zuul”应用程序的命令解析器.
 * 解析器从终端读取用户输入的一行文本，尝试将其拆分为最多两个单词，
 * 并校验第一个词是否为合法命令词后封装为Command对象返回.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser
{
    private CommandWords commands;  // 保存所有合法的命令词
    private Scanner reader;         // 命令输入流读取器

    /**
     * 创建一个解析器实例，初始化合法命令词集合与标准输入读取器.
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从终端读取用户的下一条输入，并将其解析为对应的Command对象.
     * 若第一个词不是合法命令词，则返回一个命令词为null的未知命令对象.
     * @return 解析生成的Command对象.
     */
    public Command getCommand()
    {
        String inputLine;   // 保存用户输入的整行文本
        String word1 = null;
        String word2 = null;

        System.out.print("> ");     // 打印输入提示符

        inputLine = reader.nextLine();

        // 从输入行中依次提取前两个单词（其余多余单词将被忽略）
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   // 提取第一个词
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();   // 提取第二个词
            }
        }

        // 检查第一个词是否为合法命令词，并构造对应的Command对象
        if(commands.isCommand(word1)) {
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
