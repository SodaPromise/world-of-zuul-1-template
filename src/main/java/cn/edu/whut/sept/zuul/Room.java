package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 该类表示“World-of-Zuul”冒险游戏中的一个房间（场景地点）.
 * 每个房间通过出口（exits）与其他房间相连，每个出口对应一个方向并指向相邻的房间.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.1
 */
public class Room
{
    private final String description;
    private final Map<String, Room> exits;

    /**
     * 创建一个带有指定描述的房间，初始时不包含任何出口.
     * @param description 房间的简短描述，如“in a computing lab”.
     */
    public Room(String description)
    {
        this.description = description;
        this.exits = new LinkedHashMap<>();
    }

    /**
     * 定义当前房间在指定方向上的出口，并将其连接到相邻房间.
     * @param direction 出口的方向（如"north"、"east"、"south"、"west"）.
     * @param neighbor 该方向所通向的相邻房间对象.
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回该房间的简短描述（即构造房间时传入的描述文本）.
     * @return 房间的简短描述字符串.
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回该房间的完整描述信息，包括当前位置描述以及所有可用出口列表.
     * @return 包含房间描述和出口信息的详细字符串.
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 使用 StringBuilder 拼接并返回描述当前房间所有出口方向的字符串，例如“Exits: east south west”.
     * @return 房间所有出口方向的字符串表示.
     */
    private String getExitString()
    {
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
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


