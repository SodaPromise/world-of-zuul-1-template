package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 该类表示游戏中的玩家角色.
 * <p>
 * 玩家拥有姓名、当前所在房间、随身携带的物品清单与负重上限，
 * 并把“移动、拾取、丢弃、进食”等只与玩家自身状态紧密相关的操作封装在本类中，
 * 使 Game 与各个命令处理器只负责流程调度而无需直接维护玩家细节.
 *
 * @author SodaPromise
 * @version 1.0
 */
public class Player
{
    /** 玩家可携带物品的默认最大总重量，单位为 kg */
    public static final int DEFAULT_MAX_WEIGHT = 15;

    /** 魔法饼干的标准名称，忽略大小写比较 */
    public static final String MAGIC_COOKIE_NAME = "magic cookie";

    /** 食用魔法饼干后增加的负重上限数值，单位为 kg */
    public static final int MAGIC_COOKIE_BONUS = 5;

    /** 玩家的姓名 */
    private final String name;

    /** 玩家当前所在的房间 */
    private Room currentRoom;

    /** 玩家随身携带的物品列表 */
    private final List<Item> inventory;

    /** 玩家可携带物品的最大总重量，单位为 kg，可因食用魔法饼干而增加 */
    private int maxWeight;

    /**
     * 创建一个玩家对象，使用默认负重上限.
     * @param name 玩家的姓名，不能为空白.
     */
    public Player(String name)
    {
        this(name, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 创建一个玩家对象，并指定其负重上限.
     * @param name 玩家的姓名，不能为空白.
     * @param maxWeight 负重上限，单位为 kg，必须为正数.
     */
    public Player(String name, int maxWeight)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank.");
        }
        if (maxWeight <= 0) {
            throw new IllegalArgumentException("Max weight must be positive.");
        }
        this.name = name.trim();
        this.maxWeight = maxWeight;
        this.inventory = new ArrayList<>();
    }

    /**
     * 获取玩家姓名.
     * @return 玩家的姓名字符串.
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在的房间.
     * @return 玩家所在的 Room 对象；若尚未进入任何房间则返回 null.
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 记录玩家当前所在的房间.
     * @param currentRoom 玩家所在的新房间对象.
     */
    public void setCurrentRoom(Room currentRoom)
    {
        this.currentRoom = currentRoom;
    }

    /**
     * 获取玩家的负重上限.
     * @return 负重上限数值，单位为 kg.
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 获取玩家随身携带的全部物品.
     * @return 不可修改的物品列表视图，防止外部直接篡改玩家背包.
     */
    public List<Item> getInventory()
    {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 按名称查找玩家随身携带的物品但不取出.
     * @param itemName 物品名称，忽略大小写.
     * @return 找到的物品对象；若背包中没有该物品则返回 null.
     */
    public Item findItem(String itemName)
    {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName.trim())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 计算玩家随身携带物品的总重量.
     * @return 当前随身物品的总重量值，单位为 kg.
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家是否还能拿得动指定的物品.
     * 加上该物品后的总重量等于负重上限时依然允许携带.
     * @param item 待判断的物品对象，为 null 时返回 true.
     * @return 如果携带该物品不会超过负重上限则返回 true，否则返回 false.
     */
    public boolean canCarry(Item item)
    {
        if (item == null) {
            return true;
        }
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 将指定物品放入玩家的背包.
     * 若放入后会超过负重上限，则不放入并返回 false.
     * @param item 待拾取的物品对象.
     * @return 拾取成功返回 true，因超重失败返回 false.
     */
    public boolean pickUp(Item item)
    {
        if (item == null || !canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 从玩家背包中取出指定名称的物品.
     * @param itemName 物品名称，忽略大小写.
     * @return 被取出的物品对象；若背包中没有该物品则返回 null.
     */
    public Item drop(String itemName)
    {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getName().equalsIgnoreCase(itemName.trim())) {
                return inventory.remove(i);
            }
        }
        return null;
    }

    /**
     * 取出玩家背包中的全部物品.
     * @return 被取出的物品列表（按取出顺序排列），若背包为空则返回空列表.
     */
    public List<Item> dropAll()
    {
        List<Item> dropped = new ArrayList<>(inventory);
        inventory.clear();
        return dropped;
    }

    /**
     * 获取玩家随身物品的展示文本.
     * @return 包含每件物品明细、当前总负重与负重上限的字符串.
     */
    public String getInventoryString()
    {
        if (inventory.isEmpty()) {
            return "You are carrying nothing.";
        }
        StringBuilder sb = new StringBuilder("You are carrying:");
        for (Item item : inventory) {
            sb.append("\n  - ").append(item.getDetail());
        }
        sb.append("\nTotal weight: ").append(getTotalWeight());
        sb.append(" / ").append(maxWeight).append(" kg");
        return sb.toString();
    }

    /**
     * 增加玩家可携带物品的负重上限.
     * @param amount 增加的重量数值，单位为 kg，必须为正数.
     * @return 增加成功返回 true，若数值非法则返回 false.
     */
    public boolean increaseMaxWeight(int amount)
    {
        if (amount <= 0) {
            return false;
        }
        maxWeight += amount;
        return true;
    }

    /**
     * 食用魔法饼干并提升负重上限.
     * 饼干可以位于玩家的背包中，也可以仍在玩家当前所在的房间里.
     * @param cookie 待食用的饼干对象.
     * @return 食用成功返回 true，若该物品不是魔法饼干或玩家身边没有饼干则返回 false.
     */
    public boolean eatCookie(Item cookie)
    {
        if (cookie == null || !MAGIC_COOKIE_NAME.equalsIgnoreCase(cookie.getName())) {
            return false;
        }
        if (!inventory.remove(cookie)) {
            if (currentRoom == null || currentRoom.getItem(cookie.getName()) == null) {
                return false;
            }
            currentRoom.removeItem(cookie.getName());
        }
        increaseMaxWeight(MAGIC_COOKIE_BONUS);
        return true;
    }
}
