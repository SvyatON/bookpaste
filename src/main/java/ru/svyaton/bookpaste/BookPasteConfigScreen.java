package ru.svyaton.bookpaste;

//? if <26.3 {
import org.lwjgl.glfw.GLFW;
//?}

//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;*/
//?}
//? if >=1.21.10 {
//? if <26.1 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
//?}
//?}
//? if >=1.20 {
//? if <1.21.10 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
//?}
//?}
//? if >=1.19 {
//? if <1.20 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;*/
//?}
//?}
//? if <1.19 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;*/
//?}

public final class BookPasteConfigScreen extends Screen {
    private BookPasteConfigLayout layout;
    private final Screen parent;
    private PasteFormatMode formatMode;
    private boolean customBookPages;
    private int maxPages = BookPasteConfigManager.getConfig().maxPages();
    private int rememberedMaxPages = this.maxPages == 100
            ? BookPasteConfigManager.getConfig().lastCustomMaxPages() : this.maxPages;
    //? if >=26.1 {
    /*private net.minecraft.client.gui.components.EditBox pageLimitField;
    private Button doneButton;
    private Button pagesButton;
    private boolean remoteServer;*/
    //?}
    //? if >=26.1 {
    /*private Button keyBindingButton;*/
    //?}
    //? if <26.1 {
    private ButtonWidget keyBindingButton;
    //?}
//? if <26.1 {
    private net.minecraft.client.gui.widget.TextFieldWidget pageLimitField;
    private ButtonWidget doneButton;
    private ButtonWidget pagesButton;
    private boolean remoteServer;

    private static Text bookpaste$text(String key, Object... arguments) {
        //? if >=1.19 {
        return Text.translatable(key, arguments);
        //?} else {
        /*return new TranslatableText(key, arguments);*/
        //?}
    }

    private ButtonWidget bookpaste$button(int x, int y, int width, Text text, ButtonWidget.PressAction action) {
        //? if >=1.19.3 {
        return this.bookpaste$addChild(ButtonWidget.builder(text, action).dimensions(x, y, width, 20).build());
        //?} else {
        /*return this.bookpaste$addChild(new ButtonWidget(x, y, width, 20, text, action));*/
        //?}
    }

//?}
//? if <1.20 {
/*private void bookpaste$centered(MatrixStack matrices, Text text, int x, int y, int color) {
    this.textRenderer.drawWithShadow(matrices, text, x - this.textRenderer.getWidth(text) / 2, y, color);
}*/
//?}
    private boolean waitingForKey;
    private int activationKey = -1;
    //? if >=26.1 {
    /*private InputConstants.Key pendingKey;*/
    //?} else {
    private InputUtil.Key pendingKey;
    //?}

    //? if >=1.17 {
    //? if <26.1 {
    private net.minecraft.client.gui.widget.ButtonWidget bookpaste$addChild(net.minecraft.client.gui.widget.ButtonWidget widget) {
        return this.addDrawableChild(widget);
    }

    private void bookpaste$open(Screen screen) {
        //? if >=1.17.1 {
        MinecraftClient.getInstance().setScreen(screen);
        //?} else {
        /*MinecraftClient.getInstance().openScreen(screen);*/
        //?}
    }
    //?}
    //?}
    //? if <1.17 {
    /*private net.minecraft.client.gui.widget.ButtonWidget bookpaste$addChild(net.minecraft.client.gui.widget.ButtonWidget widget) {
        return this.addButton(widget);
    }

    private void bookpaste$open(Screen screen) {
        MinecraftClient.getInstance().openScreen(screen);
    }*/
    //?}

