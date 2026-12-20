package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;

/**
 * 处理“look”查看指令的命令实现类
 * 不带参数时输出当前房间信息及室内所有物品；带物品名参数时查看指定物品详情
 */
public class LookCommand implements CommandHandler {
    /**
     * 执行 look 指令，查看当前房间与物品信息
     *
     * @param game 当前游戏上下文实例
     * @param command 解析后的 look 命令对象
     * @return 始终返回 false（查看信息不会退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (command.hasSecondWord()) {
            String itemName = command.getSecondWord();
            Item item = game.getCurrentRoom().getItem(itemName);
            if (item == null) {
                item = game.getPlayer().findItem(itemName);
            }
            if (item == null) {
                game.output("There is no item named '" + itemName + "' here.");
            }
            else {
                game.output(item.getDetail());
            }
            return false;
        }

        game.output(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
