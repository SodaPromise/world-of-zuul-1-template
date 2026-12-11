package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 处理“help”帮助指令的命令实现类.
 * 向玩家输出背景提示及当前游戏支持的全部合法命令词列表.
 *
 * @author SodaPromise
 * @version 1.1
 */
public class HelpCommand implements CommandHandler
{
    /**
     * 执行 help 指令，在终端打印游戏帮助信息与可用命令列表.
     * @param game 当前游戏上下文实例.
     * @param command 解析后的 help 命令对象.
     * @return 始终返回 false（查看帮助不会退出游戏）.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        game.showCommands();
        return false;
    }
}
