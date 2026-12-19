package dev.infinity.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.TitleScreen;

public class InfinityClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Oddiy Minecraft bosh menyusi ochilganda, uni Infinity Client menyusi bilan almashtiramiz.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.gui.screen() instanceof TitleScreen) {
                client.gui.setScreen(new InfinityTitleScreen());
            }
        });
    }
}
