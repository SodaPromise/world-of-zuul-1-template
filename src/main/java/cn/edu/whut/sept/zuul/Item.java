package cn.edu.whut.sept.zuul;

/**
 * 该类表示游戏中可以拾取与携带的物品.
 * <p>
 * 每件物品包含名称、描述与重量三个属性，重量用于计算玩家的负重，
 * 描述用于在界面上展示物品的详细信息.
 *
 * @author SodaPromise
 * @version 1.1
 */
public class Item {
    private final String name;
    private final String description;
    private final int weight;

    /**
     * 创建一个物品对象
     *
     * @param name 物品的简短名称，不能为空
     * @param description 物品的详细描述文本
     * @param weight 物品的重量值kg，非负
     */
    public Item (String name, String description, int weight) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank.");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Item weight must not be negative.");
        }
        this.name = name.trim();
        this.description = (description == null) ? "" : description.trim();
        this.weight = weight;
    }

    /**
     * 获取物品名称
     *
     * @return 物品的简短名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取物品详细描述
     *
     * @return 物品的描述字符串
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量
     *
     * @return 物品的整数重量值
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回包含名称、描述和重量的完整物品展示文本
     *
     * @return 格式化后的物品信息字符串，例如 "book - a Java textbook (weight: 2)"
     */
    public String getDetail()
    {
        if (description.isEmpty()) {
            return name + " (weight: " + weight + ")";
        }
        return name + " - " + description + " (weight: " + weight + ")";
    }

    /**
     * 返回物品的字符串表示
     *
     * @return 物品的完整展示文本
     */
    @Override
    public String toString()
    {
        return getDetail();
    }
}
