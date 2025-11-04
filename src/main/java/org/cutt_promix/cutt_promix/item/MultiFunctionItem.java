package org.cutt_promix.cutt_promix.item;
// VVVV 新增：导入 Multimap 和 ImmutableMultimap VVVV
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.cutt_promix.cutt_promix.registry.ModArmorMaterials;
//import org.cutt_promix.cutt_promix.registry.ModTabs;
import net.minecraft.world.InteractionResultHolder; // <--- 新增导入
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute; // <--- 新增导入
import net.minecraft.world.entity.ai.attributes.AttributeModifier; // <--- 新增导入
import net.minecraft.world.entity.ai.attributes.Attributes; // <--- 新增导入
import java.util.UUID; // <--- 新增导入

public class MultiFunctionItem extends BlockItem {
    // VVV 盔甲属性 VVV
    private static final UUID HELMET_ARMOR_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");
    private final Multimap<Attribute, AttributeModifier> attributeModifiers;

    public MultiFunctionItem(Block block, Item.Properties properties) {
        super(block, properties);

        // VVV 构建盔甲属性 VVV
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        // 目标：2点护甲值
        builder.put(Attributes.ARMOR, new AttributeModifier(HELMET_ARMOR_UUID,
                "Helmet armor", 2.0D, AttributeModifier.Operation.ADDITION));
        this.attributeModifiers = builder.build();
    }

    // 重写 useOn：右键方块时放置方块 (保持不变)
    @Override
    public InteractionResult useOn(UseOnContext context) {
        return super.useOn(context);
    }

    // VVVV 修复：重写 use (右键空气) 来装备 VVVV
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        // 检查头部插槽是否为空
        if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            // 装备到头部
            player.setItemSlot(EquipmentSlot.HEAD, itemStack.split(1)); // 从手中拿走1个
            return InteractionResultHolder.success(itemStack);
        }

        // 如果头部不为空，则不执行任何操作
        return InteractionResultHolder.fail(itemStack);
    }

    // VVVV 新增：告诉游戏这个物品可以装备在头部 VVVV
    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

    // VVVV 新增：应用盔甲属性 VVVV
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        // 当装备在头部时，返回我们定义的盔甲属性；否则返回空
        return slot == EquipmentSlot.HEAD ? this.attributeModifiers : super.getDefaultAttributeModifiers(slot);
    }

    // VVVV 移除：这个方法是错误的 VVVV
    /*
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, InteractionHand hand) {
        // ...
    }
    */

    // VVVV 移除：这个内部类是无效的 VVVV
    /*
    public static class ArmorProperties {
        // ...
    }
    */
}