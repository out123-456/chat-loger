package qiqibao.chatloger.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import qiqibao.chatloger.ChatLogConfig;
import qiqibao.chatloger.ChatLogger;

public class ChatLogerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ChatLogConfig.load(FabricLoader.getInstance().getConfigDir().resolve("chat-loger.json"));
        ChatLogger.init();
    }
}
