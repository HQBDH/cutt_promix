package org.cutt_promix.cutt_promix.mixin.farmersdelight;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.cutt_promix.cutt_promix.util.ModRecipeInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

import javax.annotation.Nullable;
import java.util.Optional;

@Mixin(CuttingBoardBlockEntity.class)
public abstract class CuttingBoardBlockEntityMixin {

    // 我们将在这里注入我们的逻辑
    @Inject(
            method = "getMatchingRecipe", // 目标方法
            at = @At(
                    value = "INVOKE",
                    // 注入点：在原版代码开始搜索 *所有* 配方之前
                    target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/List;"
            ),
            cancellable = true // 允许我们取消原方法的执行
        //    remap = false // 农夫乐事没有被反混淆，所以我们禁用 remap
    )
    private void injectForcedRecipe(RecipeWrapper recipeWrapper, ItemStack toolStack, @Nullable Player player, CallbackInfoReturnable<Optional<CuttingBoardRecipe>> cir) {

        // (Object)this 可以转为 CuttingBoardBlockEntity,这个是转换为对应参数方面的
        CuttingBoardBlockEntity self = (CuttingBoardBlockEntity) (Object) this;

        // 1. 检查玩家是否为 null
        if (player == null) {
           // System.out.println("Mixin: Player null, skipping inject");  // 日志：调试非玩家操作
            return; // 如果没有玩家 (例如漏斗操作)，则不进行注入，漏斗太SB了
        }
        // VVVV 范围检查 (解决“本地化”问题) VVVV
        // 检查玩家是否在砧板为中心的 3x3x3 范围内 (即中心点 +/- 1.5 格)
        double playerX = player.getX();
        double playerY = player.getY(); // 注意：Y轴也检查，防止在楼上/楼下操作
        double playerZ = player.getZ();

        double blockCenterX = self.getBlockPos().getCenter().x;
        double blockCenterY = self.getBlockPos().getCenter().y;
        double blockCenterZ = self.getBlockPos().getCenter().z;

        // 3x3x3 的“半径”是 1.5,改成两格子试一下
        double radius = 3.0;

        if (Math.abs(playerX - blockCenterX) > radius ||
                Math.abs(playerY - blockCenterY) > radius ||
                Math.abs(playerZ - blockCenterZ) > radius)
        {
      //      System.out.println("Mixin: Player out of range, using default recipe");  // 日志：调试范围失败导致默认
            // 玩家在 3x3x3 范围之外，不应用强制配方
            return; // 让原版方法继续执行 (即慢速搜索)
        }
        // 2. 从我们的 Map 中 *获取并移除* 该玩家的强制配方
        //    (使用 .remove() 确保它只被使用一次),现在改成get形式使其持续生效
        // 2. 获取强制配方ID
        ResourceLocation forcedId = ModRecipeInjector.FORCED_RECIPES.get(player.getUUID());

        // 关键修改1：没有强制配方时，清空砧板自身的lastRecipeID缓存（解决默认配方残留）
        if (forcedId == null) {
       //     System.out.println("Mixin: No forcedId, cleared lastRecipeID, using default search");  // 日志：调试无强制导致默认
            ((CuttingBoardBlockEntityAccessor) self).setLastRecipeID(null);
            return; // 让原版逻辑重新搜索配方
        }

        // 3. 有强制配方时的原逻辑
        Level level = self.getLevel();
        if (level == null) return;

        Optional<? extends Recipe<?>> recipe = level.getRecipeManager().byKey(forcedId);
        if (recipe.isPresent() && recipe.get() instanceof CuttingBoardRecipe cuttingRecipe) {
            boolean matches = cuttingRecipe.matches(recipeWrapper, level);
            boolean toolTest = cuttingRecipe.getTool().test(toolStack);
            if (cuttingRecipe.matches(recipeWrapper, level) && cuttingRecipe.getTool().test(toolStack)) {
                ((CuttingBoardBlockEntityAccessor) self).setLastRecipeID(forcedId);
                cir.setReturnValue(Optional.of(cuttingRecipe));
         //       System.out.println("Mixin: Forced recipe matched, set lastRecipeID: " + forcedId);  // 日志：成功
                return;
            } else {
                // 关键修改2：配方不匹配时，也清空缓存（避免无效缓存）
                ((CuttingBoardBlockEntityAccessor) self).setLastRecipeID(null);
     //           System.out.println("Mixin: Forced recipe mismatch (matches=" + matches + ", toolTest=" + toolTest + "), cleared lastRecipeID, using default");  // 日志：调试mismatch导致默认
            }
        }
        else {
      //      System.out.println("Mixin: Exception in recipe lookup (possible NBT error准备捕获tag:  ");  // 日志：捕获tag 71
            // 关键修改3：配方ID无效时，清空缓存
            ((CuttingBoardBlockEntityAccessor) self).setLastRecipeID(null);
        }
    }
}