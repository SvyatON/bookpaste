package ru.svyaton.bookpaste;

//? if >=1.16.5 {
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
//? if >=1.19 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
//?} else {
/*import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;*/
//?}
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;*/
//?} else {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
//?}

final class BookPasteCommand {
    private static Object pendingPlayer;

    private BookPasteCommand() {
    }

    static void initialize() {
        //? if >=1.19 {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> register(dispatcher));
        //?} else {
        /*register(ClientCommandManager.DISPATCHER);*/
        //?}

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingPlayer == null) return;
            boolean samePlayer = pendingPlayer == client.player;
            pendingPlayer = null;
            if (!samePlayer || currentScreen() != null) return;
            //? if >=26.2 {
            /*client.gui.setScreen(new BookPasteConfigScreen(null));*/
            //?} else if >=1.17.1 {
            client.setScreen(new BookPasteConfigScreen(null));
            //?} else {
            /*client.openScreen(new BookPasteConfigScreen(null));*/
            //?}
        });
    }

    private static <S> void register(CommandDispatcher<S> dispatcher) {
        dispatcher.register(LiteralArgumentBuilder.<S>literal("bookpaste").executes(context -> {
            Screen screen = currentScreen();
            if (screen != null && !(screen instanceof ChatScreen)) return 0;
            //? if >=26.1 {
            /*pendingPlayer = Minecraft.getInstance().player;*/
            //?} else {
            pendingPlayer = MinecraftClient.getInstance().player;
            //?}
            return pendingPlayer != null ? 1 : 0;
        }));
    }

    private static Screen currentScreen() {
        //? if >=26.2 {
        /*return Minecraft.getInstance().gui.screen();*/
        //?} else if >=26.1 {
        /*return Minecraft.getInstance().screen;*/
        //?} else {
        return MinecraftClient.getInstance().currentScreen;
        //?}
    }
}
//?}
