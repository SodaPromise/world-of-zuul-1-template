package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 游戏命令处理器接口（命令模式核心抽象）.
 * 每一种具体的游戏指令（如 go、help、quit 等）均实现该接口，
 * 从而将命令的分发与具体执行逻辑解耦，新增命令时无需修改 Game.processCommand() 方法.
 *
 * @author SodaPromise
 * @version 1.1
 */
public interface CommandHandler
{
    /**
     * 执行当前命令对应的游戏逻辑.
     * @param game 当前游戏上下文实例，用于访问或更新游戏状态.
     * @param command 经过解析器封装的用户指令对象.
     * @return 如果执行该命令后需要退出游戏则返回 true，否则返回 false.
     */
    boolean execute(Game game, Command command);
}
