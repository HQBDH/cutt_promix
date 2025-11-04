package org.cutt_promix.cutt_promix.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.cutt_promix.cutt_promix.Cutt_promix;

// 创造模式标签页注册类
public class ModCreativeTabs {
    // 1. 创建标签页的延迟注册器
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Cutt_promix.MODID);

    // 2. 注册你的专属标签页（切割砧板标签页）
    public static final RegistryObject<CreativeModeTab> CUTTING_TAB = CREATIVE_TABS.register(
            "enable_cutting_tab",  // 标签页ID（需唯一）
            () -> CreativeModeTab.builder()
                    // 标签页标题（使用翻译键，需在语言文件中定义）
                    .title(Component.translatable("creativetab.cutt_promix.cutting_tab"))
                    // 标签页图标（使用你的方块物品作为图标）
                    .icon(() -> new ItemStack(ModItems.ENABLE_CUTTING_BOARD_ITEM.get()))
                    // 标签页内显示的物品列表
                    .displayItems((params, output) -> {
                        // 添加你的方块对应的物品（核心：将方块/物品关联到标签页）
                        output.accept(ModItems.ENABLE_CUTTING_BOARD_ITEM.get());

                        // 如果有其他关联物品（如工具等），也在这里添加
                        // 例如：output.accept(ModItems.OTHER_ITEM.get());
                    })
                    // 可选：设置标签页在创造栏中的位置（如在“建筑方块”之后）
                    .build()
    );

    // 3. 注册到事件总线的方法（供主类调用）
    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}