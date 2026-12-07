package ru.handshader;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

public class HandShaderMod implements ClientModInitializer {
    public static boolean enabled = true;
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("handshader").executes(context -> {
                enabled = !enabled;
                context.getSource().sendFeedback(Text.literal("HandShader: " + (enabled ? "§aON" : "§cOFF")));
                return 1;
            }));
        });
    }
}
