package org.cutt_promix.cutt_promix.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.cutt_promix.cutt_promix.util.ModRecipeInjector; // 我们将在下一步创建这个
import org.cutt_promix.cutt_promix.util.ModRecipeInjector; // 确保这个 import 正确
import java.util.function.Supplier;

public class PacketSetForcedRecipe {

    private final ResourceLocation forcedRecipeId; // null 表示清除

    // 用于发送
    public PacketSetForcedRecipe(ResourceLocation forcedRecipeId) {
        this.forcedRecipeId = forcedRecipeId;
    }

    // 用于接收 (解码)
    public PacketSetForcedRecipe(FriendlyByteBuf buf) {
        this.forcedRecipeId = buf.readBoolean() ? buf.readResourceLocation() : null;
    }

    // 编码
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(this.forcedRecipeId != null);
        if (this.forcedRecipeId != null) {
            buf.writeResourceLocation(this.forcedRecipeId);
        }
    }

    // 处理 (在服务器端)
    public static boolean handle(PacketSetForcedRecipe packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player == null) {
            return false;
        }

        if (packet.forcedRecipeId == null) {
            // 如果 ID 是 null, 从 Map 中移除
            ModRecipeInjector.FORCED_RECIPES.remove(player.getUUID());
        } else {
            // 否则，存入 Map
            ModRecipeInjector.FORCED_RECIPES.put(player.getUUID(), packet.forcedRecipeId);
        }
        return true;
    }
}