    //? if >=26.1 {
    /*public BookPasteConfigScreen(Screen parent) {
        super(Component.translatable("text.bookpaste.config.title"));
        this.parent = parent;
        this.formatMode = BookPasteConfigManager.getConfig().formatMode();
        this.customBookPages = BookPasteConfigManager.getConfig().customBookPages();
    }*/
    //?}
    //? if >=1.19 {
    //? if <26.1 {
    public BookPasteConfigScreen(Screen parent) {
        super(Text.translatable("text.bookpaste.config.title"));
        this.parent = parent;
        this.formatMode = BookPasteConfigManager.getConfig().formatMode();
        this.customBookPages = BookPasteConfigManager.getConfig().customBookPages();
    }
    //?}
    //?}
    //? if <1.19 {
    /*public BookPasteConfigScreen(Screen parent) {
        super(new TranslatableText("text.bookpaste.config.title"));
        this.parent = parent;
        this.formatMode = BookPasteConfigManager.getConfig().formatMode();
        this.customBookPages = BookPasteConfigManager.getConfig().customBookPages();
    }*/
    //?}

    private void updatePagesButtonVisibility() {
        //? if >=26.4 {
        /*this.pagesButton.setVisible(!this.remoteServer);*/
        //?} else {
        this.pagesButton.visible = !this.remoteServer;
        //?}
    }

