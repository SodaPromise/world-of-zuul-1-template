package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理“go”移动指令的命令实现类.
 * 根据指令中的方向参数，尝试从当前房间移动到对应的相邻房间.
 *
 * @author SodaPromise
 * @version 1.1
 */
public class GoCommand implements CommandHandler
{
    /**
     * 执行 go 指令，向当前房间的指定方向出口移动.
     * 如果未指定方向或该方向没有出口，则打印相应提示信息.
     * @param game 当前游戏上下文实例.
     * @param command 包含移动方向参数的命令对象.
     * @return 始终返回 false（移动不会导致退出游戏）.
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        if (!command.hasSecondWord()) {
            // 如果没有第二个词，则无法确定要前往的方向
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            game.setCurrentRoom(nextRoom);
            System.out.println(game.getCurrentRoom().getLongDescription());
        }
        return false;
    }
}
