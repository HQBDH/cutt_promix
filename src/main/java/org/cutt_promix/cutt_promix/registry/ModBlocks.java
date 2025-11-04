package org.cutt_promix.cutt_promix.registry;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.block.CutTableBlock;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Cutt_promix.MODID);

    public static final RegistryObject<Block> ENABLE_CUTTING_BOARD = BLOCKS.register(
            "enable_cutting_board",
            CutTableBlock::new
    );
}