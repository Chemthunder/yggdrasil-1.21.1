package org.chemthunder.yggdrasil.api.event;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.world.ClientWorld;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
public interface BypassTickrateTickEvent {
    Event<BypassTickrateTickEvent> TICK = EventFactory.createArrayBacked(BypassTickrateTickEvent.class, callbacks -> world -> {
        for (BypassTickrateTickEvent callback : callbacks) {
            callback.tick(world);
        }
    });

    void tick(ClientWorld world);
}
