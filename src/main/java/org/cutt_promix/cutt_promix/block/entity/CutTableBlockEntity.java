package org.cutt_promix.cutt_promix.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.menu.CutTableMenu;
import org.cutt_promix.cutt_promix.registry.ModBlockEntities;
import org.cutt_promix.cutt_promix.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.cutt_promix.cutt_promix.menu.CutTableMenu;
import org.cutt_promix.cutt_promix.registry.ModBlockEntities;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;//还真有这个API
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

// 关键：删除所有重复的import语句（如重复的SimpleContainer、MenuType导入）
public class CutTableBlockEntity extends BlockEntity implements MenuProvider {
    private final SimpleContainer container = new SimpleContainer(12); // 新增：定义并初始化容器（9容器槽+3浏览槽）
    private static Block FARMERS_DELIGHT_CUTTING_BOARD = null;
    public CutTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUT_TABLE_ENTITY.get(), pos, state);
    }
    public SimpleContainer getContainer() {
        return container;
    }
    @Override
    public Component getDisplayName() {
        // 多语言支持：通过语言文件翻译
        return Component.translatable("container.cutt_promix.cut_table");
    }

    // 创建菜单：传递方块位置（与CutTableMenu构造函数匹配）
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CutTableMenu(containerId, playerInventory, this.worldPosition);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // VVVV 修复：将所有逻辑放入 tick 方法中 VVVV
    public void tick(Level level, BlockPos pos, BlockState state) {
        // (TICK 逻辑现在在方法内部, level 和 pos 可以被访问了)

        // 0. (从 Block 文件移过来的) 检查客户端, tick 只在服务器运行
        if (level.isClientSide) {
            return;
        }

        // 1. 检查上方方块是否为 'farmersdelight:cutting_board'
        if (FARMERS_DELIGHT_CUTTING_BOARD == null) {
            FARMERS_DELIGHT_CUTTING_BOARD = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("farmersdelight", "cutting_board"));
            if (FARMERS_DELIGHT_CUTTING_BOARD == null) {
                FARMERS_DELIGHT_CUTTING_BOARD = Blocks.AIR;
            }
        }

        if (FARMERS_DELIGHT_CUTTING_BOARD == Blocks.AIR) {
            return;
        }

        BlockPos posAbove = pos.above();
        BlockState stateAbove = level.getBlockState(posAbove);

        if (!stateAbove.is(FARMERS_DELIGHT_CUTTING_BOARD)) {
            return;
        }

        // 2. 获取砧板的方块实体 (BlockEntity)
        BlockEntity beAbove = level.getBlockEntity(posAbove);

        // 确保它是砧板实体
        if (beAbove instanceof CuttingBoardBlockEntity cuttingBoard) {

            // 3. VVVV 修复：使用 getItem() 而不是 getItem(0) VVVV
            // 检查砧板是否为空 (1.20.1 的 FD 使用 getItem())
            if (cuttingBoard.isEmpty()) {

                // 4. 寻找我们自己容器中第一个不为空的槽 (只检查 3x3 区域, 索引 0-8)
                int slotToTake = -1;
                for (int i = 0; i < 9; i++) {
                    if (!this.container.getItem(i).isEmpty()) {
                        slotToTake = i;
                        break;
                    }
                }

                // 5. 如果找到了物品
                if (slotToTake != -1) {

                    // 6. 模拟投掷器：从我们的库存中取 1 个物品
                    ItemStack stackInSlot = this.container.getItem(slotToTake);
                    ItemStack itemToMove = stackInSlot.split(1);

                    // 7. 尝试将该物品添加到砧板
                    boolean success = cuttingBoard.addItem(itemToMove);

                    if (success) {
                        this.setChanged();
                    } else {
                        // 失败，把物品还回去
                        stackInSlot.grow(1);
                    }
                }
            }
        }
    }
    // ^^^^ TICK 逻辑结束 ^^^^
}