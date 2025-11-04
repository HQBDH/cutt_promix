package org.cutt_promix.cutt_promix.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.block.entity.CutTableBlockEntity;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Cutt_promix.MODID);

    public static final RegistryObject<BlockEntityType<CutTableBlockEntity>> CUT_TABLE_ENTITY = BLOCK_ENTITIES.register(
            "cut_table_entity",
            () -> BlockEntityType.Builder.of(CutTableBlockEntity::new, ModBlocks.ENABLE_CUTTING_BOARD.get()).build(null)
    );
}