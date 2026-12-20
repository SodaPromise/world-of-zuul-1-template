package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理“take”拾取指令的命令实现类.
 * 将当前房间中的指定物品放入玩家的背包，若物品过重则拒绝拾取并给出提示.
 *
 * @author SodaPromise
 * @version 1.0
 */
public class TakeCommand implements CommandHandler
{
    /**
     * 执行 take 指令，拾取当前房间中的指定物品.
     * @param game 当前游戏上下文实例.
     * @param command 包含物品名称参数的命令对象.
     * @return 始终返回 false（拾取物品不会导致退出游戏）.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();
        String itemName = command.getSecondWord();
        String realName = "cookie".equalsIgnoreCase(itemName)
                ? Player.MAGIC_COOKIE_NAME : itemName;
        Item item = room.getItem(realName);

        if (item == null) {
            System.out.println("There is no item named '" + itemName + "' here.");
            return false;
        }

        if (!player.canCarry(item)) {
            System.out.println("You cannot carry the " + item.getName() + " - it is too heavy.");
            System.out.println("Your carrying capacity is " + player.getMaxWeight()
                    + " kg, and you are already carrying " + player.getTotalWeight() + " kg.");
            return false;
        }

        Item taken = room.removeItem(realName);
        if (player.pickUp(taken)) {
            System.out.println("You pick up the " + taken.getName() + ".");
        }
        return false;
    }
}
