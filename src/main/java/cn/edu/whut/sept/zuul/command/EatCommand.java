package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理“eat”进食指令的命令实现类.
 * 玩家可以吃掉背包中的魔法饼干，也可以直接吃掉当前房间里的魔法饼干，
 * 吃掉后负重上限会提升，并在随机房间中补充一块新的魔法饼干.
 *
 * @author SodaPromise
 * @version 1.0
 */
public class EatCommand implements CommandHandler
{
    /**
     * 执行 eat 指令，吃掉魔法饼干并提升负重上限.
     * @param game 当前游戏上下文实例.
     * @param command 包含食物名称参数的命令对象.
     * @return 始终返回 false（进食不会导致退出游戏）.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return false;
        }

        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();
        String foodName = command.getSecondWord();
        String realName = "cookie".equalsIgnoreCase(foodName)
                ? Player.MAGIC_COOKIE_NAME : foodName;

        Item food = null;
        for (Item item : player.getInventory()) {
            if (item.getName().equalsIgnoreCase(realName)) {
                food = item;
                break;
            }
        }
        if (food == null) {
            food = room.getItem(realName);
        }

        if (food == null) {
            System.out.println("There is no '" + foodName + "' to eat here.");
            return false;
        }

        if (!player.eatCookie(food)) {
            System.out.println("You cannot eat the " + food.getName() + ".");
            return false;
        }

        System.out.println("You eat the " + food.getName() + ".");
        System.out.println("Your carrying capacity is now " + player.getMaxWeight() + " kg.");
        game.spawnMagicCookie();
        return false;
    }
}
