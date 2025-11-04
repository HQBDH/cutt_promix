package org.cutt_promix.cutt_promix;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.cutt_promix.cutt_promix.registry.ModBlocks;
import org.cutt_promix.cutt_promix.registry.ModBlockEntities;
import org.cutt_promix.cutt_promix.registry.ModItems;
import org.cutt_promix.cutt_promix.registry.ModMenus;
import org.slf4j.Logger;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent; // 确保这个 import 存在
import org.cutt_promix.cutt_promix.network.ModMessages; // <--- 新增 import
import org.cutt_promix.cutt_promix.registry.ModCreativeTabs;  // 导入标签页注册类
import net.minecraft.client.gui.screens.MenuScreens; // <--- 新增导入
import net.minecraftforge.api.distmarker.Dist; // <--- 新增导入
import net.minecraftforge.eventbus.api.SubscribeEvent; // <--- 新增导入
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent; // <--- 新增导入
import org.cutt_promix.cutt_promix.screen.CuttpromixScreen; // <--- 新增导入

@Mod(Cutt_promix.MODID)
public class Cutt_promix {
    public static final String MODID = "cutt_promix";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Cutt_promix() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        // 注册方块、物品、方块实体
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.register(bus);  // 新增：注册创造模式标签页
        ModMenus.MENUS.register(modEventBus); // 此调用现在指向新创建的 ModMenus 文件
        MinecraftForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::commonSetup);
    }

    // 新增：静态内部类用于处理仅客户端的事件
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                // 在这里将你的菜单 (Container) 链接到你的屏幕 (GUI)
                MenuScreens.register(ModMenus.CUT_TABLE_MENU.get(), CuttpromixScreen::new);
            });
        }
    }
    //发送配方需要注册
    private void commonSetup(final FMLCommonSetupEvent event) {
        // 在这里注册我们的网络数据包
        event.enqueueWork(ModMessages::register);
    }
}