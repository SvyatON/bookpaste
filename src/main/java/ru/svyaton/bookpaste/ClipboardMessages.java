package ru.svyaton.bookpaste;

public final class ClipboardMessages {
    private ClipboardMessages() {
    }

    public static void writeFailed() {
        show("text.bookpaste.clipboard.not_updated");
    }

    static void changed() {
        show("text.bookpaste.clipboard.changed");
    }

    static void originalRemains() {
        show("text.bookpaste.clipboard.original");
    }

    static void restoreFailed() {
        show("text.bookpaste.clipboard.undo_not_updated");
    }

    private static void show(String key) {
        //? if >=26.1 {
        /*BookPasteMessages.warn(net.minecraft.client.Minecraft.getInstance(), net.minecraft.network.chat.Component.translatable(key));*/
        //?} else if >=1.19 {
        BookPasteMessages.warn(net.minecraft.client.MinecraftClient.getInstance(), net.minecraft.text.Text.translatable(key));
        //?} else {
        /*BookPasteMessages.warn(net.minecraft.client.MinecraftClient.getInstance(), new net.minecraft.text.TranslatableText(key));*/
        //?}
    }
}
