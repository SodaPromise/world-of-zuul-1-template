package cn.edu.whut.sept.zuul.web;

/**
 * 该类提供极简的 JSON 拼装工具.
 * <p>
 * 项目不引入任何第三方 JSON 库，因此在此实现对象与数组的拼装能力，
 * 保证 Web 层与游戏层之间只依赖 JDK 自带组件.
 *
 * @author SodaPromise
 * @version 1.0
 */
public final class Json
{
    /**
     * 私有化构造方法，禁止实例化本工具类.
     */
    private Json()
    {
    }

    /**
     * 将文本转义为合法的 JSON 字符串字面量.
     * @param text 原始文本.
     * @return 带有双引号并完成转义的字符串字面量.
     */
    public static String quote(String text)
    {
        if (text == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    }
                    else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.append('"').toString();
    }

    /**
     * 该类用于拼装 JSON 对象.
     */
    public static final class JsonObject
    {
        /** 拼装缓冲区 */
        private final StringBuilder buffer = new StringBuilder("{");

        /** 是否已经写入过成员 */
        private boolean first = true;

        /**
         * 写入一个原始 JSON 值.
         * @param key 成员名称.
         * @param rawValue 已经拼装好的 JSON 值.
         * @return 当前对象，便于链式调用.
         */
        public JsonObject put(String key, String rawValue)
        {
            if (!first) {
                buffer.append(',');
            }
            first = false;
            buffer.append(quote(key)).append(':').append(rawValue);
            return this;
        }

        /**
         * 写入一个字符串成员.
         * @param key 成员名称.
         * @param value 字符串内容.
         * @return 当前对象，便于链式调用.
         */
        public JsonObject putString(String key, String value)
        {
            return put(key, quote(value));
        }

        /**
         * 写入一个整数成员.
         * @param key 成员名称.
         * @param value 整数值.
         * @return 当前对象，便于链式调用.
         */
        public JsonObject putInt(String key, int value)
        {
            return put(key, String.valueOf(value));
        }

        /**
         * 写入一个布尔成员.
         * @param key 成员名称.
         * @param value 布尔值.
         * @return 当前对象，便于链式调用.
         */
        public JsonObject putBoolean(String key, boolean value)
        {
            return put(key, String.valueOf(value));
        }

        /**
         * 生成最终的 JSON 字符串.
         * @return JSON 文本.
         */
        public String build()
        {
            return buffer.append('}').toString();
        }
    }

    /**
     * 该类用于拼装 JSON 数组.
     */
    public static final class JsonArray
    {
        /** 拼装缓冲区 */
        private final StringBuilder buffer = new StringBuilder("[");

        /** 是否已经写入过元素 */
        private boolean first = true;

        /**
         * 追加一个原始 JSON 元素.
         * @param rawValue 已经拼装好的 JSON 值.
         * @return 当前数组，便于链式调用.
         */
        public JsonArray add(String rawValue)
        {
            if (!first) {
                buffer.append(',');
            }
            first = false;
            buffer.append(rawValue);
            return this;
        }

        /**
         * 追加一个字符串元素.
         * @param value 字符串内容.
         * @return 当前数组，便于链式调用.
         */
        public JsonArray addString(String value)
        {
            return add(quote(value));
        }

        /**
         * 生成最终的 JSON 字符串.
         * @return JSON 文本.
         */
        public String build()
        {
            return buffer.append(']').toString();
        }
    }
}