    @Override
    protected void init() {
        this.waitingForKey = false;
        this.activationKey = -1;
        boolean wasRemote = this.remoteServer;
        BookPageLimitInfo info = this.currentPageLimit();
        this.remoteServer = info != null;
        if (wasRemote && !this.remoteServer) this.restoreLocalLimit();
        //? if >=26.1 {
        /*this.layout = new BookPasteConfigLayout(this.width, this.height,
                (key, args) -> Component.translatable("text.bookpaste.config." + key, args).getString(), this.getFont()::width);*/
        //?} else {
        this.layout = new BookPasteConfigLayout(this.width, this.height,
                (key, args) -> bookpaste$text("text.bookpaste.config." + key, args).getString(), this.textRenderer::getWidth);
        //?}
        this.layout.updateLimit(info);
        int buttonWidth = this.layout.width;
        int buttonX = this.layout.left;
        int centerButtonWidth = this.layout.halfWidth;
        //? if >=26.1 {
        /*
        String pageLimitText = this.pageLimitField == null || wasRemote
                ? Integer.toString(this.customBookPages ? this.maxPages : 100)
                : this.pageLimitField.getValue();
        if (info != null) pageLimitText = info.value();
        this.pagesButton = this.addRenderableWidget(Button.builder(this.getPageLimitButtonText(), button -> {
            this.togglePageLimit();
        }).pos(buttonX, this.layout.pagesY).size(buttonWidth, 20)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(
                        Component.translatable("text.bookpaste.config.max_pages.description"))).build());
        this.updatePagesButtonVisibility();
        this.pagesButton.active = !this.remoteServer;
        this.pageLimitField = new net.minecraft.client.gui.components.EditBox(this.getFont(),
                this.layout.fieldX, this.layout.limitY, this.layout.fieldWidth, 20,
                Component.translatable(this.remoteServer ? "text.bookpaste.config.max_pages.server_label"
                        : "text.bookpaste.config.max_pages.label"));
        this.pageLimitField.setMaxLength(10);
        this.pageLimitField.setValue(pageLimitText);
        this.pageLimitField.setEditable(!this.remoteServer);
        this.pageLimitField.active = !this.remoteServer;
        this.pageLimitField.setResponder(value -> this.updatePageLimit());
        this.addRenderableWidget(this.pageLimitField);*/
        //?}
//? if <26.1 {

        String pageLimitText = this.pageLimitField == null || wasRemote
                ? Integer.toString(this.customBookPages ? this.maxPages : 100)
                : this.pageLimitField.getText();
        if (info != null) pageLimitText = info.value();
        this.pagesButton = this.bookpaste$button(buttonX, this.layout.pagesY, buttonWidth,
                this.getPageLimitButtonText(), button -> this.togglePageLimit());
        this.updatePagesButtonVisibility();
        this.pagesButton.active = !this.remoteServer;
        this.pageLimitField = new net.minecraft.client.gui.widget.TextFieldWidget(this.textRenderer,
                this.layout.fieldX, this.layout.limitY, this.layout.fieldWidth, 20,
                bookpaste$text(this.remoteServer ? "text.bookpaste.config.max_pages.server_label"
                        : "text.bookpaste.config.max_pages.label"));
        this.pageLimitField.setMaxLength(10);
        this.pageLimitField.setText(pageLimitText);
        this.pageLimitField.setEditable(!this.remoteServer);
        this.pageLimitField.active = !this.remoteServer;
        this.pageLimitField.setChangedListener(value -> this.updatePageLimit());
        //? if >=1.17 {
        this.addDrawableChild(this.pageLimitField);
        //?} else {
        /*this.children.add(this.pageLimitField);*/
        //?}
//?}

        //? if >=26.1 {
        /*this.addRenderableWidget(Button.builder(this.getModeButtonText(), button -> {
            this.formatMode = this.formatMode.next();
            button.setMessage(this.getModeButtonText());
        }).pos(buttonX, this.layout.modeY).size(buttonWidth, 20).build());*/
        //?}
        //? if >=1.19.3 {
        //? if <26.1 {
        this.bookpaste$addChild(ButtonWidget.builder(this.getModeButtonText(), button -> {
            this.formatMode = this.formatMode.next();
            button.setMessage(this.getModeButtonText());
        }).dimensions(buttonX, this.layout.modeY, buttonWidth, 20).build());
        //?}
        //?}
        //? if <1.19.3 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.modeY, buttonWidth, 20, this.getModeButtonText(), button -> {
            this.formatMode = this.formatMode.next();
            button.setMessage(this.getModeButtonText());
        }));*/
        //?}

        //? if >=26.1 {
        /*this.keyBindingButton = this.addRenderableWidget(Button.builder(this.getKeyBindingButtonText(), button -> {
            this.waitingForKey = true;
            this.activationKey = -1;
            button.setMessage(Component.translatable("text.bookpaste.config.hotkey.listening"));
        }).pos(buttonX, this.layout.keyY).size(buttonWidth, 20).build());*/
        //?}
        //? if >=1.19.3 {
        //? if <26.1 {
        this.keyBindingButton = this.bookpaste$addChild(ButtonWidget.builder(this.getKeyBindingButtonText(), button -> {
            this.waitingForKey = true;
            this.activationKey = -1;
            button.setMessage(Text.translatable("text.bookpaste.config.hotkey.listening"));
        }).dimensions(buttonX, this.layout.keyY, buttonWidth, 20).build());
        //?}
        //?}
        //? if <1.19.3 {
        //? if >=1.19 {
        /*this.keyBindingButton = this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.keyY, buttonWidth, 20, this.getKeyBindingButtonText(), button -> {
            this.waitingForKey = true;
            this.activationKey = -1;
            button.setMessage(Text.translatable("text.bookpaste.config.hotkey.listening"));
        }));*/
        //?}
        //? if <1.19 {
        /*this.keyBindingButton = this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.keyY, buttonWidth, 20, this.getKeyBindingButtonText(), button -> {
            this.waitingForKey = true;
            this.activationKey = -1;
            button.setMessage(new TranslatableText("text.bookpaste.config.hotkey.listening"));
        }));*/
        //?}
        //?}

        //? if >=26.1 {
        /*this.addRenderableWidget(Button.builder(Component.translatable("text.bookpaste.config.hotkey.reset"), button -> {
            this.pendingKey = BookPasteHotkeys.TOGGLE_FORMAT_MODE.getDefaultKey();
            this.waitingForKey = false;
            this.updateKeyBindingButtonText();
        }).pos(buttonX, this.layout.actionsY).size(centerButtonWidth, 20).build());*/
        //?}
        //? if >=1.19.3 {
        //? if <26.1 {
        this.bookpaste$addChild(ButtonWidget.builder(Text.translatable("text.bookpaste.config.hotkey.reset"), button -> {
            this.pendingKey = BookPasteHotkeys.TOGGLE_FORMAT_MODE.getDefaultKey();
            this.waitingForKey = false;
            this.updateKeyBindingButtonText();
        }).dimensions(buttonX, this.layout.actionsY, centerButtonWidth, 20).build());
        //?}
        //?}
        //? if <1.19.3 {
        //? if >=1.19 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.actionsY, centerButtonWidth, 20, Text.translatable("text.bookpaste.config.hotkey.reset"), button -> {
            this.pendingKey = BookPasteHotkeys.TOGGLE_FORMAT_MODE.getDefaultKey();
            this.waitingForKey = false;
            this.updateKeyBindingButtonText();
        }));*/
        //?}
        //? if <1.19 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.actionsY, centerButtonWidth, 20, new TranslatableText("text.bookpaste.config.hotkey.reset"), button -> {
            this.pendingKey = BookPasteHotkeys.TOGGLE_FORMAT_MODE.getDefaultKey();
            this.waitingForKey = false;
            this.updateKeyBindingButtonText();
        }));*/
        //?}
        //?}

        //? if >=26.1 {
        /*this.addRenderableWidget(Button.builder(Component.translatable("text.bookpaste.config.hotkey.controls"), button ->
                Minecraft.getInstance().setScreenAndShow(BookPasteHotkeys.createControlsScreen(Minecraft.getInstance(), this))
        ).pos(buttonX + centerButtonWidth + 8, this.layout.actionsY).size(centerButtonWidth, 20).build());*/
        //?}
        //? if >=1.19.3 {
        //? if <26.1 {
        this.bookpaste$addChild(ButtonWidget.builder(Text.translatable("text.bookpaste.config.hotkey.controls"), button ->
                this.bookpaste$open(BookPasteHotkeys.createControlsScreen(MinecraftClient.getInstance(), this))
        ).dimensions(buttonX + centerButtonWidth + 8, this.layout.actionsY, centerButtonWidth, 20).build());
        //?}
        //?}
        //? if <1.19.3 {
        //? if >=1.19 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX + centerButtonWidth + 8, this.layout.actionsY, centerButtonWidth, 20, Text.translatable("text.bookpaste.config.hotkey.controls"), button ->
                this.bookpaste$open(BookPasteHotkeys.createControlsScreen(MinecraftClient.getInstance(), this))
        ));*/
        //?}
        //? if <1.19 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX + centerButtonWidth + 8, this.layout.actionsY, centerButtonWidth, 20, new TranslatableText("text.bookpaste.config.hotkey.controls"), button ->
                this.bookpaste$open(BookPasteHotkeys.createControlsScreen(MinecraftClient.getInstance(), this))
        ));*/
        //?}
        //?}

        //? if >=26.1 {
        /*Button doneButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            if (this.saveConfig()) Minecraft.getInstance().setScreenAndShow(this.parent);
        }).pos(buttonX, this.layout.footerY).size(centerButtonWidth, 20).build());*/
        //?}
        //? if >=1.19.3 {
        //? if <26.1 {
        this.doneButton = this.bookpaste$addChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> {
            if (this.saveConfig()) this.bookpaste$open(this.parent);
        }).dimensions(buttonX, this.layout.footerY, centerButtonWidth, 20).build());
        //?}
        //?}
        //? if <1.19.3 {
        //? if >=1.19 {
        /*this.doneButton = this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.footerY, centerButtonWidth, 20, Text.translatable("gui.done"), button -> {
            if (this.saveConfig()) this.bookpaste$open(this.parent);
        }));*/
        //?}
        //? if <1.19 {
        /*this.doneButton = this.bookpaste$addChild(new ButtonWidget(buttonX, this.layout.footerY, centerButtonWidth, 20, new TranslatableText("gui.done"), button -> {
            if (this.saveConfig()) this.bookpaste$open(this.parent);
        }));*/
        //?}
        //?}

        //? if >=26.1 {
        /*this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button ->
                Minecraft.getInstance().setScreenAndShow(this.parent)
        ).pos(buttonX + centerButtonWidth + 8, this.layout.footerY).size(centerButtonWidth, 20).build());*/
        //?}
        //? if >=1.19.3 {
        //? if <26.1 {
        this.bookpaste$addChild(ButtonWidget.builder(Text.translatable("gui.cancel"), button ->
                this.bookpaste$open(this.parent)
        ).dimensions(buttonX + centerButtonWidth + 8, this.layout.footerY, centerButtonWidth, 20).build());
        //?}
        //?}
        //? if <1.19.3 {
        //? if >=1.19 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX + centerButtonWidth + 8, this.layout.footerY, centerButtonWidth, 20, Text.translatable("gui.cancel"), button ->
                this.bookpaste$open(this.parent)
        ));*/
        //?}
        //? if <1.19 {
        /*this.bookpaste$addChild(new ButtonWidget(buttonX + centerButtonWidth + 8, this.layout.footerY, centerButtonWidth, 20, new TranslatableText("gui.cancel"), button ->
                this.bookpaste$open(this.parent)
        ));*/
        //?}
        //?}
        //? if >=26.1 {
        /*this.doneButton = doneButton;
        this.updatePageLimit();*/
        //?}
