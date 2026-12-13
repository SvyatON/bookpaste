package ru.svyaton.bookpaste;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.fml.ModList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import java.lang.reflect.Proxy;

@EventBusSubscriber(modid = "bookpaste", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BookPasteClient {
    static void showWarning(Minecraft client, Component message) {
        client.getToasts().addToast(SystemToast.multiline(client,
                new SystemToast.SystemToastId(3000L), Component.literal("BookPaste"), message));
    }

    static Screen controls(Minecraft client, Screen parent) {
        return new ControlsScreen(parent, client.options);
    }

    static boolean isControls(Screen screen) {
        return screen instanceof ControlsScreen || screen instanceof KeyBindsScreen;
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        ModList.get().getModContainerById("bookpaste").orElseThrow().registerExtensionPoint(
                IConfigScreenFactory.class, createScreenFactory());
    }

    private static IConfigScreenFactory createScreenFactory() {
        return (IConfigScreenFactory) Proxy.newProxyInstance(IConfigScreenFactory.class.getClassLoader(),
                new Class<?>[]{IConfigScreenFactory.class}, (proxy, method, arguments) -> switch (method.getName()) {
                    case "createScreen" -> new BookPasteConfigScreen((Screen) arguments[1]);
                    case "toString" -> "BookPaste settings";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(BookPasteHotkeys.TOGGLE_FORMAT_MODE);
    }

    @EventBusSubscriber(modid = "bookpaste", value = Dist.CLIENT)
    public static final class Events {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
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
