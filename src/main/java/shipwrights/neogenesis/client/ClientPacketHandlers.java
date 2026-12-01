package shipwrights.neogenesis.client;

import shipwrights.neogenesis.networking.ClientPacketEvent;
import shipwrights.neogenesis.networking.EnteringWarpPacket;
import shipwrights.neogenesis.networking.StopVoidEngineStartSoundPacket;
import shipwrights.neogenesis.networking.VoidEngineSoundPacket;
import shipwrights.neogenesis.networking.WormholeTravelSoundPacket;

public final class ClientPacketHandlers {

    private ClientPacketHandlers() {}

    public static void onClientPacket(ClientPacketEvent event) {
        if (event.payload() instanceof EnteringWarpPacket) {
            ClientStorage.goingToFromWormhole = true;
        } else if (event.payload() instanceof StopVoidEngineStartSoundPacket) {
            WormholeAmbianceHandler.stopVoidEngineStart();
        } else if (event.payload() instanceof VoidEngineSoundPacket packet) {
            WormholeAmbianceHandler.voidEngineStartPos = packet.enginePos();
            WormholeAmbianceHandler.playVoidEngineStart();
        } else if (event.payload() instanceof WormholeTravelSoundPacket packet) {
            WormholeAmbianceHandler.wormholeTravelPos = packet.enginePos();
        }
    }
}