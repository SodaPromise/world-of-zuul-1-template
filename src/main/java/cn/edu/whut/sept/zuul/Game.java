package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.DropCommand;
import cn.edu.whut.sept.zuul.command.EatCommand;
import cn.edu.whut.sept.zuul.command.GoCommand;
import cn.edu.whut.sept.zuul.command.HelpCommand;
import cn.edu.whut.sept.zuul.command.ItemsCommand;
import cn.edu.whut.sept.zuul.command.QuitCommand;
import cn.edu.whut.sept.zuul.command.LookCommand;
import cn.edu.whut.sept.zuul.command.TakeCommand;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 该类是“World-of-Zuul”应用程序的主类.
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 * <p>
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 * <p>
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建命令注册表
 * 与解析器接收用户输入，并通过命令模式将指令分派给对应的命令处理器执行。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.1
 */
public class Game
{
    private final CommandWords commandWords;
    private final Parser parser;
    private final Player player;
    private final Random random;
    private final List<Room> allRooms;

    /**
     * 创建游戏并初始化迷宫房间、命令注册表与解析器.
     * 本构造方法使用默认的随机数发生器，适用于正常游玩.
     */
    public Game()
    {
        this(new Random());
    }

    /**
     * 创建游戏并使用指定的随机数发生器.
     * 允许注入随机数发生器，可以使“魔法饼干出现在哪个房间”等随机事件在单元测试中变得可预测.
     * @param random 用于生成随机数的随机数发生器，不能为 null.
     */
    public Game(Random random)
    {
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null.");
        }
        this.random = random;
        this.allRooms = new ArrayList<>();
        this.player = new Player("Student");
        this.commandWords = new CommandWords();
        registerCommands();
        createRooms();
        this.parser = new Parser(commandWords);
        spawnMagicCookie();
    }

    /**
     * 注册游戏支持的全部命令处理器.
     * 后续扩充新命令时，只需实现 CommandHandler 接口并在此注册即可，无需改动 processCommand() 方法.
     */
    private void registerCommands()
    {
        commandWords.registerCommand("go", new GoCommand());
        commandWords.registerCommand("help", new HelpCommand());
        commandWords.registerCommand("quit", new QuitCommand());
        commandWords.registerCommand("look", new LookCommand());
        commandWords.registerCommand("take", new TakeCommand());
        commandWords.registerCommand("drop", new DropCommand());
        commandWords.registerCommand("items", new ItemsCommand());
        commandWords.registerCommand("eat", new EatCommand());
    }

    /**
     * 允许动态注册自定义命令处理器（方便后续功能扩展与单元测试验证）.
     * @param word 命令词名称.
     * @param handler 对应的命令处理器实现.
     */
    public void registerCommand(String word, CommandHandler handler)
    {
        commandWords.registerCommand(word, handler);
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 为各个房间放置初始物品
        outside.addItem(new Item("map", "a folded campus map", 1));
        outside.addItem(new Item("stone", "a heavy decorative stone", 8));

        theater.addItem(new Item("notebook", "a lecture notebook", 2));
        theater.addItem(new Item("projector", "a heavy classroom projector", 12));

        pub.addItem(new Item("coffee", "a warm cup of coffee", 1));
        pub.addItem(new Item("mug", "a ceramic campus mug", 2));

        lab.addItem(new Item("laptop", "an old lab laptop", 5));
        lab.addItem(new Item("usb", "a 32GB USB flash drive", 1));

        office.addItem(new Item("key", "a brass master key", 1));
        office.addItem(new Item("textbook", "a software engineering textbook", 3));

        allRooms.add(outside);
        allRooms.add(theater);
        allRooms.add(pub);
        allRooms.add(lab);
        allRooms.add(office);

        player.setCurrentRoom(outside);  // start game outside
    }

    /**
     * 在随机选择的某个房间中投放一块魔法饼干.
     * 饼干重量为 0，因此不会影响玩家的负重计算，吃掉后可以提升负重上限.
     * @return 投放了饼干的房间对象；若没有任何房间则返回 null.
     */
    public Room spawnMagicCookie()
    {
        if (allRooms.isEmpty()) {
            return null;
        }
        Room room = allRooms.get(random.nextInt(allRooms.size()));
        room.addItem(new Item(Player.MAGIC_COOKIE_NAME,
                "a mysterious cookie that boosts your carrying capacity", 0));
        return room;
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * 重构后通过命令注册表直接查找并调用对应的 CommandHandler，彻底消除 if-else 分支膨胀问题.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回 true，否则返回 false.
     */
    public boolean processCommand(Command command)
    {
        if (command == null || command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandWords.getCommandHandler(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    /**
     * 获取游戏中的玩家对象.
     * @return 玩家实例.
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 获取玩家当前所在的房间对象.
     * @return 当前所在的 Room 对象.
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 更新玩家当前所在的房间对象.
     * @param currentRoom 新的当前房间对象.
     */
    public void setCurrentRoom(Room currentRoom)
    {
        player.setCurrentRoom(currentRoom);
    }

    /**
     * 获取当前游戏使用的命令注册表对象.
     * @return CommandWords 命令注册表实例.
     */
    public CommandWords getCommandWords()
    {
        return commandWords;
    }

    /**
     * 打印输出当前游戏支持的所有合法命令词列表.
     */
    public void showCommands()
    {
        parser.showCommands();
    }
}
