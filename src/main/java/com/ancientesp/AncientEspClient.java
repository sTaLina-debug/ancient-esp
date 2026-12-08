package com.ancientesp;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class AncientEspClient implements ClientModInitializer {

    public static boolean enabled = false;
    public static int radius = 32;
    public static final List<BlockPos> found = new ArrayList<>();

    private static int tickCounter = 0;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ancientesp.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "category.ancientesp"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) toggle(client);
            if (enabled) {
                tickCounter++;
                if (tickCounter >= 20) { tickCounter = 0; scan(client); }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            dispatcher.register(ClientCommandManager.literal("aesp")
                .then(ClientCommandManager.literal("toggle").executes(ctx -> {
                    toggle(MinecraftClient.getInstance()); return 1;
                }))
                .then(ClientCommandManager.literal("radius")
                    .then(ClientCommandManager.argument("r", IntegerArgumentType.integer(8, 64))
                        .executes(ctx -> {
                            radius = IntegerArgumentType.getInteger(ctx, "r");
                            ctx.getSource().sendFeedback(Text.literal("§aRadius: §e" + radius));
                            return 1;
                        }))));
        });

        WorldRenderEvents.LAST.register(AncientEspRenderer::render);
    }

    private static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (!enabled) found.clear();
        if (client.player != null)
            client.player.sendMessage(Text.literal("Ancient ESP: " + (enabled ? "§aON" : "§cOFF")), true);
    }

    private static void scan(MinecraftClient client) {
        found.clear();
        if (client.world == null || client.player == null) return;
        BlockPos c = client.player.getBlockPos();
        int r = radius;
        for (BlockPos p : BlockPos.iterate(c.add(-r, -r, -r), c.add(r, r, r))) {
            if (client.world.getBlockState(p).isOf(Blocks.ANCIENT_DEBRIS)) found.add(p.toImmutable());
        }
    }
}
