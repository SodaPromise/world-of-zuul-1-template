package cn.edu.whut.sept.zuul.web;

import cn.edu.whut.sept.zuul.Game;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 该类是对 Web 服务端的单元测试.
 * <p>
 * 测试在随机端口上启动真实的服务实例，通过 HTTP 客户端访问接口，
 * 验证静态资源分发、命令执行与状态返回是否符合预期.
 *
 * @author SodaPromise
 * @version 1.0
 */
class WebServerTest
{
    /** 被测试的服务实例 */
    private WebServer server;

    /** 服务根地址 */
    private String baseUrl;

    /** 游戏提示信息的收集容器 */
    private List<String> output;

    /**
     * 在每个测试之前启动一个真实的服务实例.
     * @throws IOException 端口绑定失败时抛出.
     */
    @BeforeEach
    void setUp() throws IOException
    {
        output = new ArrayList<>();
        Game game = new Game(new Random(20261220L), output::add);
        server = new WebServer(game, output, 0);
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getPort();
    }

    /**
     * 在每个测试之后停止服务实例.
     */
    @AfterEach
    void tearDown()
    {
        server.stop();
    }

    /**
     * 验证首页可以被正常访问.
     * @throws IOException 请求失败时抛出.
     * @throws InterruptedException 线程中断时抛出.
     */
    @Test
    @DisplayName("首页与静态资源应当可以被正常访问")
    void shouldServeStaticResources() throws IOException, InterruptedException
    {
        HttpResponse<String> page = get("/");
        HttpResponse<String> css = get("/style.css");
        HttpResponse<String> script = get("/app.js");

        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("World of Zuul"));
        assertEquals(200, css.statusCode());
        assertEquals(200, script.statusCode());
    }

    /**
     * 验证状态接口返回玩家、房间、物品与出口信息.
     * @throws IOException 请求失败时抛出.
     * @throws InterruptedException 线程中断时抛出.
     */
    @Test
    @DisplayName("状态接口应当返回完整的游戏状态")
    void shouldReturnGameState() throws IOException, InterruptedException
    {
        HttpResponse<String> response = get("/api/state");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"roomKey\":\"outside\""));
        assertTrue(response.body().contains("\"maxWeight\":15"));
        assertTrue(response.body().contains("\"exits\""));
    }

    /**
     * 验证命令接口能够执行命令并返回日志与新状态.
     * @throws IOException 请求失败时抛出.
     * @throws InterruptedException 线程中断时抛出.
     */
    @Test
    @DisplayName("命令接口应当执行命令并返回日志与新状态")
    void shouldExecuteCommand() throws IOException, InterruptedException
    {
        HttpResponse<String> response = post("/api/command", "{\"cmd\":\"take map\"}");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("You pick up the map."));
        assertTrue(response.body().contains("\"weight\":1"));
    }

    /**
     * 验证未知命令会被游戏拒绝并返回提示.
     * @throws IOException 请求失败时抛出.
     * @throws InterruptedException 线程中断时抛出.
     */
    @Test
    @DisplayName("未知命令应当被拒绝并返回提示文本")
    void shouldRejectUnknownCommand() throws IOException, InterruptedException
    {
        HttpResponse<String> response = post("/api/command", "{\"cmd\":\"fly high\"}");

        assertTrue(response.body().contains("I don't know what you mean..."));
    }

    /**
     * 验证 JSON 工具类的字符串转义能力.
     */
    @Test
    @DisplayName("JSON 工具类应当正确转义特殊字符")
    void shouldEscapeJsonStrings()
    {
        String quoted = Json.quote("a\"b\\c\nd");

        assertEquals("\"a\\\"b\\\\c\\nd\"", quoted);
    }

    /**
     * 发送一个 GET 请求.
     * @param path 请求路径.
     * @return 响应对象.
     * @throws IOException 请求失败时抛出.
     * @throws InterruptedException 线程中断时抛出.
     */
    private HttpResponse<String> get(String path) throws IOException, InterruptedException
    {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * 发送一个携带 JSON 请求体的 POST 请求.
     * @param path 请求路径.
     * @param body 请求体.
     * @return 响应对象.
     * @throws IOException 请求失败时抛出.
     * @throws InterruptedException 线程中断时抛出.
     */
    private HttpResponse<String> post(String path, String body) throws IOException, InterruptedException
    {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