//? if <26.1 {
        this.updatePageLimit();
//?}

    }

    private boolean saveConfig() {
        this.updatePageContext();
        if (this.doneButton == null || !this.doneButton.active) return false;
        if (!BookPasteConfigManager.saveSettings(this.formatMode, this.remoteServer,
                this.maxPages, this.rememberedMaxPages)) {
            //? if >=26.1 {
            /*this.doneButton.setMessage(Component.translatable("text.bookpaste.config.save_failed").withStyle(net.minecraft.ChatFormatting.RED));*/
            //?} else if >=1.19 {
            this.doneButton.setMessage(Text.translatable("text.bookpaste.config.save_failed").formatted(net.minecraft.util.Formatting.RED));
            //?} else {
            /*this.doneButton.setMessage(new TranslatableText("text.bookpaste.config.save_failed").formatted(net.minecraft.util.Formatting.RED));*/
            //?}
            return false;
        }
        if (this.pendingKey != null) {
            //? if >=26.1 {
            /*BookPasteHotkeys.setToggleFormatModeKey(Minecraft.getInstance(), this.pendingKey);*/
            //?} else {
            BookPasteHotkeys.setToggleFormatModeKey(MinecraftClient.getInstance(), this.pendingKey);
            //?}
            this.pendingKey = null;
        }
        //? if >=26.1 {
        /*if (!this.remoteServer) BookPaste.refreshLimits(Minecraft.getInstance().getSingleplayerServer());*/
        //?} else {
        if (!this.remoteServer) BookPaste.refreshLimits(MinecraftClient.getInstance().getServer());
        //?}
        return true;
    }

    private void restoreLocalLimit() {
        BookPasteConfig config = BookPasteConfigManager.getConfig();
        this.maxPages = config.maxPages();
        this.customBookPages = config.customBookPages();
        this.rememberedMaxPages = this.maxPages == 100 ? config.lastCustomMaxPages() : this.maxPages;
    }

    private BookPageLimitInfo currentPageLimit() {
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        Object connection = client.hasSingleplayerServer() ? null : client.getConnection();*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        Object connection = client.isInSingleplayer() ? null : client.getNetworkHandler();
        //?}
        return connection == null ? null : ViaFabricPlusBookLimits.describe(connection);
    }

    private String limitNarration() {
        return this.title.getString() + (this.layout == null ? "" : this.layout.narration());
    }

    //? if >=26.1 {
    /*@Override
    public Component getNarrationMessage() {
        return Component.literal(this.limitNarration());
    }*/
    //?} else if >=1.19 {
    @Override
    public Text getNarratedTitle() {
        return Text.literal(this.limitNarration());
    }
    //?} else if >=1.17 {
    /*@Override
    public Text getNarratedTitle() {
        return new LiteralText(this.limitNarration());
    }*/
    //?} else {
    /*@Override
    public String getNarrationMessage() {
        return this.limitNarration();
    }*/
    //?}

    //? if >=26.1 {
    /*private void togglePageLimit() {
        if (this.remoteServer) return;
        if (this.customBookPages && this.doneButton.active) this.rememberedMaxPages = this.maxPages;
        this.pageLimitField.setValue(Integer.toString(this.customBookPages ? 100 : this.rememberedMaxPages));
        this.updatePageLimit();
    }

    private void updatePageContext() {
        BookPageLimitInfo info = this.currentPageLimit();
        if (!this.layout.updateLimit(info)) return;
        this.remoteServer = info != null;
        if (!this.remoteServer) this.restoreLocalLimit();
        this.updatePagesButtonVisibility();
        this.pageLimitField.setEditable(!this.remoteServer);
        this.pageLimitField.active = !this.remoteServer;
        String value = info != null ? info.value() : Integer.toString(this.customBookPages ? this.maxPages : 100);
        if (!value.equals(this.pageLimitField.getValue())) this.pageLimitField.setValue(value);
        this.updatePageLimit();
    }

    private void updatePageLimit() {
        String value = this.pageLimitField.getValue();
        boolean valid = false;
        if (value.matches("[0-9]+")) {
            try {
                this.maxPages = Integer.parseInt(value);
                valid = true;
            } catch (NumberFormatException ignored) {
            }
        }
        if (valid) this.customBookPages = this.maxPages != 100;
        if (this.pagesButton != null) {
            this.pagesButton.setMessage(this.getPageLimitButtonText());
            this.pagesButton.active = !this.remoteServer;
        }
        this.pageLimitField.setTextColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
        this.pageLimitField.setTooltip(net.minecraft.client.gui.components.Tooltip.create(
                Component.translatable(this.remoteServer ? "text.bookpaste.config.max_pages.server_description"
                        : valid ? "text.bookpaste.config.max_pages.description"
                        : "text.bookpaste.config.max_pages.invalid")));
        if (this.doneButton != null) {
            this.doneButton.active = valid;
        }
    }*/
    //?}

