package org.cutt_promix.cutt_promix.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation; // <--- 新增导入
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks; // <--- 新增导入
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
//朝向定义
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries; // <--- 新增导入
import org.cutt_promix.cutt_promix.block.entity.CutTableBlockEntity;
import org.cutt_promix.cutt_promix.registry.ModBlockEntities;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Direction; // 新增：用于处理方向
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.List;
// 新增：导入你的物品注册类（必须有，否则找不到物品）
import org.cutt_promix.cutt_promix.registry.ModItems;

public class CutTableBlock extends BaseEntityBlock implements EntityBlock {
//第三个保留无妨，因为第二个已经实现了
// 碰撞箱坐标基于模型16x16单位，通过“整数÷16”转换为方块坐标（0~1范围）
// 1. 顶部板子（模型中"from [0,15,0] to [16,16,16]"）
private static final VoxelShape TOP_BOARD = Shapes.box(
        0 / 16.0D,    // 左X（0单位）
        15 / 16.0D,   // 底Y（15单位）
        0 / 16.0D,    // 后Z（0单位）
        16 / 16.0D,   // 右X（16单位）
        16 / 16.0D,   // 顶Y（16单位）
        16 / 16.0D    // 前Z（16单位）
);

    // 2. 四周框架（北、东、南、西，基于模型对应部分的整数坐标）
    // 北面框架（from [1,9,1] to [15,15,2]）
    private static final VoxelShape FRAME_NORTH = Shapes.box(
            1 / 16.0D,    // 左X
            9 / 16.0D,    // 底Y
            1 / 16.0D,    // 后Z
            15 / 16.0D,   // 右X
            15 / 16.0D,   // 顶Y
            2 / 16.0D     // 前Z
    );
    // 东面框架（from [14,9,2] to [15,15,14]）
    private static final VoxelShape FRAME_EAST = Shapes.box(
            14 / 16.0D,   // 左X
            9 / 16.0D,    // 底Y
            2 / 16.0D,    // 后Z
            15 / 16.0D,   // 右X
            15 / 16.0D,   // 顶Y
            14 / 16.0D    // 前Z
    );
    // 南面框架（from [1,9,14] to [15,15,15]）
    private static final VoxelShape FRAME_SOUTH = Shapes.box(
            1 / 16.0D,    // 左X
            9 / 16.0D,    // 底Y
            14 / 16.0D,   // 后Z
            15 / 16.0D,   // 右X
            15 / 16.0D,   // 顶Y
            15 / 16.0D    // 前Z
    );
    // 西面框架（from [1,9,2] to [2,15,14]）
    private static final VoxelShape FRAME_WEST = Shapes.box(
            1 / 16.0D,    // 左X
            9 / 16.0D,    // 底Y
            2 / 16.0D,    // 后Z
            2 / 16.0D,    // 右X
            15 / 16.0D,   // 顶Y
            14 / 16.0D    // 前Z
    );

    // 3. 中间支撑（from [2,9,2] to [14,10,14]）
    private static final VoxelShape MIDDLE_SUPPORT = Shapes.box(
            2 / 16.0D,    // 左X
            9 / 16.0D,    // 底Y
            2 / 16.0D,    // 后Z
            14 / 16.0D,   // 右X
            10 / 16.0D,   // 顶Y
            14 / 16.0D    // 前Z
    );

