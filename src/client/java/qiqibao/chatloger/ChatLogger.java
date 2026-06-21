package qiqibao.chatloger;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class ChatLogger {

    private static final DateTimeFormatter FILE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static volatile Path logFile;
    private static final Object writeLock = new Object();

    private record PendingInput(String content, long timeMs) {}
    private static final ConcurrentLinkedDeque<PendingInput> pendingInputs = new ConcurrentLinkedDeque<>();
    private static final long DEDUP_WINDOW_MS = 3000;

    private static final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "chatloger-input-flush");
                t.setDaemon(true);
                return t;
            });

    public static void init() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            openLogFileForCurrentSession(client);
        });
    }

    /** 供 InputTracker 使用的超时兜底调度入口 */
    public static ScheduledFuture<?> scheduleFallback(Runnable task, long delayMs) {
        return scheduler.schedule(task, delayMs, TimeUnit.MILLISECONDS);
    }

    private static void openLogFileForCurrentSession(Minecraft client) {
        try {
            String worldName = resolveWorldName(client);
            Path dir = FabricLoader.getInstance().getGameDir()
                    .resolve("chatloger")
                    .resolve(sanitize(worldName));
            Files.createDirectories(dir);

            String fileName = "chat_log_" + FILE_TIME_FMT.format(LocalDateTime.now()) + ".txt";
            Path file = dir.resolve(fileName);
            if (!Files.exists(file)) {
                Files.createFile(file);
            }
            logFile = file;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String resolveWorldName(Minecraft client) {
        IntegratedServer server = client.getSingleplayerServer();
        if (server != null) {
            return server.getWorldData().getLevelName();
        }
        if (client.getCurrentServer() != null) {
            return client.getCurrentServer().ip;
        }
        return "unknown";
    }

    private static String sanitize(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    /** 普通标签写入入口(SYSTEM / CHAT / OTHER / HOOK) */
    public static void log(ChatTag tag, String content) {
        if (content == null || content.isBlank()) return;
        if (!ChatLogConfig.isTagEnabled(tag)) return;
        if (logFile == null) return;

        if (tag == ChatTag.CHAT && !ChatLogConfig.allowChatInputDuplicate()) {
            dropMatchingPendingInput(content);
        }
        write(tag, content);
    }

    /** 确认真实发送(sendChat/sendCommand 被调用)后的入口,对应 INPUT 标签 */
    public static void onConfirmedSend(String sentText) {
        if (sentText == null || sentText.isBlank()) return;
        if (!ChatLogConfig.isTagEnabled(ChatTag.INPUT)) return;
        if (logFile == null) return;

        if (ChatLogConfig.allowChatInputDuplicate()) {
            write(ChatTag.INPUT, sentText);
        } else {
            deferInputWrite(sentText);
        }
    }

    private static void dropMatchingPendingInput(String chatContent) {
        long now = System.currentTimeMillis();
        pendingInputs.removeIf(p ->
                chatContent.contains(p.content) && (now - p.timeMs) < DEDUP_WINDOW_MS);
    }

    private static void deferInputWrite(String sentText) {
        pendingInputs.addLast(new PendingInput(sentText, System.currentTimeMillis()));
        scheduler.schedule(() -> {
            if (pendingInputs.removeIf(p -> p.content.equals(sentText))) {
                write(ChatTag.INPUT, sentText);
            }
        }, DEDUP_WINDOW_MS, TimeUnit.MILLISECONDS);
    }

    private static void write(ChatTag tag, String content) {
        Path file = logFile;
        if (file == null) return;
        String time = ChatLogConfig.getTimeFormatter().format(LocalDateTime.now());
        String line = ChatLogConfig.formatLine(time, tag, content);
        synchronized (writeLock) {
            try {
                Files.writeString(file, line + System.lineSeparator(),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
