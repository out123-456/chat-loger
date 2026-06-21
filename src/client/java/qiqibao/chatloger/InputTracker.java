package qiqibao.chatloger;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class InputTracker {
    private static final ThreadLocal<Session> current = new ThreadLocal<>();
    private static final long FALLBACK_DELAY_MS = 200;

    private static class Session {
        final String raw;
        final AtomicBoolean finalized = new AtomicBoolean(false);
        ScheduledFuture<?> fallback;
        Session(String raw) { this.raw = raw; }
    }

    /** ChatScreen.handleChatInput 方法 HEAD 处调用 */
    public static void beginInput(String raw) {
        Session s = new Session(raw);
        current.set(s);
        s.fallback = ChatLogger.scheduleFallback(() -> {
            if (s.finalized.compareAndSet(false, true)) {
                ChatLogger.log(ChatTag.HOOK, s.raw);
            }
        }, FALLBACK_DELAY_MS);
    }

    /** ClientPacketListener.sendChat / sendCommand 方法 HEAD 处调用 */
    public static void markSent(String actualText) {
        Session s = current.get();
        if (s == null) {
            // 没有活跃会话:消息绕过了ChatScreen(宏/脚本类mod直接调用)
            ChatLogger.onConfirmedSend(actualText);
            return;
        }
        if (s.finalized.compareAndSet(false, true)) {
            if (s.fallback != null) s.fallback.cancel(false);
            ChatLogger.onConfirmedSend(actualText);
        }
    }

    /** ChatScreen.handleChatInput 方法 RETURN 处调用 */
    public static void endInput() {
        Session s = current.get();
        if (s == null) return;
        current.remove();
        if (s.finalized.compareAndSet(false, true)) {
            if (s.fallback != null) s.fallback.cancel(false);
            ChatLogger.log(ChatTag.HOOK, s.raw);
        }
    }
}
