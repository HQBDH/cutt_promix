package org.cutt_promix.cutt_promix.util;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ModRecipeInjector {

    // 一个线程安全的 Map，用于存储哪个玩家 (UUID) 锁定了哪个配方 (ResourceLocation)
    // 这是我们实现注入的核心
    public static final Map<UUID, ResourceLocation> FORCED_RECIPES = new ConcurrentHashMap<>();

}