    // 4. 四条桌腿（主体+底部合并为单个矩形，取模型中腿的最小/最大整数坐标）
    // 腿1（右上角）：合并模型[13,0.1,13]~[15,9,15]和[12.9,0,12.9]~[15.1,0.1,15.1] → 简化为[13,0,13]~[15,9,15]
    private static final VoxelShape LEG_1 = Shapes.box(
            13 / 16.0D,   // 左X
            0 / 16.0D,    // 底Y（从0开始，覆盖底部）
            13 / 16.0D,   // 后Z
            15 / 16.0D,   // 右X
            9 / 16.0D,    // 顶Y（到9，覆盖主体）
            15 / 16.0D    // 前Z
    );
    // 腿2（右下角）：合并模型[13,0.1,1]~[15,9,3]和[12.9,0,0.9]~[15.1,0.1,3.1] → 简化为[13,0,1]~[15,9,3]
    private static final VoxelShape LEG_2 = Shapes.box(
            13 / 16.0D,   // 左X
            0 / 16.0D,    // 底Y
            1 / 16.0D,    // 后Z
            15 / 16.0D,   // 右X
            9 / 16.0D,    // 顶Y
            3 / 16.0D     // 前Z
    );
    // 腿3（左下角）：合并模型[1,0.1,1]~[3,9,3]和[0.9,0,0.9]~[3.1,0.1,3.1] → 简化为[1,0,1]~[3,9,3]
    private static final VoxelShape LEG_3 = Shapes.box(
            1 / 16.0D,    // 左X
            0 / 16.0D,    // 底Y
            1 / 16.0D,    // 后Z
            3 / 16.0D,    // 右X
            9 / 16.0D,    // 顶Y
            3 / 16.0D     // 前Z
    );
    // 腿4（左上角）：合并模型[1,0.1,13]~[3,9,15]和[0.9,0,12.9]~[3.1,0.1,15.1] → 简化为[1,0,13]~[3,9,15]
    private static final VoxelShape LEG_4 = Shapes.box(
            1 / 16.0D,    // 左X
            0 / 16.0D,    // 底Y
            13 / 16.0D,   // 后Z
            3 / 16.0D,    // 右X
            9 / 16.0D,    // 顶Y
            15 / 16.0D    // 前Z
    );

    // 5. 组合所有部分为完整碰撞箱
    private static final VoxelShape SHAPE = Shapes.or(
            TOP_BOARD,
            FRAME_NORTH, FRAME_EAST, FRAME_SOUTH, FRAME_WEST,
            MIDDLE_SUPPORT,
            LEG_1, LEG_2, LEG_3, LEG_4
    );
    // 新增：定义水平朝向属性（仅东/南/西/北）
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public CutTableBlock() {
        super(Properties.of()
                .strength(1.0F, 6.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        );
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // 方块朝向 = 玩家朝向的反方向（确保方块面向玩家）
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override
    public VoxelShape getShape(BlockState pState, net.minecraft.world.level.BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.CUT_TABLE_ENTITY.get().create(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL; // 必须重写, 否则方块会隐形
    }



    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // 1. 检查是否为主手且非空手（之前的逻辑保留）
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;

        // 2. 检查3x3区域是否有砧板（之前的逻辑保留）
        if (!this.hasCuttingBoardNearby(level, pos)) return InteractionResult.PASS;

        // 3. 打开GUI时传递方块位置（关键修改）
        if (!level.isClientSide) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof CutTableBlockEntity) {
                // 通过网络传递方块位置给客户端
                net.minecraftforge.network.NetworkHooks.openScreen(
                        (net.minecraft.server.level.ServerPlayer) player,
                        (MenuProvider) entity,
                        buf -> buf.writeBlockPos(pos) // 写入位置数据
                );
            }
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * 辅助方法：检查3x3水平区域是否有农夫乐事的砧板
     */
    private boolean hasCuttingBoardNearby(Level level, BlockPos pos) {
        // 定义我们正在寻找的方块的 ResourceLocation
        ResourceLocation cuttingBoardRL = new ResourceLocation("farmersdelight", "cutting_board");

        // 从注册表中获取实际的 Block 对象
        Block cuttingBoardBlock = ForgeRegistries.BLOCKS.getValue(cuttingBoardRL);

        // 安全检查：如果农夫乐事未加载，cuttingBoardBlock 将为 null 或 Blocks.AIR
        if (cuttingBoardBlock == null || cuttingBoardBlock == Blocks.AIR) {
            // Mod 未加载，直接返回 false
            return false;
        }

        // VVV 逻辑修改：迭代 3x3x3 立方体区域 VVV
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) { // <--- 新增 Y 轴循环
                for (int z = -1; z <= 1; z++) {

                    // (因为您要求包含自身，所以不需要跳过 0,0,0)

                    BlockPos neighborPos = pos.offset(x, y, z); // <--- Y 轴不再是 0
                    BlockState neighborState = level.getBlockState(neighborPos);

                    // 检查方块是否是我们想要的 'farmersdelight:cutting_board'
                    if (neighborState.is(cuttingBoardBlock)) {
                        return true; // 找到一个就够了
                    }
                }
            }
        }
        return false; // 没找到
    }

    // VVVV 新增：提供 Ticker VVVV
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // 只在服务器端执行 tick 逻辑
        if (level.isClientSide()) {
            return null;
        }

        // 返回 tick 方法的引用
        return createTickerHelper(type, ModBlockEntities.CUT_TABLE_ENTITY.get(),
                (lvl, pos, st, be) -> be.tick(lvl, pos, st));
    }




}