//? if <26.1 {
    private void togglePageLimit() {
        if (this.remoteServer) return;
        if (this.customBookPages && this.doneButton.active) this.rememberedMaxPages = this.maxPages;
        this.pageLimitField.setText(Integer.toString(this.customBookPages ? 100 : this.rememberedMaxPages));
        this.updatePageLimit();
    }

    private void updatePageContext() {
        BookPageLimitInfo info = this.currentPageLimit();
        if (!this.layout.updateLimit(info)) return;
        this.remoteServer = info != null;
        if (!this.remoteServer) this.restoreLocalLimit();
        this.updatePagesButtonVisibility();
        this.pageLimitField.setEditable(!this.remoteServer);
        this.pageLimitField.active = !this.remoteServer;
        String value = info != null ? info.value() : Integer.toString(this.customBookPages ? this.maxPages : 100);
        if (!value.equals(this.pageLimitField.getText())) this.pageLimitField.setText(value);
        this.updatePageLimit();
    }

    private void updatePageLimit() {
        String value = this.pageLimitField.getText();
        boolean valid = false;
        if (value.matches("[0-9]+")) {
            try {
                this.maxPages = Integer.parseInt(value);
                valid = true;
            } catch (NumberFormatException ignored) {
            }
        }
        if (valid) this.customBookPages = this.maxPages != 100;
        if (this.pagesButton != null) {
            this.pagesButton.setMessage(this.getPageLimitButtonText());
            this.pagesButton.active = !this.remoteServer;
        }
        this.pageLimitField.setEditableColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
//? if >=1.19.4 {
        this.pageLimitField.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(
                bookpaste$text(this.remoteServer ? "text.bookpaste.config.max_pages.server_description"
                        : valid ? "text.bookpaste.config.max_pages.description"
                        : "text.bookpaste.config.max_pages.invalid")));

