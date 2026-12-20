package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 该类是对命令分发流程与游戏主控类的单元测试.
 * <p>
 * 测试通过注入固定的随机数发生器与输出通道，使游戏行为与提示文本都可以被稳定断言.
 *
 * @author SodaPromise
 * @version 1.0
 */
class CommandDispatchTest
{
    /** 被测试的游戏实例 */
    private Game game;

    /** 游戏提示信息的收集容器 */
    private List<String> output;

    /**
     * 在每个测试之前创建一个使用固定随机数与输出收集器的游戏.
     */
    @BeforeEach
    void setUp()
    {
        output = new ArrayList<>();
        game = new Game(new Random(20261220L), output::add);
    }

    /**
     * 验证全部命令词都已注册.
     */
    @Test
    @DisplayName("游戏应当注册全部八个命令词")
    void shouldRegisterAllCommands()
    {
        List<String> commands = List.of("go", "help", "quit", "look", "take", "drop", "items", "eat");

        for (String word : commands) {
            assertTrue(game.getCommandWords().isCommand(word), "缺少命令: " + word);
        }
    }

    /**
     * 验证未知命令不会中断游戏并给出提示.
     */
    @Test
    @DisplayName("未知命令应当给出提示且不中断游戏")
    void shouldRejectUnknownCommand()
    {
        boolean finished = game.processCommand(game.parseCommand("fly high"));

        assertFalse(finished);
        assertTrue(output.contains("I don't know what you mean..."));
    }

    /**
     * 验证 look 命令输出房间信息.
     */
    @Test
    @DisplayName("look 命令应当输出当前房间的描述信息")
    void shouldShowRoomDescription()
    {
        game.processCommand(game.parseCommand("look"));

        String joined = String.join("\n", output);

        assertTrue(joined.contains("You are outside the main entrance of the university"));
        assertTrue(joined.contains("Exits:"));
    }

    /**
     * 验证 take 命令可以把房间物品放进背包.
     */
    @Test
    @DisplayName("take 命令应当把房间物品放进背包")
    void shouldTakeItem()
    {
        game.processCommand(game.parseCommand("take map"));

        assertEquals(1, game.getPlayer().getInventory().size());
        assertEquals(1, game.getPlayer().getTotalWeight());
        assertTrue(output.contains("You pick up the map."));
    }

    /**
     * 验证 take 命令在物品不存在时给出提示.
     */
    @Test
    @DisplayName("take 不存在的物品应当给出提示")
    void shouldRejectMissingItem()
    {
        game.processCommand(game.parseCommand("take unicorn"));

        assertTrue(output.contains("There is no item named 'unicorn' here."));
        assertTrue(game.getPlayer().getInventory().isEmpty());
    }

    /**
     * 验证超重时拒绝拾取并给出负重提示.
     */
    @Test
    @DisplayName("超过负重上限时应当拒绝拾取并给出提示")
    void shouldRejectOverweightPickUp()
    {
        game.processCommand(game.parseCommand("go east"));
        game.processCommand(game.parseCommand("take projector"));
        game.processCommand(game.parseCommand("go west"));
        game.processCommand(game.parseCommand("take stone"));

        assertEquals(1, game.getPlayer().getInventory().size());
        assertTrue(output.stream().anyMatch(line -> line.contains("too heavy")));
    }

    /**
     * 验证 drop 命令可以丢弃单件物品并放回房间.
     */
    @Test
    @DisplayName("drop 命令应当把物品放回当前房间")
    void shouldDropItem()
    {
        game.processCommand(game.parseCommand("take map"));
        game.processCommand(game.parseCommand("drop map"));

        assertTrue(game.getPlayer().getInventory().isEmpty());
        assertNotNull(game.getCurrentRoom().getItem("map"));
        assertTrue(output.contains("You drop the map."));
    }

