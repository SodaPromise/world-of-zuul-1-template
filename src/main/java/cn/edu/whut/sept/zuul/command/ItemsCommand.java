package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理“items”物品清单指令的命令实现类.
 * 输出当前房间内的全部物品及其总重量，同时输出玩家随身携带的物品与负重情况.
 *
 * @author SodaPromise
 * @version 1.0
 */
public class ItemsCommand implements CommandHandler
{
    /**
     * 执行 items 指令，查看房间物品与玩家背包的详细信息.
     * @param game 当前游戏上下文实例.
     * @param command 不带参数的命令对象.
     * @return 始终返回 false（查看信息不会导致退出游戏）.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();

        System.out.println(room.getItemString());
        System.out.println();
        System.out.println(player.getInventoryString());
        return false;
    }
}
