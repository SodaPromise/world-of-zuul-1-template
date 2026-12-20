package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 该类是对物品类 Item 的单元测试.
 *
 * @author SodaPromise
 * @version 1.0
 */
class ItemTest
{
    /**
     * 验证物品构造与属性读取是否符合预期.
     */
    @Test
    @DisplayName("物品的名称、描述与重量可以被正确读取")
    void shouldExposeItemProperties()
    {
        Item item = new Item("map", "a folded campus map", 1);

        assertEquals("map", item.getName());
        assertEquals("a folded campus map", item.getDescription());
        assertEquals(1, item.getWeight());
    }

    /**
     * 验证名称为空白的物品无法被创建.
     */
    @Test
    @DisplayName("名称为空白的物品应当被拒绝创建")
    void shouldRejectBlankName()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("  ", "desc", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item(null, "desc", 1));
    }

    /**
     * 验证负重量无法被创建.
     */
    @Test
    @DisplayName("重量为负数的物品应当被拒绝创建")
    void shouldRejectNegativeWeight()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("stone", "desc", -1));
    }

    /**
     * 验证物品的展示文本包含名称与重量.
     */
    @Test
    @DisplayName("物品展示文本应当包含名称与重量")
    void shouldBuildDetailText()
    {
        Item item = new Item("stone", "a heavy stone", 8);

        String detail = item.getDetail();

        assertTrue(detail.contains("stone"));
        assertTrue(detail.contains("8"));
        assertEquals(detail, item.toString());
    }

    /**
     * 验证没有描述的物品仍然能够生成展示文本.
     */
    @Test
    @DisplayName("没有描述的物品展示文本应当退化为名称与重量")
    void shouldBuildDetailTextWithoutDescription()
    {
        Item item = new Item("usb", null, 1);

        assertEquals("usb (weight: 1)", item.getDetail());
    }
}
