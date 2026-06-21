package qiqibao.chatloger.client;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import qiqibao.chatloger.ChatLogConfig;
import qiqibao.chatloger.ChatTag;

/**
 * 仅在 YACL 已加载时才会被实际触碰(由 ChatLogerModMenu 分发判断)。
 * 本类直接 import YACL 类型,若 YACL 未安装,该类本身不会被 JVM 加载,
 * 不会因为找不到 YACL 的类文件而崩溃。
 *
 * 注意: YACL 3.9.x 的 API 链式调用是基于已知版本写法,未针对你实际下载的
 * 3.9.4 for fabric 26.1 这个具体构建版本做过编译验证,如遇方法不存在/签名
 * 不符,需要查看该版本 YACL 的 Builder 源码或反编译确认。
 */
public class YaclConfigScreenBuilder {

    public static Screen build(Screen parent) {
        var builder = YetAnotherConfigLib.createBuilder()
                .title(Component.literal("ChatLoger 配置"));

        var category = ConfigCategory.createBuilder()
                .name(Component.literal("General"));

        var tagGroup = OptionGroup.createBuilder()
                .name(Component.literal("标签开关"));

        for (ChatTag tag : ChatTag.values()) {
            tagGroup.option(Option.<Boolean>createBuilder()
                    .name(Component.literal(tag.name()))
                    .description(OptionDescription.of(Component.literal("是否记录 " + tag.name() + " 标签的消息")))
                    .binding(
                            true,
                            () -> ChatLogConfig.isTagEnabled(tag),
                            v -> ChatLogConfig.setTagEnabled(tag, v)
                    )
                    .controller(BooleanControllerBuilder::create)
                    .build());
        }
        category.group(tagGroup.build());

        var behaviorGroup = OptionGroup.createBuilder()
                .name(Component.literal("行为"));

        behaviorGroup.option(Option.<Boolean>createBuilder()
                .name(Component.literal("允许CHAT/INPUT重复"))
                .binding(
                        true,
                        ChatLogConfig::allowChatInputDuplicate,
                        ChatLogConfig::setAllowChatInputDuplicate
                )
                .controller(BooleanControllerBuilder::create)
                .build());

        behaviorGroup.option(Option.<String>createBuilder()
                .name(Component.literal("行模板"))
                .description(OptionDescription.of(Component.literal("占位符: [TIME] [TAG] [TEXT],留空重置默认值")))
                .binding(
                        ChatLogConfig.DEFAULT_LINE_TEMPLATE,
                        ChatLogConfig::getLineTemplate,
                        ChatLogConfig::setLineTemplate
                )
                .controller(StringControllerBuilder::create)
                .build());

        behaviorGroup.option(Option.<String>createBuilder()
                .name(Component.literal("时间格式"))
                .description(OptionDescription.of(Component.literal("DateTimeFormatter pattern,留空重置默认值")))
                .binding(
                        ChatLogConfig.DEFAULT_TIME_PATTERN,
                        ChatLogConfig::getTimePattern,
                        ChatLogConfig::setTimePattern
                )
                .controller(StringControllerBuilder::create)
                .build());

        category.group(behaviorGroup.build());
        builder.category(category.build());

        // YACL 自带保存回调机制,这里每个 option 的 setter 已经直接调用
        // ChatLogConfig 的 set* 方法(内部立即 save()),所以不需要额外的
        // "全局保存" 步骤,关闭界面即生效且已落盘。
        return builder.build().generateScreen(parent);
    }
}
