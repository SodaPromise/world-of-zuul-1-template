package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.web.WebServer;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 该类是“World-of-Zuul”应用程序的启动入口类.
 * <p>
 * 程序提供两种运行模式，默认以浏览器图形界面方式启动，传入 --cli 进入控制台模式.
 * 两种模式共用同一套游戏逻辑与命令处理器，界面差异仅体现在输出通道与呈现方式上.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.1
 */
public final class Main {

    /**
     * 私有化构造方法，主类仅作为程序入口，不需要被实例化.
     */
    private Main()
    {
    }

    /**
     * 应用程序主入口方法，根据启动参数选择运行模式.
     * @param args 命令行启动参数，--cli 为控制台模式.
     */
    public static void main(String[] args) {
        boolean commandLineMode = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg)) {
                commandLineMode = true;
            }
        }

        if (commandLineMode) {
            Game game = new Game();
            game.play();
            return;
        }

        startWebMode();
    }

    /**
     * 以浏览器图形界面模式启动游戏.
     * 游戏提示信息写入日志缓冲，由 Web 服务端提供给前端页面展示.
     */
    private static void startWebMode()
    {
        List<String> logLines = new CopyOnWriteArrayList<>();
        Game game = new Game(new Random(), logLines::add);
        game.printWelcome();

        try {
            WebServer server = new WebServer(game, logLines, 0);
            server.start();
            String url = "http://127.0.0.1:" + server.getPort() + "/";
            System.out.println("World of Zuul 已启动，请在浏览器中访问： " + url);
            System.out.println("关闭本窗口即可退出游戏。");
            Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
            openBrowser(url);
            Thread.currentThread().join();
        }
        catch (Exception e) {
            System.out.println("启动 Web 界面失败：" + e.getMessage());
        }
    }

    /**
     * 尝试使用系统默认浏览器打开游戏页面.
     * 浏览器被拦截时打印地址供手动访问，不影响游戏本身的运行.
     * @param url 游戏页面地址.
     */
    private static void openBrowser(String url)
    {
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
            else {
                System.out.println("未能自动打开浏览器，请手动访问上面的地址。");
            }
        }
        catch (Exception e) {
            System.out.println("未能自动打开浏览器，请手动访问上面的地址。");
        }
    }
}
