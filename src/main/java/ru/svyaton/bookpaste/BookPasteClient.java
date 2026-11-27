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
        //? if >=1.20 {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            boolean scribble = ScribbleCompat.isScribbleScreen(screen);
            if (!scribble && !ScholarCompat.isScholarScreen(screen.getClass())) {
                return;
            }
            //? if >=1.21.9 {
            ScreenKeyboardEvents.allowKeyPress(screen).register((current, input) ->
                    !(PasteUndo.isShortcut(input.key(), input.modifiers()) && PasteUndo.undo(current))
                            && (!scribble || !BookPasteInputUtil.isPasteShortcut(input) || !ScribbleCompat.handlePaste()));
            //?} else {
            /*ScreenKeyboardEvents.allowKeyPress(screen).register((current, key, scanCode, modifiers) ->
                    !(PasteUndo.isShortcut(key, modifiers) && PasteUndo.undo(current))
                            && (!scribble || !BookPasteInputUtil.isPasteShortcut(key, modifiers) || !ScribbleCompat.handlePaste()));*/
            //?}
        });
        //?}
    }
}
