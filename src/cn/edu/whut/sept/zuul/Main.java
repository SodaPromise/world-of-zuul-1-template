package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序的启动入口类.
 * 负责创建Game实例并启动游戏主循环.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Main {

    /**
     * 应用程序主入口方法，创建游戏实例并开始运行游戏.
     * @param args 命令行启动参数.
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
