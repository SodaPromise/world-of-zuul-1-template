package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 该类是对玩家类 Player 的单元测试.
 *
 * @author SodaPromise
 * @version 1.0
 */
class PlayerTest
{
    /** 被测试的玩家 */
    private Player player;

    /** 被测试的房间 */
    private Room room;

    /**
     * 在每个测试之前创建全新的玩家与房间.
     */
    @BeforeEach
    void setUp()
    {
        player = new Player("Student", 15);
        room = new Room("outside", "outside the main entrance of the university");
        player.setCurrentRoom(room);
    }

    /**
     * 验证玩家保存了姓名与当前所在房间.
     */
    @Test
    @DisplayName("玩家应当保存姓名与当前所在房间")
    void shouldKeepNameAndRoom()
    {
        assertEquals("Student", player.getName());
        assertEquals(room, player.getCurrentRoom());
    }

    /**
     * 验证非法玩家参数被拒绝.
     */
    @Test
    @DisplayName("空白姓名与非法负重上限应当被拒绝")
    void shouldRejectInvalidArguments()
    {
        assertThrows(IllegalArgumentException.class, () -> new Player(" "));
        assertThrows(IllegalArgumentException.class, () -> new Player("Student", 0));
    }

    /**
     * 验证默认负重上限来自常量定义.
     */
    @Test
    @DisplayName("默认构造的负重上限应当等于常量值")
    void shouldUseDefaultMaxWeight()
    {
        assertEquals(Player.DEFAULT_MAX_WEIGHT, new Player("Student").getMaxWeight());
    }

    /**
     * 验证拾取物品后背包与总重量同步更新.
     */
    @Test
    @DisplayName("拾取物品后背包与总重量应当同步更新")
    void shouldPickUpItem()
    {
        Item map = new Item("map", "a folded campus map", 1);

        assertTrue(player.pickUp(map));
        assertEquals(1, player.getInventory().size());
        assertEquals(1, player.getTotalWeight());
    }

    /**
     * 验证超重时拒绝拾取且背包保持不变.
     */
    @Test
    @DisplayName("超过负重上限时应当拒绝拾取且背包保持不变")
    void shouldRejectOverweightItem()
    {
        player.pickUp(new Item("stone", "a heavy stone", 8));

        assertFalse(player.canCarry(new Item("projector", "a heavy projector", 12)));
        assertFalse(player.pickUp(new Item("projector", "a heavy projector", 12)));
        assertEquals(1, player.getInventory().size());
        assertEquals(8, player.getTotalWeight());
    }

    /**
     * 验证重量刚好等于上限时仍然允许拾取.
     */
    @Test
    @DisplayName("重量刚好等于负重上限时应当允许拾取")
    void shouldAllowItemEqualToMaxWeight()
    {
        player.pickUp(new Item("stone", "a heavy stone", 8));

        assertTrue(player.canCarry(new Item("mug", "a ceramic mug", 7)));
        assertTrue(player.pickUp(new Item("mug", "a ceramic mug", 7)));
        assertEquals(15, player.getTotalWeight());
    }

    /**
     * 验证丢弃单件物品后物品离开背包.
     */
    @Test
    @DisplayName("丢弃指定物品后该物品应当离开背包")
    void shouldDropSingleItem()
    {
        player.pickUp(new Item("map", "a folded campus map", 1));
        player.pickUp(new Item("stone", "a heavy stone", 8));

        Item dropped = player.drop("STONE");

        assertNotNull(dropped);
        assertEquals("stone", dropped.getName());
        assertEquals(1, player.getInventory().size());
        assertEquals(1, player.getTotalWeight());
    }

    /**
     * 验证丢弃全部物品后背包被清空.
     */
    @Test
    @DisplayName("丢弃全部物品后背包应当被清空")
    void shouldDropAllItems()
    {
        player.pickUp(new Item("map", "a folded campus map", 1));
        player.pickUp(new Item("stone", "a heavy stone", 8));

        assertEquals(2, player.dropAll().size());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0, player.getTotalWeight());
    }

    /**
     * 验证按名称查找背包物品.
     */
    @Test
    @DisplayName("按名称查找背包物品应当忽略大小写")
    void shouldFindItemInInventory()
    {
        player.pickUp(new Item("map", "a folded campus map", 1));

        assertNotNull(player.findItem("MAP"));
        assertNull(player.findItem("stone"));
    }

    /**
     * 验证负重上限可以被提升.
     */
    @Test
    @DisplayName("负重上限应当可以被提升且非法增量被拒绝")
    void shouldIncreaseMaxWeight()
    {
        assertTrue(player.increaseMaxWeight(5));
        assertEquals(20, player.getMaxWeight());
        assertFalse(player.increaseMaxWeight(0));
        assertEquals(20, player.getMaxWeight());
    }

    /**
     * 验证吃掉房间中的魔法饼干后负重上限提升且饼干从房间移除.
     */
    @Test
    @DisplayName("吃掉房间中的魔法饼干应当提升负重上限并移除饼干")
    void shouldEatCookieFromRoom()
    {
        Item cookie = new Item(Player.MAGIC_COOKIE_NAME, "a mysterious cookie", 0);
        room.addItem(cookie);

        assertTrue(player.eatCookie(cookie));
        assertEquals(20, player.getMaxWeight());
        assertNull(room.getItem(Player.MAGIC_COOKIE_NAME));
    }

    /**
     * 验证吃掉背包中的魔法饼干后饼干离开背包.
     */
    @Test
    @DisplayName("吃掉背包中的魔法饼干应当提升负重上限并移出背包")
    void shouldEatCookieFromInventory()
    {
        Item cookie = new Item(Player.MAGIC_COOKIE_NAME, "a mysterious cookie", 0);
        player.pickUp(cookie);

        assertTrue(player.eatCookie(cookie));
        assertEquals(20, player.getMaxWeight());
        assertTrue(player.getInventory().isEmpty());
    }

    /**
     * 验证非魔法饼干不能被吃掉.
     */
    @Test
    @DisplayName("非魔法饼干应当无法被吃掉")
    void shouldRejectNonCookieItem()
    {
        Item stone = new Item("stone", "a heavy stone", 8);

        assertFalse(player.eatCookie(stone));
        assertEquals(15, player.getMaxWeight());
    }

    /**
     * 验证背包列表为只读视图.
     */
    @Test
    @DisplayName("背包列表应当是只读视图")
    void shouldExposeUnmodifiableInventory()
    {
        player.pickUp(new Item("map", "a folded campus map", 1));

        assertThrows(UnsupportedOperationException.class,
                () -> player.getInventory().add(new Item("stone", "a heavy stone", 8)));
    }
}
