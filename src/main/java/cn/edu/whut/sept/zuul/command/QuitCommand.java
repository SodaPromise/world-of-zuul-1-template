package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 处理“quit”退出指令的命令实现类.
 * 当用户输入不带多余参数的 quit 命令时，通知游戏主循环结束程序.
 *
 * @author SodaPromise
 * @version 1.1
 */
public class QuitCommand implements CommandHandler
{
    /**
     * 执行 quit 指令.
     * 如果用户在命令后附带了其他参数，则提示确认并不退出游戏.
     * @param game 当前游戏上下文实例.
     * @param command 解析后的 quit 命令对象.
     * @return 如果确认退出游戏返回 true，否则返回 false.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;
        }
    }
}
