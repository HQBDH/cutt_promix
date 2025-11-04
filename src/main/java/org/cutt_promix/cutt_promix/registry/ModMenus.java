package org.cutt_promix.cutt_promix.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.menu.CutTableMenu;

public class ModMenus {
    // 延迟注册器：用于注册菜单类型
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Cutt_promix.MODID);

    // 注册切割台菜单类型
    public static final RegistryObject<MenuType<CutTableMenu>> CUT_TABLE_MENU = MENUS.register(
            "cut_table_menu",  // 注册名（需唯一）
            () -> IForgeMenuType.create(new IContainerFactory<CutTableMenu>() {
                @Override
                public CutTableMenu create(int windowId, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.FriendlyByteBuf data) {
                    // 从网络数据中读取方块位置（客户端打开GUI时，服务端需要知道方块位置来关联方块实体）
                    BlockPos pos = data.readBlockPos();
                    // 获取方块实体的容器（如果需要关联方块实体的库存）
                    // 注意：客户端可能无法直接获取方块实体，这里仅传递位置，服务端会处理
                    return new CutTableMenu(windowId, inv, pos);
                }
            })
    );
}