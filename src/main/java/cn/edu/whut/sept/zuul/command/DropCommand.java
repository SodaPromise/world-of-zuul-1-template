package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import java.util.List;

/**
 * 处理“drop”丢弃指令的命令实现类.
 * 支持丢弃指定的单件物品，也支持使用参数 all 一次性丢弃背包中的全部物品.
 *
 * @author SodaPromise
 * @version 1.0
 */
public class DropCommand implements CommandHandler
{
    /**
     * 执行 drop 指令，把背包中的物品放回当前所在的房间.
     * @param game 当前游戏上下文实例.
     * @param command 包含物品名称或 all 参数的命令对象.
     * @return 始终返回 false（丢弃物品不会导致退出游戏）.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();
        String itemName = command.getSecondWord();

        if ("all".equalsIgnoreCase(itemName)) {
            List<Item> dropped = player.dropAll();
            if (dropped.isEmpty()) {
                System.out.println("You are not carrying anything.");
                return false;
            }
            for (Item item : dropped) {
                room.addItem(item);
            }
            System.out.println("You drop all " + dropped.size() + " of your items.");
            return false;
        }

        Item item = player.drop(itemName);
        if (item == null) {
            System.out.println("You are not carrying a '" + itemName + "'.");
            return false;
        }
        room.addItem(item);
        System.out.println("You drop the " + item.getName() + ".");
        return false;
    }
}
