package qiqibao.chatloger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class ChatLogConfig {

    public static final String DEFAULT_LINE_TEMPLATE = "[[TIME]] [[TAG]] [TEXT]";
    public static final String DEFAULT_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 实际持久化的数据结构,字段名即json key */
    public static class Data {
        public Map<String, Boolean> enabledTags = defaultTags();
        public boolean allowChatInputDuplicate = true;
        public String lineTemplate = DEFAULT_LINE_TEMPLATE;
        public String timePattern = DEFAULT_TIME_PATTERN;

        private static Map<String, Boolean> defaultTags() {
            Map<String, Boolean> m = new LinkedHashMap<>();
            for (ChatTag t : ChatTag.values()) m.put(t.name(), true);
            return m;
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path configFile;
    private static Data data = new Data();
    private static DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DEFAULT_TIME_PATTERN);

    /** 由 client 模块在 mod 初始化时调用,传入配置文件路径 */
    public static void load(Path file) {
        configFile = file;
        try {
            if (Files.exists(file)) {
                String json = Files.readString(file);
                Data loaded = GSON.fromJson(json, Data.class);
                if (loaded != null) data = loaded;
            }
            normalizeAndRebuildFormatter();
            save(); // 确保字段补全(新增标签等)后落盘
        } catch (Exception e) {
            e.printStackTrace();
            data = new Data();
            normalizeAndRebuildFormatter();
        }
    }

    public static void save() {
        if (configFile == null) return;
        try {
            if (configFile.getParent() != null) {
                Files.createDirectories(configFile.getParent());
            }
            Files.writeString(configFile, GSON.toJson(data));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void normalizeAndRebuildFormatter() {
        if (data.enabledTags == null) {
            data.enabledTags = Data.defaultTags();
        }
        if (data.lineTemplate == null || data.lineTemplate.isBlank()) {
            data.lineTemplate = DEFAULT_LINE_TEMPLATE;
        }
        if (data.timePattern == null || data.timePattern.isBlank()) {
            data.timePattern = DEFAULT_TIME_PATTERN;
        }
        // 补全新增的标签项(比如以后加了新Tag,老配置文件没有这个key)
        for (ChatTag t : ChatTag.values()) {
            data.enabledTags.putIfAbsent(t.name(), true);
        }
        timeFormatter = DateTimeFormatter.ofPattern(data.timePattern);
    }

    // ---- 读写接口 ----
    public static boolean isTagEnabled(ChatTag tag) {
        return data.enabledTags.getOrDefault(tag.name(), true);
    }
    public static void setTagEnabled(ChatTag tag, boolean v) {
        data.enabledTags.put(tag.name(), v);
        save();
    }

    public static boolean allowChatInputDuplicate() { return data.allowChatInputDuplicate; }
    public static void setAllowChatInputDuplicate(boolean v) {
        data.allowChatInputDuplicate = v;
        save();
    }

    public static String getLineTemplate() { return data.lineTemplate; }
    public static void setLineTemplate(String template) {
        data.lineTemplate = (template == null || template.isBlank()) ? DEFAULT_LINE_TEMPLATE : template;
        save();
    }

    public static String getTimePattern() { return data.timePattern; }
    public static void setTimePattern(String pattern) {
        data.timePattern = (pattern == null || pattern.isBlank()) ? DEFAULT_TIME_PATTERN : pattern;
        timeFormatter = DateTimeFormatter.ofPattern(data.timePattern);
        save();
    }
    public static DateTimeFormatter getTimeFormatter() { return timeFormatter; }

    public static String formatLine(String formattedTime, ChatTag tag, String content) {
        return data.lineTemplate
                .replace("[TIME]", formattedTime)
                .replace("[TAG]", tag.toString())
                .replace("[TEXT]", content);
    }
}
