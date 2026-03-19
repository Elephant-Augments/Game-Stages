package net.darkhax.gamestages.packet;

import io.netty.buffer.ByteBuf;
import net.darkhax.gamestages.GameStages;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record MessageStages(List<String> stages) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageStages> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GameStages.MOD_ID, "stages"));

    public static final StreamCodec<ByteBuf, MessageStages> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(MessageStages::new, MessageStages::stages);

    public MessageStages(Collection<String> stages) {
        this(new ArrayList<>(stages));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
