package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 该类是对房间类 Room 的单元测试.
 *
 * @author SodaPromise
 * @version 1.0
 */
class RoomTest
{
    /** 被测试的房间 */
    private Room room;

    /**
     * 在每个测试之前创建一个全新的房间.
     */
    @BeforeEach
    void setUp()
    {
        room = new Room("outside", "outside the main entrance of the university");
    }

    /**
     * 验证房间出口的设置与查询.
     */
    @Test
    @DisplayName("房间出口可以被设置并按方向查询")
    void shouldManageExits()
    {
        Room theater = new Room("theater", "in a lecture theater");
        room.setExit("east", theater);

        assertEquals(theater, room.getExit("east"));
        assertNull(room.getExit("north"));
    }

    /**
     * 验证出口方向集合的读取.
     */
    @Test
    @DisplayName("出口方向集合应当只读且包含全部已登记方向")
    void shouldExposeExitDirections()
    {
        room.setExit("east", new Room("theater", "in a lecture theater"));
        room.setExit("south", new Room("lab", "in a computing lab"));

        Set<String> directions = room.getExitDirections();

        assertEquals(2, directions.size());
        assertTrue(directions.contains("east"));
        assertTrue(directions.contains("south"));
    }

    /**
     * 验证房间内物品的添加、查询与移除.
     */
    @Test
    @DisplayName("房间物品可以被添加、查询与移除")
    void shouldManageItems()
    {
        Item map = new Item("map", "a folded campus map", 1);
        room.addItem(map);

        assertEquals(1, room.getItems().size());
        assertNotNull(room.getItem("map"));

        Item removed = room.removeItem("MAP");

        assertEquals(map, removed);
        assertTrue(room.getItems().isEmpty());
    }

    /**
     * 验证移除不存在的物品时返回 null.
     */
    @Test
    @DisplayName("移除不存在的物品应当返回 null")
    void shouldReturnNullWhenRemovingMissingItem()
    {
        assertNull(room.removeItem("nothing"));
        assertNull(room.getItem("nothing"));
    }

    /**
     * 验证房间物品总重量的统计.
     */
    @Test
    @DisplayName("房间物品总重量应当等于所有物品重量之和")
    void shouldSumItemWeight()
    {
        room.addItem(new Item("map", "a folded campus map", 1));
        room.addItem(new Item("stone", "a heavy stone", 8));

        assertEquals(9, room.getTotalItemWeight());
    }

    /**
     * 验证房间展示文本包含出口与物品信息.
     */
    @Test
    @DisplayName("房间展示文本应当包含描述、出口与物品信息")
    void shouldBuildDescription()
    {
        room.setExit("east", new Room("theater", "in a lecture theater"));
        room.addItem(new Item("map", "a folded campus map", 1));

        String description = room.getLongDescription();

        assertTrue(description.contains("outside the main entrance"));
        assertTrue(description.contains("east"));
        assertTrue(description.contains("map"));
        assertTrue(room.getItemString().contains("Total item weight: 1"));
    }

    /**
     * 验证空房间的物品展示文本.
     */
    @Test
    @DisplayName("没有物品时展示文本应当为 Items: none")
    void shouldShowNoneForEmptyRoom()
    {
        assertEquals("Items: none", room.getItemString());
    }
}
