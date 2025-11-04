package org.cutt_promix.cutt_promix.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.cutt_promix.cutt_promix.Cutt_promix;

public class ModMessages {

    private static SimpleChannel CHANNEL;
    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(Cutt_promix.MODID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        CHANNEL = net;

        // 注册我们的数据包
        net.messageBuilder(PacketSetForcedRecipe.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(PacketSetForcedRecipe::new)
                .encoder(PacketSetForcedRecipe::toBytes)
                .consumerMainThread(PacketSetForcedRecipe::handle)
                .add();
    }

    // 辅助方法，用于从 Screen 发送
    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}