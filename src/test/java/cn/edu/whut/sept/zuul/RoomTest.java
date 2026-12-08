package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Room 类的基础单元测试，用于验证 Maven 与 JUnit 5 测试环境正常工作.
 */
class RoomTest {

    @Test
    void testRoomDescriptionAndExits() {
        Room outside = new Room("outside the main entrance");
        Room theater = new Room("in a lecture theater");
        outside.setExit("east", theater);

        assertEquals("outside the main entrance", outside.getShortDescription());
        assertEquals(theater, outside.getExit("east"));
        assertNull(outside.getExit("north"));
        assertTrue(outside.getLongDescription().contains("east"));
    }
}
