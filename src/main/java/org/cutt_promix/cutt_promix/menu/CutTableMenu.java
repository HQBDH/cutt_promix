package org.cutt_promix.cutt_promix.menu;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeMenuType;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.cutt_promix.cutt_promix.block.entity.CutTableBlockEntity;
import org.cutt_promix.cutt_promix.registry.ModBlocks;
import org.cutt_promix.cutt_promix.registry.ModMenus;
import net.minecraft.world.entity.player.Player;
public class CutTableMenu extends AbstractContainerMenu {
    // 保存方块位置（用于关联方块实体）
    private final BlockPos blockPos;
    private final Inventory playerInventory; // 新增：保存玩家库存引用
//可写入的插槽
private static final int BE_SLOT_COUNT = 9; // 方块实体的可写入插槽数 (3x3)
    private static final int DISPLAY_SLOT_COUNT = 3; // 3个只读浏览槽
    private static final int CONTAINER_SLOT_COUNT = BE_SLOT_COUNT + DISPLAY_SLOT_COUNT; // 9 + 3 = 12
    private static final int PLAYER_INVENTORY_START = CONTAINER_SLOT_COUNT; // 12
    private static final int PLAYER_HOTBAR_START = PLAYER_INVENTORY_START + 27; // 12 + 27 = 39
    private static final int PLAYER_SLOT_END = PLAYER_HOTBAR_START + 9; // 39 + 9 = 48
    //面向客户端的三个浏览口
    private final Container displayContainer = new SimpleContainer(3);
    // 构造函数：接收窗口ID、玩家库存、方块位置（不再需要直接传Container）
    public CutTableMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        super(ModMenus.CUT_TABLE_MENU.get(), containerId);
        this.blockPos = pos;
        this.playerInventory = playerInventory; // 初始化玩家库存引用
        // （可选）如果方块实体有自定义库存，可通过位置获取实体并添加插槽
        // 示例：
        // CutTableBlockEntity blockEntity = (CutTableBlockEntity) playerInventory.player.level.getBlockEntity(pos);
        // if (blockEntity != null) {
        //     // 添加方块实体的插槽（x=80, y=30 是示例位置，需与GUI对应）
        //     this.addSlot(new Slot(blockEntity, 0, 80, 30));
        // }
        //极端条件下的修复，正常不会出现
        CutTableBlockEntity blockEntity = getBlockEntity();
        Container beContainer = (blockEntity != null) ? blockEntity.getContainer() : new SimpleContainer(BE_SLOT_COUNT);
        // ^^^^ 修复结束 ^^^^
        // ========== 1. 添加9格容器槽（3x3） ==========
        int containerX = 108;
        int containerY = 28;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                this.addSlot(new Slot(
                        getBlockEntity().getContainer(),
                        col + row * 3,
                        containerX + col * 18,
                        containerY + row * 18
                ));
            }
        }

        // ========== 2. 添加3格浏览槽（不可放入物品） ==========
        int browseX = 200;
        int browseY = 5;
        // 材料浏览槽1
        this.addSlot(new ReadOnlySlot(
                this.displayContainer, // 使用 displayContainer
                0, // 对应 displayContainer 的索引 0
                browseX-5,
                browseY+9
        ));
        // 材料浏览槽2
        this.addSlot(new ReadOnlySlot(
                this.displayContainer, // 使用 displayContainer
                1, // 对应 displayContainer 的索引 1
                browseX +18, // 间隔2个槽位（36=2×18）
                browseY+9
        ));
        // 输出浏览槽，index是序号
        this.addSlot(new ReadOnlySlot(
                this.displayContainer, // 使用 displayContainer
                2, // 对应 displayContainer 的索引 2
                browseX+6,
                browseY + 55
        ));

        // ========== 3. 调整玩家背包/快捷栏位置 ==========
        // 添加玩家背包和快捷栏插槽（标准逻辑，位置需与GUI纹理对应）
        addPlayerSlots(playerInventory);
    }
    //砧板screen可以通过这个来获取
    public Container getDisplayContainer() {
        return this.displayContainer;
    }
    public BlockPos getBlockPos() {
        return this.blockPos;
    }//通过这个来定位砧板
    public static class ReadOnlySlot extends Slot {
        public ReadOnlySlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false; // 禁止放入物品
        }
    }

    // 辅助方法：获取方块实体
    private CutTableBlockEntity getBlockEntity() {
        // player.getLevel() -> player.level() VVV,因为1.17API更新
        BlockEntity be = playerInventory.player.level().getBlockEntity(blockPos);
        if (be instanceof CutTableBlockEntity) {
            return (CutTableBlockEntity) be;
        }
        return null;
    }

    // 添加玩家插槽
    private void addPlayerSlots(Inventory playerInventory) {
        // 背包插槽（3行×9列）
        int backpackX = 108;
        int backpackY = 84;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        backpackX + col * 18,
                        backpackY + row * 18
                ));
            }
        }

        // 快捷栏插槽（1行×9列）
        int hotbarX = 108;
        int hotbarY = 142;
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(
                    playerInventory,
                    col,
                    hotbarX + col * 18,
                    hotbarY
            ));
        }
    }

    // 验证玩家是否有权限操作
    @Override
    public boolean stillValid(Player player) {
        // VVV 错误修复：使用 1.20.1 API VVV
        return stillValid(
                ContainerLevelAccess.create(player.level(), blockPos), // 修复1: player.level() 修复2: ContainerLevelAccess.create
                player,
                ModBlocks.ENABLE_CUTTING_BOARD.get() // 替换为你的切割台方块注册名
        );
    }

    // 实现Shift+点击物品逻辑，快速放入容器中的
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot != null && slot.hasItem()) {
            ItemStack slotItem = slot.getItem();
            result = slotItem.copy();

            // Case 1: 点击在方块容器插槽 (索引 0-11)
            // (0-8 是 3x3, 9-11 是只读显示槽)
            if (slotIndex < PLAYER_INVENTORY_START) {
                // 尝试移动到玩家背包 (索引 12-47)
                if (!this.moveItemStackTo(slotItem, PLAYER_INVENTORY_START, PLAYER_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotItem, result);
            }
            // Case 2: 点击在玩家背包 (索引 12-47)
            else {
                // 尝试移动到 *可写入* 的方块插槽 (索引 0-8)
                // (ReadOnlySlot (9-11) 会自动阻止 moveItemStackTo)
                if (!this.moveItemStackTo(slotItem, 0, BE_SLOT_COUNT, false)) {
                    // 如果移动失败 (例如方块插槽满了)，则尝试在玩家背包内部移动
                    // 点击在背包 (12-38) -> 尝试移到快捷栏 (39-47)
                    if (slotIndex < PLAYER_HOTBAR_START) {
                        if (!this.moveItemStackTo(slotItem, PLAYER_HOTBAR_START, PLAYER_SLOT_END, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                    // 点击在快捷栏 (39-47) -> 尝试移到背包 (12-38)
                    else if (slotIndex >= PLAYER_HOTBAR_START) {
                        if (!this.moveItemStackTo(slotItem, PLAYER_INVENTORY_START, PLAYER_HOTBAR_START, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

            if (slotItem.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotItem.getCount() == result.getCount()) {
                return ItemStack.EMPTY; // 物品没有移动
            }

            slot.onTake(player, slotItem); // 触发事件
        }

        return result;
    }
    // ^^^^ 修复 quickMoveStack 结束 ^^^^
}