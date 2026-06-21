package qiqibao.chatloger.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import qiqibao.chatloger.ChatLogConfig;
import qiqibao.chatloger.ChatTag;

/**
 * 没有安装 YACL 时的回退配置界面,使用原版 GUI 组件。
 *
 * 注意: 本类用到的 Screen 生命周期方法(init/onClose/addRenderableWidget)
 * 是基于以往版本 Mojang 映射的记忆写法,未经过 javap 核实是否在 26.1.2 中
 * 仍保持相同签名(26.1 的 GUI 渲染管线改动较大, extractRenderState 等新概念
 * 已确认存在,可能意味着 Screen 基类的方法也有调整)。
 * 编译若在本文件报错,请贴出:
 *   javap -p -cp minecraft-merged-deobf-26.1.jar net.minecraft.client.gui.screens.Screen
 * 核实后再调整。
 */
public class VanillaConfigScreenBuilder {

    public static Screen build(Screen parent) {
        return new Screen(Component.literal("ChatLoger 配置")) {

            private EditBox templateBox;
            private EditBox timePatternBox;

            @Override
            protected void init() {
                int y = 30;

                for (ChatTag tag : ChatTag.values()) {
                    CycleButton<Boolean> btn = CycleButton.onOffBuilder(ChatLogConfig.isTagEnabled(tag))
                            .create(this.width / 2 - 100, y, 200, 20,
                                    Component.literal(tag.name()),
                                    (cycleButton, value) -> ChatLogConfig.setTagEnabled(tag, value));
                    this.addRenderableWidget(btn);
                    y += 24;
                }

                CycleButton<Boolean> dupBtn = CycleButton.onOffBuilder(ChatLogConfig.allowChatInputDuplicate())
                        .create(this.width / 2 - 100, y, 200, 20,
                                Component.literal("允许CHAT/INPUT重复"),
                                (cycleButton, value) -> ChatLogConfig.setAllowChatInputDuplicate(value));
                this.addRenderableWidget(dupBtn);
                y += 28;

                templateBox = new EditBox(this.font, this.width / 2 - 100, y, 200, 20,
                        Component.literal("行模板"));
                templateBox.setMaxLength(256);
                templateBox.setValue(ChatLogConfig.getLineTemplate());
                this.addRenderableWidget(templateBox);
                y += 24;

                timePatternBox = new EditBox(this.font, this.width / 2 - 100, y, 200, 20,
                        Component.literal("时间格式"));
                timePatternBox.setMaxLength(64);
                timePatternBox.setValue(ChatLogConfig.getTimePattern());
                this.addRenderableWidget(timePatternBox);
                y += 28;

                this.addRenderableWidget(Button.builder(Component.literal("保存并返回"), b -> {
                    ChatLogConfig.setLineTemplate(templateBox.getValue());
                    ChatLogConfig.setTimePattern(timePatternBox.getValue());
                    this.onClose();
                }).bounds(this.width / 2 - 100, y, 200, 20).build());
            }

            @Override
            public void onClose() {
                if (this.minecraft != null) this.minecraft.setScreen(parent);
            }
        };
    }
}
