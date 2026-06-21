package qiqibao.chatloger.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

public class ChatLogerModMenu implements ModMenuApi {

    // 注意: modid 字符串需要跟实际安装的 YACL mod.json 里的 id 一致
    // YACL 3.9.x 系列通常是 "yet-another-config-lib-v3",装好后用
    // FabricLoader.getInstance().getModContainer("yet-another-config-lib-v3")
    // 或查看 .minecraft/mods 里 yacl jar 解压出的 fabric.mod.json 核实
    private static final String YACL_MOD_ID = "yet_another_config_lib_v3";

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (FabricLoader.getInstance().isModLoaded(YACL_MOD_ID)) {
            return parent -> YaclConfigScreenBuilder.build(parent);
        }
        return parent -> VanillaConfigScreenBuilder.build(parent);
    }
}