//?}
        if (this.doneButton != null) {
            this.doneButton.active = valid;
        }
    }
//?}
    //? if >=26.1 {
    /*private void extractLabels(GuiGraphicsExtractor extractor) {
        extractor.centeredText(this.getFont(), this.getTitle(), this.width / 2, 8, 0xFFFFFFFF);
        for (BookPasteConfigLayout.Label label : this.layout.labels) {
            extractor.centeredText(this.getFont(), Component.literal(label.text), label.x, label.y, label.color);
        }
    }*/
    //?}
    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor extractor) {
        this.extractLabels(extractor);
        super.extractRenderState(extractor);
    }*/
    //?} else if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        this.extractLabels(extractor);
        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }*/
    //?} else if >=1.20 {
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        //? if <1.20.4 {
        /*this.renderBackground(context);*/
        //?}
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFFFF);
        for (BookPasteConfigLayout.Label label : this.layout.labels) {
            context.drawCenteredTextWithShadow(this.textRenderer, label.text, label.x, label.y, label.color);
        }
    }
    //?} else {
    /*@Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        this.bookpaste$centered(matrices, this.title, this.width / 2, 8, 0xFFFFFFFF);
        for (BookPasteConfigLayout.Label label : this.layout.labels) {
            this.textRenderer.drawWithShadow(matrices, label.text,
                    label.x - this.textRenderer.getWidth(label.text) / 2, label.y, label.color);
        }
        super.render(matrices, mouseX, mouseY, delta);
        //? if <1.17 {
        this.pageLimitField.render(matrices, mouseX, mouseY, delta);
        //?}
    }*/
    //?}

    @Override
    public void tick() {
        super.tick();
        //? if >=26.1 {
        /*if (this.pageLimitField != null) this.updatePageContext();*/
        //?}
//? if <26.1 {
        if (this.pageLimitField != null) this.updatePageContext();
//?}
    }

    //? if >=26.1 {
    /*@Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (!this.waitingForKey) return super.mouseClicked(event, doubleClick);
        this.handleMouseBindingChange(event.button());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (this.waitingForKey) return this.handleKeyBindingChange(input.key());
        boolean handled = super.keyPressed(input);
        if (this.waitingForKey) this.activationKey = input.key();
        return handled;
    }

    @Override
    public boolean keyReleased(KeyEvent input) {
        if (input.key() == this.activationKey) this.activationKey = -1;
        return super.keyReleased(input);
    }*/
    //?} else if >=1.21.9 {
    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click event, boolean doubleClick) {
        if (!this.waitingForKey) return super.mouseClicked(event, doubleClick);
        this.handleMouseBindingChange(event.button());
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (this.waitingForKey) return this.handleKeyBindingChange(input.key());
        boolean handled = super.keyPressed(input);
        if (this.waitingForKey) this.activationKey = input.key();
        return handled;
    }

    @Override
    public boolean keyReleased(KeyInput input) {
        if (input.key() == this.activationKey) this.activationKey = -1;
        return super.keyReleased(input);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!this.waitingForKey) return super.mouseClicked(x, y, button);
        this.handleMouseBindingChange(button);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scancode, int modifiers) {
        if (this.waitingForKey) return this.handleKeyBindingChange(keyCode);
        boolean handled = super.keyPressed(keyCode, scancode, modifiers);
        if (this.waitingForKey) this.activationKey = keyCode;
        return handled;
    }

    @Override
    public boolean keyReleased(int keyCode, int scancode, int modifiers) {
        if (keyCode == this.activationKey) this.activationKey = -1;
        return super.keyReleased(keyCode, scancode, modifiers);
    }*/
    //?}

    //? if >=26.1 {
    /*@Override
    public void onClose() {
        this.waitingForKey = false;
        Minecraft.getInstance().setScreenAndShow(this.parent);
    }*/
    //?}
    //? if >=1.18.2 {
    //? if <26.1 {
    @Override
    public void close() {
        this.waitingForKey = false;
        this.bookpaste$open(this.parent);
    }
    //?}
    //?}
    //? if <1.18.2 {
    /*@Override
    public void onClose() {
        this.waitingForKey = false;
        this.bookpaste$open(this.parent);
    }*/
    //?}

    //? if >=26.1 {
    /*private Component getModeButtonText() {
        return Component.translatable("text.bookpaste.config.mode.button",
                Component.translatable("text.bookpaste.config.mode." + this.formatMode.id()));
    }*/
    //?}
    //? if >=1.19 {
    //? if <26.1 {
    private Text getModeButtonText() {
        return Text.translatable("text.bookpaste.config.mode.button",
                Text.translatable("text.bookpaste.config.mode." + this.formatMode.id()));
    }
    //?}
    //?}
    //? if <1.19 {
    /*private Text getModeButtonText() {
        return new TranslatableText("text.bookpaste.config.mode.button",
                new TranslatableText("text.bookpaste.config.mode." + this.formatMode.id()));
    }*/
    //?}

    //? if >=26.1 {
    /*private Component getKeyBindingButtonText() {
        return Component.translatable("text.bookpaste.config.hotkey.button",
                this.pendingKey == null ? BookPasteHotkeys.TOGGLE_FORMAT_MODE.getTranslatedKeyMessage() : this.pendingKey.getDisplayName());
    }*/
    //?}
    //? if >=1.19 {
    //? if <26.1 {
    private Text getKeyBindingButtonText() {
        return Text.translatable("text.bookpaste.config.hotkey.button",
                this.pendingKey == null ? BookPasteHotkeys.TOGGLE_FORMAT_MODE.getBoundKeyLocalizedText() : this.pendingKey.getLocalizedText());
    }
    //?}
    //?}
    //? if <1.19 {
    /*private Text getKeyBindingButtonText() {
        return new TranslatableText("text.bookpaste.config.hotkey.button",
                this.pendingKey == null ? BookPasteHotkeys.TOGGLE_FORMAT_MODE.getBoundKeyLocalizedText() : this.pendingKey.getLocalizedText());
    }*/
    //?}

    //? if >=26.1 {
    /*private Component getPageLimitButtonText() {
        return Component.translatable("text.bookpaste.config.pages.custom_button",
                Component.translatable(this.customBookPages ? "gui.yes" : "gui.no"));
    }*/
    //?}

