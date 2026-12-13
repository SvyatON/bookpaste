package ru.svyaton.bookpaste;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = "bookpaste", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BookPasteClient {
    static void showWarning(Minecraft client, Component message) {
        client.getToasts().addToast(SystemToast.multiline(client,
                SystemToast.SystemToastIds.TUTORIAL_HINT, Component.literal("BookPaste"), message));
    }

    static Screen controls(Minecraft client, Screen parent) {
        return new ControlsScreen(parent, client.options);
    }

    static boolean isControls(Screen screen) {
        return screen instanceof ControlsScreen || screen instanceof KeyBindsScreen;
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class, () ->
                new ConfigScreenFactory((client, parent) -> new BookPasteConfigScreen(parent) {
                    @Override
                    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
                        this.renderBackground(context);
                        super.render(context, mouseX, mouseY, delta);
                    }
                }));
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(BookPasteHotkeys.TOGGLE_FORMAT_MODE);
    }

    @EventBusSubscriber(modid = "bookpaste", value = Dist.CLIENT)
    public static final class Events {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft client = Minecraft.getInstance();
            if (!ScribbleCompat.isDiscardScreen(client.screen)) PasteUndo.retainFor(client.screen);
            BookPasteNetworkingClient.tick(client);
            BookPasteHotkeys.tick(client);
        }

        @SubscribeEvent
        public static void pasteIntoScribble(ScreenEvent.KeyPressed.Pre event) {
            if ((PasteUndo.isShortcut(event.getKeyCode(), event.getModifiers()) && PasteUndo.undo(event.getScreen()))
                    || (BookPasteInputUtil.isPasteShortcut(event.getKeyCode(), event.getModifiers())
                    && ScribbleCompat.isScribbleScreen(event.getScreen()) && ScribbleCompat.handlePaste())) {
                event.setCanceled(true);
            }
        }
    }
}
