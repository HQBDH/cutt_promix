package org.cutt_promix.cutt_promix.mixin.farmersdelight;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

@Mixin(value = CuttingBoardBlockEntity.class, remap = false)
public interface CuttingBoardBlockEntityAccessor {

    // 允许我们设置私有的 'lastRecipeID' 字段
    @Accessor(value = "lastRecipeID", remap = false)
    void setLastRecipeID(ResourceLocation id);
}