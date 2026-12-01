package shipwrights.neogenesis.networking;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import net.neoforged.bus.api.Event;

public class ClientPacketEvent extends Event {

    private final CustomPacketPayload payload;

    public ClientPacketEvent(CustomPacketPayload payload) {
        this.payload = payload;
    }

    public CustomPacketPayload payload() {
        return this.payload;
    }
}