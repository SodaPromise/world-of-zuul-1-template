package cn.edu.whut.sept.zuul.web;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * 该类是基于 JDK 内置 HTTP 服务实现的游戏 Web 服务端.
 * <p>
 * 服务端只负责把浏览器发来的命令文本转交给 Game.processCommand() 执行，
 * 再把执行结果与当前游戏状态以 JSON 形式返回给前端，
 * 游戏规则本身完全保留在原有的命令处理器中，Web 层不含任何游戏逻辑.
 *
 * @author SodaPromise
 * @version 1.0
 */
public class WebServer
{
    /** 静态资源在类路径中的根目录 */
    private static final String STATIC_ROOT = "/web";

    /** 游戏实例 */
    private final Game game;

    /** 游戏提示信息的输出缓冲 */
    private final List<String> logLines;

    /** 命令执行锁，保证同一时刻只有一个命令在修改游戏状态 */
    private final Object commandLock = new Object();

    /** HTTP 服务实例 */
    private final HttpServer server;

    /**
     * 创建并初始化 Web 服务端.
     * @param game 游戏实例.
     * @param logLines 游戏提示信息的输出缓冲.
     * @param port 监听端口，传入 0 表示由系统分配空闲端口.
     * @throws IOException 端口绑定失败时抛出.
     */
    public WebServer(Game game, List<String> logLines, int port) throws IOException
    {
        this.game = game;
        this.logLines = logLines;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.server.createContext("/", this::serveStatic);
        this.server.createContext("/api/command", this::serveCommand);
        this.server.createContext("/api/state", this::serveState);
        this.server.setExecutor(Executors.newFixedThreadPool(2));
    }

    /**
     * 启动服务.
     */
    public void start()
    {
        server.start();
    }

    /**
     * 停止服务.
     */
    public void stop()
    {
        server.stop(0);
    }

    /**
     * 获取服务实际监听的端口.
     * @return 端口号.
     */
    public int getPort()
    {
        return server.getAddress().getPort();
    }

    /**
     * 处理静态资源请求.
     * @param exchange 请求与响应对象.
     * @throws IOException 读写响应流失败时抛出.
     */
    private void serveStatic(HttpExchange exchange) throws IOException
    {
        String path = exchange.getRequestURI().getPath();
        if (path == null || path.equals("/")) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            send(exchange, 400, "text/plain; charset=utf-8",
                    "Bad Request".getBytes(StandardCharsets.UTF_8));
            return;
        }
        String resource = STATIC_ROOT + path;
        byte[] content = readResource(resource);

