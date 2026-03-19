package net.darkhax.gamestages;

import net.darkhax.gamestages.command.GameStageCommands;
import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.data.IStageData;
import net.darkhax.gamestages.packet.GameStagesPacketHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(GameStages.MOD_ID)
public class GameStages {
    
    public static final String MOD_ID = "gamestages";
    public static final Logger LOG = LogManager.getLogger("Game Stages");
    public static final GameStagesPacketHandler NETWORK = new GameStagesPacketHandler();
    
    public GameStages(IEventBus modBus, ModContainer container) {

        GameStageSaveHandler.reloadFakePlayers();
        GameStageSaveHandler.reloadKnownStages();
        GameStageCommands.initializeCommands(modBus);
        GameStagesPacketHandler.register(modBus);
        
        if (FMLEnvironment.dist.isClient()) {
            
            NeoForge.EVENT_BUS.addListener(this::onF3Text);
        }
        
        NeoForge.EVENT_BUS.addListener(this::registerReloadListeners);
    }
    
    private void registerReloadListeners(AddReloadListenerEvent event) {
        
        event.addListener(new GameStageReloader());
    }
    
    @OnlyIn(Dist.CLIENT)
    private void onF3Text (CustomizeGuiOverlayEvent.DebugText event) {
        
        final Minecraft mc = Minecraft.getInstance();

        if (mc.gui != null && mc.gui.getDebugOverlay() != null && mc.gui.getDebugOverlay().showDebugScreen()) {
            
            if (mc.player.isShiftKeyDown()) {
                
                final IStageData data = GameStageHelper.getPlayerData(mc.player);
                
                if (data != null) {
                    
                    event.getRight().add(ChatFormatting.GOLD + ChatFormatting.UNDERLINE.toString() + "GameStages");
                    event.getRight().add("Count: " + data.getStages().size());
                    event.getRight().add("Type: " + data.getClass().getName());
                    event.getRight().add("Stages: " + data.getStages().toString());
                }
            }
            
            else {
                
                event.getRight().add(ChatFormatting.GOLD + ChatFormatting.UNDERLINE.toString() + "GameStages [Shift]");
            }
        }
    }
}