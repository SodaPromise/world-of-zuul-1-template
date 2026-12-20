package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 该类表示“World-of-Zuul”冒险游戏中的一个房间（场景地点）.
 * 每个房间通过出口（exits）与其他房间相连，每个出口对应一个方向并指向相邻的房间.
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.1
 */
public class Room {
    private final String key;
    private final String description;
    private final Map<String, Room> exits;
    private final List<Item> items;

    /**
     * 创建一个带有指定描述的房间，初始时不包含任何出口与物品.
     * @param description 房间的简短描述，如“in a computing lab”.
     */
    public Room (String description) {
        this(null, description);
    }

    /**
     * 创建一个带有稳定标识与描述的房间，初始时不包含任何出口与物品.
     * 房间标识用于界面显示、存档读写等场景，需要在程序运行期间保持稳定.
     * @param key 房间的稳定标识，如 "outside"；为 null 时使用描述文本代替.
     * @param description 房间的简短描述，如“in a computing lab”.
     */
    public Room (String key, String description) {
        this.key = key;
        this.description = description;
        this.exits = new LinkedHashMap<>();
        this.items = new ArrayList<>();
    }

    /**
     * 获取房间的稳定标识.
     * @return 房间标识字符串；未设置标识时返回房间描述.
     */
    public String getKey () {
        return (key == null) ? description : key;
    }

    /**
     * 定义当前房间在指定方向上的出口，并将其连接到相邻房间.
     * @param direction 出口的方向（如"north"、"east"、"south"、"west"）.
     * @param neighbor 该方向所通向的相邻房间对象.
     */
    public void setExit (String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 返回该房间的简短描述（即构造房间时传入的描述文本）.
     * @return 房间的简短描述字符串.
     */
    public String getShortDescription () {
        return description;
    }

    /**
     * 返回该房间的完整描述信息，包括当前位置描述以及所有可用出口列表.
     * @return 包含房间描述和出口信息的详细字符串.
     */
    public String getLongDescription () {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    /**
     * 使用 StringBuilder 拼接并返回描述当前房间所有出口方向的字符串，例如“Exits: east south west”.
     * @return 房间所有出口方向的字符串表示.
     */
    private String getExitString () {
        StringBuilder returnString = new StringBuilder("Exits:");
        Set<String> keys = exits.keySet();
        for (String exit : keys) {
            returnString.append(" ").append(exit);
        }
        return returnString.toString();
    }

    /**
     * 返回从当前房间沿指定方向离开后到达的相邻房间.
     * 如果该方向上没有出口，则返回null.
     * @param direction 想要前往的出口方向.
     * @return 指定方向上的相邻房间对象；如果不存在出口则返回null.
     */
    public Room getExit (String direction) {
        return exits.get(direction);
    }

    /**
     * 获取当前房间所有出口方向的只读集合.
     * 该方法供图形界面动态生成方向按钮使用.
     * @return 不可修改的出口方向集合，迭代顺序与出口创建顺序一致.
     */
    public Set<String> getExitDirections () {
        return Collections.unmodifiableSet(exits.keySet());
    }

    /**
     * 向当前房间中添加一件物品
     *
     * @param item 待放入房间的物品对象，为 null 时忽略
     */
    public void addItem (Item item) {
        if (item != null) {
            items.add(item);
        }
    }

    /**
     * 按名称从房间中移除并返回第一件匹配的物品
     *
     * @param itemName 物品名称
     * @return 被移除的物品对象；若房间内不存在该物品则返回 null
     */
    public Item removeItem (String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equalsIgnoreCase(itemName.trim())) {
                return items.remove(i);
            }
        }
        return null;
    }

    /**
     * 按名称查找房间中的物品但不移除
     *
     * @param itemName 物品名称
     * @return 找到的物品对象；若不存在则返回 null
     */
    public Item getItem (String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(itemName.trim())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 获取当前房间内所有物品的只读列表
     *
     * @return 不可修改的物品列表视图
     */
    public List<Item> getItems () {
        return Collections.unmodifiableList(items);
    }

    /**
     * 计算当前房间内所有物品的总重量
     *
     * @return 房间内物品的总重量值
     */
    public int getTotalItemWeight () {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 使用 StringBuilder 拼接当前房间内所有物品的展示字符串
     *
     * @return 房间内物品信息的字符串表示；若没有物品则返回 "Items: none"
     */
    public String getItemString () {
        if (items.isEmpty()) {
            return "Items: none";
        }
        StringBuilder sb = new StringBuilder("Items:");
        for (Item item : items) {
            sb.append("\n  - ").append(item.getDetail());
        }
        sb.append("\nTotal item weight: ").append(getTotalItemWeight());
        return sb.toString();
    }
}

