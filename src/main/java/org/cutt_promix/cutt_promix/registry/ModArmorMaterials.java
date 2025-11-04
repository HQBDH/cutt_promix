package org.cutt_promix.cutt_promix.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem; // <--- 新增导入
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.Lazy;
import net.minecraft.world.InteractionResultHolder; // <--- 新增导入
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute; // <--- 新增导入
import net.minecraft.world.entity.ai.attributes.AttributeModifier; // <--- 新增导入
import net.minecraft.world.entity.ai.attributes.Attributes; // <--- 新增导入
import java.util.UUID; // <--- 新增导入

import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    CUTTING_BOARD("cutting_board", 10, new int[]{0, 0, 0, 2}, 15, // defense: [boots, legs, chest, head]
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F,
            () -> Ingredient.of(net.minecraft.world.item.Items.AIR));

    // VVV 基础耐久值 (与原版 [boots, legs, chest, head] 对应) VVV
    private static final int[] BASE_DURABILITY = new int[]{13, 15, 16, 11};

    private final String name;
    private final int durabilityMultiplier;
    private final int[] defense;
    private final int enchantmentValue;
    private final SoundEvent sound;
    private final float toughness;
    private final float knockbackResistance;
    private final Lazy<Ingredient> repairIngredient;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defense, int enchantmentValue,
                      SoundEvent sound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantmentValue = enchantmentValue;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = Lazy.of(repairIngredient);
    }

    // VVVV 修复：实现 1.20.1 的新方法 VVVV
    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        // ArmorItem.Type.ordinal() 顺序为: BOOTS, LEGGINGS, CHESTPLATE, HELMET
        return BASE_DURABILITY[type.getSlot().getIndex()] * this.durabilityMultiplier;
    }

    // VVVV 修复：实现 1.20.1 的新方法 VVVV
    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        // type.getSlot().getIndex() 顺序为: 0(BOOTS), 1(LEGS), 2(CHEST), 3(HEAD)
        return this.defense[type.getSlot().getIndex()];
    }

    /*
    // VVVV 移除旧方法 (已被 getDurabilityForType 替代) VVVV
    @Override
    public int getDurabilityForSlot(EquipmentSlot slot) {
        return new int[]{13, 15, 16, 11}[slot.getIndex()] * this.durabilityMultiplier;
    }

    // VVVV 移除旧方法 (已被 getDefenseForType 替代) VVVV
    @Override
    public int getDefenseForSlot(EquipmentSlot slot) {
        return this.defense[slot.getIndex()];
    }
    */

    // ... (getName, getToughness 等其他方法保持不变) ...

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.sound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}
