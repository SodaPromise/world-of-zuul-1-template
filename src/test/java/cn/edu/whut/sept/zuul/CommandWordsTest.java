package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 该类是对命令注册表 CommandWords 与命令解析器 Parser 的单元测试.
 *
 * @author SodaPromise
 * @version 1.0
 */
class CommandWordsTest
{
    /**
     * 验证命令注册表可以注册并查询命令处理器.
     */
    @Test
    @DisplayName("命令注册表应当支持注册与查询处理器")
    void shouldRegisterAndLookupHandler()
    {
        CommandWords words = new CommandWords();
        CommandHandler handler = (game, command) -> false;

        words.registerCommand("test", handler);

        assertTrue(words.isCommand("test"));
        assertEquals(handler, words.getCommandHandler("test"));
        assertFalse(words.isCommand("missing"));
        assertNull(words.getCommandHandler("missing"));
    }

    /**
     * 验证非法注册参数被忽略.
     */
    @Test
    @DisplayName("空的命令词或空处理器应当被忽略")
    void shouldIgnoreInvalidRegistration()
    {
        CommandWords words = new CommandWords();

        words.registerCommand("", (game, command) -> false);
        words.registerCommand("valid", null);

        assertFalse(words.isCommand(""));
        assertNull(words.getCommandHandler("valid"));
    }

    /**
     * 验证命令列表按照注册顺序拼接.
     */
    @Test
    @DisplayName("命令列表应当按照注册顺序拼接")
    void shouldBuildCommandList()
    {
        CommandWords words = new CommandWords();
        words.registerCommand("go", (game, command) -> false);
        words.registerCommand("look", (game, command) -> false);

        assertEquals("go  look", words.getCommandList());
    }

    /**
     * 验证解析器可以把文本转换为命令对象.
     */
    @Test
    @DisplayName("解析器应当把命令文本转换为命令对象")
    void shouldParseCommandText()
    {
        CommandWords words = new CommandWords();
        words.registerCommand("take", (game, command) -> false);
        words.registerCommand("go", (game, command) -> false);
        Parser parser = new Parser(words);

        Command command = parser.getCommand("take map");

        assertEquals("take", command.getCommandWord());
        assertEquals("map", command.getSecondWord());
        assertTrue(command.hasSecondWord());
    }

    /**
     * 验证未知命令被解析为未知命令对象.
     */
    @Test
    @DisplayName("未知命令应当被解析为命令词为 null 的对象")
    void shouldParseUnknownCommand()
    {
        CommandWords words = new CommandWords();
        words.registerCommand("go", (game, command) -> false);
        Parser parser = new Parser(words);

        Command command = parser.getCommand("fly high");

        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
        assertEquals("high", command.getSecondWord());
    }

    /**
     * 验证空文本被解析为不带参数的命令.
     */
    @Test
    @DisplayName("空命令文本应当被解析为不带第二词的命令")
    void shouldParseEmptyCommand()
    {
        CommandWords words = new CommandWords();
        words.registerCommand("look", (game, command) -> false);
        Parser parser = new Parser(words);

        Command command = parser.getCommand("   ");

        assertTrue(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    /**
     * 验证命令对象本身的行为.
     */
    @Test
    @DisplayName("命令对象应当正确暴露命令词与第二词")
    void shouldExposeCommandFields()
    {
        List<String> unused = new ArrayList<>();

        Command command = new Command("drop", "all");

        assertEquals("drop", command.getCommandWord());
        assertEquals("all", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertNotNull(unused);
    }
}