        if (content == null) {
            send(exchange, 404, "text/plain; charset=utf-8",
                    "Not Found".getBytes(StandardCharsets.UTF_8));
            return;
        }
        send(exchange, 200, contentTypeOf(path), content);
    }

    /**
     * 处理命令请求，把命令交给游戏执行并返回结果.
     * @param exchange 请求与响应对象.
     * @throws IOException 读写响应流失败时抛出.
     */
    private void serveCommand(HttpExchange exchange) throws IOException
    {
        String body = readBody(exchange);
        String command = extractCommand(body);
        Json.JsonArray log = new Json.JsonArray();
        boolean finished = false;
        synchronized (commandLock) {
            int cursor = logLines.size();
            if (command != null && !command.isBlank()) {
                Command parsed = game.parseCommand(command);
                finished = game.processCommand(parsed);
            }
            for (int i = cursor; i < logLines.size(); i++) {
                log.addString(logLines.get(i));
            }
        }

        String json = new Json.JsonObject()
                .put("log", log.build())
                .put("exit", finished ? "true" : "false")
                .put("state", buildState())
                .build();
        send(exchange, 200, "application/json; charset=utf-8",
                json.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 处理界面状态请求.
     * @param exchange 请求与响应对象.
     * @throws IOException 读写响应流失败时抛出.
     */
    private void serveState(HttpExchange exchange) throws IOException
    {
        Json.JsonArray log = new Json.JsonArray();
        synchronized (logLines) {
            for (String line : logLines) {
                log.addString(line);
            }
        }
        String json = new Json.JsonObject()
                .put("log", log.build())
                .put("state", buildState())
                .build();
        send(exchange, 200, "application/json; charset=utf-8",
                json.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 拼装当前的游戏状态.
     * @return 状态对应的 JSON 文本.
     */
    private String buildState()
    {
        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();

        Json.JsonObject playerJson = new Json.JsonObject()
                .putString("name", player.getName())
                .putInt("weight", player.getTotalWeight())
                .putInt("maxWeight", player.getMaxWeight())
                .putString("roomKey", room.getKey())
                .putString("roomName", room.getShortDescription());

        Json.JsonArray roomItems = new Json.JsonArray();
        for (Item item : room.getItems()) {
            roomItems.add(itemJson(item));
        }

        Json.JsonArray bag = new Json.JsonArray();
        for (Item item : player.getInventory()) {
            bag.add(itemJson(item));
        }

        Json.JsonObject exits = new Json.JsonObject();
        for (String direction : room.getExitDirections()) {
            Room next = room.getExit(direction);
            if (next != null) {
                exits.putString(direction, next.getKey());
            }
        }

        return new Json.JsonObject()
                .put("player", playerJson.build())
                .put("roomItems", roomItems.build())
                .put("bag", bag.build())
                .put("exits", exits.build())
                .build();
    }

    /**
     * 把物品对象拼装为 JSON.
     * @param item 物品对象.
     * @return 物品对应的 JSON 文本.
     */
    private String itemJson(Item item)
    {
        return new Json.JsonObject()
                .putString("name", item.getName())
                .putString("desc", item.getDescription())
                .putInt("weight", item.getWeight())
                .build();
    }

    /**
     * 从请求体中提取命令文本.
     * @param body 请求体文本.
     * @return 命令文本，未携带命令时返回空字符串.
     */
    private String extractCommand(String body)
    {
        int index = body.indexOf("\"cmd\"");
        if (index < 0) {
            return "";
        }
        int colon = body.indexOf(':', index);
        int firstQuote = body.indexOf('"', colon);
        if (firstQuote < 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = firstQuote + 1; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '\\' && i + 1 < body.length()) {
                sb.append(body.charAt(i + 1));
                i++;
                continue;
            }
            if (c == '"') {
                break;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 读取请求体内容.
     * @param exchange 请求与响应对象.
     * @return 请求体文本.
     * @throws IOException 读取失败时抛出.
     */
    private String readBody(HttpExchange exchange) throws IOException
    {
        try (InputStream input = exchange.getRequestBody()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * 从类路径中读取静态资源.
     * @param resource 资源路径.
     * @return 资源字节内容，资源不存在时返回 null.
     * @throws IOException 读取失败时抛出.
     */
    private byte[] readResource(String resource) throws IOException
    {
        try (InputStream input = WebServer.class.getResourceAsStream(resource)) {
            if (input == null) {
                return null;
            }
            return input.readAllBytes();
        }
    }

    /**
     * 根据文件后缀判断内容类型.
     * @param path 资源路径.
     * @return HTTP 内容类型.
     */
    private String contentTypeOf(String path)
    {
        if (path.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (path.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (path.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }

    /**
     * 发送 HTTP 响应.
     * @param exchange 请求与响应对象.
     * @param status 状态码.
     * @param contentType 内容类型.
     * @param content 响应内容.
     * @throws IOException 写出失败时抛出.
     */
    private void send(HttpExchange exchange, int status, String contentType, byte[] content)
            throws IOException
    {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, content.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(content);
        }
    }

    /**
     * 获取所有房间的标识与描述映射，便于调试与扩展.
     * @return 房间标识到房间对象的映射.
     */
    public Map<String, Room> getRooms()
    {
        return game.getRoomMap();
    }
}
