package ru.svyaton.bookpaste;

import net.fabricmc.api.ClientModInitializer;
//? if >=1.20 {
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
//?}

public final class BookPasteClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BookPasteConfigManager.load();
        BookPasteNetworkingClient.initialize();
        BookPasteHotkeys.initialize();
        //? if >=1.16.5 {
        if (hasClientCommands()) BookPasteCommand.initialize();
        //?}
        //? if >=1.20 {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            boolean scribble = ScribbleCompat.isScribbleScreen(screen);
            if (!scribble && !ScholarCompat.isScholarScreen(screen.getClass())) {
                return;
            }
            //? if >=1.21.9 {
            ScreenKeyboardEvents.allowKeyPress(screen).register((current, input) ->
                    !(BookPasteInputUtil.isUndoShortcut(input) && PasteUndo.undo(current))
                            && (!scribble || !BookPasteInputUtil.isPasteShortcut(input) || !ScribbleCompat.handlePaste()));
            //?} else {
            /*ScreenKeyboardEvents.allowKeyPress(screen).register((current, key, scanCode, modifiers) ->
                    !(PasteUndo.isShortcut(key, modifiers) && PasteUndo.undo(current))
                            && (!scribble || !BookPasteInputUtil.isPasteShortcut(key, modifiers) || !ScribbleCompat.handlePaste()));*/
            //?}
        });
        //?}
    }

    //? if >=1.16.5 {
    private static boolean hasClientCommands() {
        //? if >=1.19 {
        String entrypoint = "net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback";
        //?} else {
        /*String entrypoint = "net.fabricmc.fabric.api.client.command.v1.ClientCommandManager";*/
        //?}
        try {
            Class.forName(entrypoint, false, BookPasteClient.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException missing) {
            return false;
        }
    }
    //?}
}
