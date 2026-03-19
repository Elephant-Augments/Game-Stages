package net.darkhax.gamestages.packet;

import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.data.IStageData;
import net.darkhax.gamestages.data.StageData;
import net.darkhax.gamestages.event.StagesSyncedEvent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class GameStagesPacketHandler {

    public static void register(IEventBus modBus) {
        modBus.addListener(GameStagesPacketHandler::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("gamestages")
                .versioned("1")
                .optional()
                .playToClient(MessageStages.TYPE, MessageStages.STREAM_CODEC, GameStagesPacketHandler::handleClientPayload);
    }

    public void syncPlayerStages(ServerPlayer player, MessageStages msg) {
        if (msg != null) {
            PacketDistributor.sendToPlayer(player, msg);
        }
    }

    private static void handleClientPayload(MessageStages message, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            final IStageData clientData = new StageData();
            for (final String stageName : message.stages()) {
                clientData.addStage(stageName);
            }
            GameStageSaveHandler.setClientData(clientData);
            NeoForge.EVENT_BUS.post(new StagesSyncedEvent(clientData));
        });
    }
}