    /**
     * 验证 drop all 命令可以清空背包.
     */
    @Test
    @DisplayName("drop all 命令应当清空背包并把物品放回房间")
    void shouldDropAllItems()
    {
        game.processCommand(game.parseCommand("take map"));
        game.processCommand(game.parseCommand("take stone"));
        game.processCommand(game.parseCommand("drop all"));

        assertTrue(game.getPlayer().getInventory().isEmpty());
        assertEquals(0, game.getPlayer().getTotalWeight());
        assertEquals(2, game.getCurrentRoom().getItems().size());
    }

    /**
     * 验证 items 命令同时输出房间物品与背包信息.
     */
    @Test
    @DisplayName("items 命令应当输出房间物品与背包信息")
    void shouldShowItems()
    {
        game.processCommand(game.parseCommand("take map"));
        game.processCommand(game.parseCommand("items"));

        String joined = String.join("\n", output);

        assertTrue(joined.contains("Total item weight:"));
        assertTrue(joined.contains("You are carrying:"));
        assertTrue(joined.contains("Total weight: 1 / 15 kg"));
    }

    /**
     * 验证 go 命令可以移动到相邻房间并更新玩家所在房间.
     */
    @Test
    @DisplayName("go 命令应当移动到相邻房间并更新玩家位置")
    void shouldMovePlayer()
    {
        game.processCommand(game.parseCommand("go east"));

        assertEquals("theater", game.getCurrentRoom().getKey());
        assertEquals("theater", game.getPlayer().getCurrentRoom().getKey());
    }

    /**
     * 验证走向不存在的方向时给出提示.
     */
    @Test
    @DisplayName("走向不存在的方向应当给出提示")
    void shouldRejectInvalidDirection()
    {
        game.processCommand(game.parseCommand("go north"));

        assertTrue(output.contains("There is no door!"));
        assertEquals("outside", game.getCurrentRoom().getKey());
    }

    /**
     * 验证 eat cookie 命令能够提升负重上限并补发新的饼干.
     */
    @Test
    @DisplayName("eat cookie 命令应当提升负重上限")
    void shouldEatCookie()
    {
        Item cookie = new Item(Player.MAGIC_COOKIE_NAME, "a mysterious cookie", 0);
        game.getCurrentRoom().addItem(cookie);

        game.processCommand(game.parseCommand("eat cookie"));

        assertEquals(20, game.getPlayer().getMaxWeight());
        assertTrue(output.stream().anyMatch(line -> line.contains("carrying capacity is now 20 kg")));
    }

    /**
     * 验证没有饼干时给出提示.
     */
    @Test
    @DisplayName("没有饼干时 eat cookie 应当给出提示")
    void shouldRejectEatingWithoutCookie()
    {
        game.processCommand(game.parseCommand("eat cookie"));

        assertEquals(15, game.getPlayer().getMaxWeight());
        assertTrue(output.stream().anyMatch(line -> line.contains("to eat here")));
    }

    /**
     * 验证 quit 命令会返回退出标记.
     */
    @Test
    @DisplayName("quit 命令应当返回退出标记")
    void shouldSignalQuit()
    {
        assertTrue(game.processCommand(game.parseCommand("quit")));
        assertFalse(game.processCommand(game.parseCommand("quit now")));
    }

    /**
     * 验证帮助命令输出了全部命令词.
     */
    @Test
    @DisplayName("help 命令应当输出全部可用命令词")
    void shouldShowHelp()
    {
        game.processCommand(game.parseCommand("help"));

        String joined = String.join("\n", output);

        assertTrue(joined.contains("Your command words are:"));
        assertTrue(joined.contains("take"));
        assertTrue(joined.contains("eat"));
    }

    /**
     * 验证游戏房间映射可以被正确读取.
     */
    @Test
    @DisplayName("房间映射应当包含全部五个房间")
    void shouldExposeRoomMap()
    {
        assertEquals(5, game.getRoomMap().size());
        assertTrue(game.getRoomMap().containsKey("outside"));
        assertTrue(game.getRoomMap().containsKey("office"));
    }
}
