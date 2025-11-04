package org.cutt_promix.cutt_promix.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.item.MultiFunctionItem;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Cutt_promix.MODID);

    public static final RegistryObject<Item> ENABLE_CUTTING_BOARD_ITEM = ITEMS.register(
            "enable_cutting_board",
            // VVVV 修改：使用 MultiFunctionItem 并移除 .tab() VVVV
            () -> new MultiFunctionItem(ModBlocks.ENABLE_CUTTING_BOARD.get(), new Item.Properties())
            // 错误的代码： () -> new BlockItem(ModBlocks.ENABLE_CUTTING_BOARD.get(),new Item.Properties().tab(ModTabs.TAB_CUTT_PROMIX))
    );
}