//? if <26.1 {
private Text getPageLimitButtonText() {
        return bookpaste$text("text.bookpaste.config.pages.custom_button",
                bookpaste$text(this.customBookPages ? "gui.yes" : "gui.no"));
    }
//?}
    private void updateKeyBindingButtonText() {
        if (this.keyBindingButton != null) {
            this.keyBindingButton.setMessage(this.getKeyBindingButtonText());
        }
    }

    private boolean handleKeyBindingChange(int keyCode) {
        if (keyCode <= 0 || keyCode == this.activationKey) return true;
        //? if >=26.1 {
        /*if (keyCode == InputConstants.KEY_ESCAPE) {*/
        //?}
        //? if >=1.17.1 {
        //? if <26.1 {
        if (keyCode == InputUtil.GLFW_KEY_ESCAPE) {
        //?}
        //?}
        //? if <1.17.1 {
        //? if <26.1 {
        /*if (keyCode == GLFW.GLFW_KEY_ESCAPE) {*/
        //?}
        //?}
            this.waitingForKey = false;
            this.activationKey = -1;
            this.updateKeyBindingButtonText();
            return true;
        }

        //? if >=26.4 {
        /*this.pendingKey = InputConstants.Type.KEYBOARD.getOrCreate(keyCode);*/
        //?} else if >=26.1 {
        /*this.pendingKey = InputConstants.getKey(new KeyEvent(keyCode, 0, 0));*/
        //?}
        //? if <26.1 {
        this.pendingKey = InputUtil.Type.KEYSYM.createFromCode(keyCode);
        //?}
        this.waitingForKey = false;
        this.activationKey = -1;
        this.updateKeyBindingButtonText();
        return true;
    }

    private void handleMouseBindingChange(int button) {
        //? if >=26.1 {
        /*this.pendingKey = InputConstants.Type.MOUSE.getOrCreate(button);*/
        //?}
        //? if <26.1 {
        this.pendingKey = InputUtil.Type.MOUSE.createFromCode(button);
        //?}
        this.waitingForKey = false;
        this.activationKey = -1;
        this.updateKeyBindingButtonText();
    }
}
