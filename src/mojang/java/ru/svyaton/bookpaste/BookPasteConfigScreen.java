package ru.svyaton.bookpaste;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BookPasteConfigScreen extends Screen {
    private BookPasteConfigLayout layout;
    private final Screen parent;
    private PasteFormatMode formatMode;
    private boolean customBookPages;
    private int maxPages = BookPasteConfigManager.getConfig().maxPages();
    private int rememberedMaxPages = this.maxPages == 100
            ? BookPasteConfigManager.getConfig().lastCustomMaxPages() : this.maxPages;

    private Button keyBindingButton;

    private net.minecraft.client.gui.components.EditBox pageLimitField;
    private Button doneButton;
    private Button pagesButton;
    private boolean remoteServer;

    private static Component bookpaste$text(String key, Object... arguments) {
        return Component.translatable(key, arguments);
    }

    private Button bookpaste$button(int x, int y, int width, Component text, Button.OnPress action) {
        return this.bookpaste$addChild(Button.builder(text, action).bounds(x, y, width, 20).build());
    }

    private boolean waitingForKey;
    private int activationKey = -1;
    private InputConstants.Key pendingKey;

    private net.minecraft.client.gui.components.Button bookpaste$addChild(net.minecraft.client.gui.components.Button widget) {
        return this.addRenderableWidget(widget);
    }

    private void bookpaste$open(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    public BookPasteConfigScreen(Screen parent) {
        super(Component.translatable("text.bookpaste.config.title"));
        this.parent = parent;
        this.formatMode = BookPasteConfigManager.getConfig().formatMode();
        this.customBookPages = BookPasteConfigManager.getConfig().customBookPages();
    }

    @Override
    protected void init() {
        this.waitingForKey = false;
        this.activationKey = -1;
        boolean wasRemote = this.remoteServer;
        BookPageLimitInfo info = this.currentPageLimit();
        this.remoteServer = info != null;
        if (wasRemote && !this.remoteServer) this.restoreLocalLimit();
        this.layout = new BookPasteConfigLayout(this.width, this.height,
                (key, args) -> bookpaste$text("text.bookpaste.config." + key, args).getString(), this.font::width);
        this.layout.updateLimit(info);
        int buttonWidth = this.layout.width;
        int buttonX = this.layout.left;
        int centerButtonWidth = this.layout.halfWidth;

        String pageLimitText = this.pageLimitField == null || wasRemote
                ? Integer.toString(this.customBookPages ? this.maxPages : 100)
                : this.pageLimitField.getValue();
        if (info != null) pageLimitText = info.value();
        this.pagesButton = this.bookpaste$button(buttonX, this.layout.pagesY, buttonWidth,
                this.getPageLimitButtonText(), button -> this.togglePageLimit());
        this.pagesButton.visible = !this.remoteServer;
        this.pagesButton.active = !this.remoteServer;
        this.pageLimitField = new net.minecraft.client.gui.components.EditBox(this.font,
                this.layout.fieldX, this.layout.limitY, this.layout.fieldWidth, 20,
                bookpaste$text(this.remoteServer ? "text.bookpaste.config.max_pages.server_label"
                        : "text.bookpaste.config.max_pages.label"));
        this.pageLimitField.setMaxLength(10);
        this.pageLimitField.setValue(pageLimitText);
        this.pageLimitField.setEditable(!this.remoteServer);
        this.pageLimitField.active = !this.remoteServer;
        this.pageLimitField.setResponder(value -> this.updatePageLimit());

        this.addRenderableWidget(this.pageLimitField);

        this.bookpaste$addChild(Button.builder(this.getModeButtonText(), button -> {
            this.formatMode = this.formatMode.next();
            button.setMessage(this.getModeButtonText());
        }).bounds(buttonX, this.layout.modeY, buttonWidth, 20).build());

        this.keyBindingButton = this.bookpaste$addChild(Button.builder(this.getKeyBindingButtonText(), button -> {
            this.waitingForKey = true;
            this.activationKey = -1;
            button.setMessage(Component.translatable("text.bookpaste.config.hotkey.listening"));
        }).bounds(buttonX, this.layout.keyY, buttonWidth, 20).build());

        this.bookpaste$addChild(Button.builder(Component.translatable("text.bookpaste.config.hotkey.reset"), button -> {
            this.pendingKey = BookPasteHotkeys.TOGGLE_FORMAT_MODE.getDefaultKey();
            this.waitingForKey = false;
            this.updateKeyBindingButtonText();
        }).bounds(buttonX, this.layout.actionsY, centerButtonWidth, 20).build());

        this.bookpaste$addChild(Button.builder(Component.translatable("text.bookpaste.config.hotkey.controls"), button ->
                this.bookpaste$open(BookPasteHotkeys.createControlsScreen(Minecraft.getInstance(), this))
        ).bounds(buttonX + centerButtonWidth + 8, this.layout.actionsY, centerButtonWidth, 20).build());

        this.doneButton = this.bookpaste$addChild(Button.builder(Component.translatable("gui.done"), button -> {
            if (this.saveConfig()) this.bookpaste$open(this.parent);
        }).bounds(buttonX, this.layout.footerY, centerButtonWidth, 20).build());

        this.bookpaste$addChild(Button.builder(Component.translatable("gui.cancel"), button ->
                this.bookpaste$open(this.parent)
        ).bounds(buttonX + centerButtonWidth + 8, this.layout.footerY, centerButtonWidth, 20).build());

        this.updatePageLimit();
    }

    private boolean saveConfig() {
        this.updatePageContext();
        if (this.doneButton == null || !this.doneButton.active) return false;
        if (!BookPasteConfigManager.saveSettings(this.formatMode, this.remoteServer,
                this.maxPages, this.rememberedMaxPages)) {
            this.doneButton.setMessage(Component.translatable("text.bookpaste.config.save_failed")
                    .withStyle(net.minecraft.ChatFormatting.RED));
            return false;
        }
        if (this.pendingKey != null) {
            BookPasteHotkeys.setToggleFormatModeKey(Minecraft.getInstance(), this.pendingKey);
            this.pendingKey = null;
        }

        if (!this.remoteServer) BookPaste.refreshLimits(Minecraft.getInstance().getSingleplayerServer());
        return true;
    }

    private void restoreLocalLimit() {
        BookPasteConfig config = BookPasteConfigManager.getConfig();
        this.maxPages = config.maxPages();
        this.customBookPages = config.customBookPages();
        this.rememberedMaxPages = this.maxPages == 100 ? config.lastCustomMaxPages() : this.maxPages;
    }

    private BookPageLimitInfo currentPageLimit() {
        Minecraft client = Minecraft.getInstance();
        Object connection = client.isLocalServer() ? null : client.getConnection();
        return connection == null ? null : new BookPageLimitInfo(connection, BookPasteBookLimits.pageLimit());
    }

    private String limitNarration() {
        return this.title.getString() + (this.layout == null ? "" : this.layout.narration());
    }

    @Override
    public Component getNarrationMessage() {
        return Component.literal(this.limitNarration());
    }

    private void togglePageLimit() {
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
        this.pagesButton.visible = !this.remoteServer;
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
                bookpaste$text(this.remoteServer ? "text.bookpaste.config.max_pages.server_description"
                        : valid ? "text.bookpaste.config.max_pages.description"
                        : "text.bookpaste.config.max_pages.invalid")));

        if (this.doneButton != null) {
            this.doneButton.active = valid;
        }
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {

        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
        for (BookPasteConfigLayout.Label label : this.layout.labels) {
            context.drawCenteredString(this.font, label.text, label.x, label.y, label.color);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.pageLimitField != null) this.updatePageContext();
    }

    @Override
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
    }

    @Override
    public void onClose() {
        this.waitingForKey = false;
        this.bookpaste$open(this.parent);
    }

    private Component getModeButtonText() {
        return Component.translatable("text.bookpaste.config.mode.button",
                Component.translatable("text.bookpaste.config.mode." + this.formatMode.id()));
    }

    private Component getKeyBindingButtonText() {
        return Component.translatable("text.bookpaste.config.hotkey.button",
                this.pendingKey == null ? BookPasteHotkeys.TOGGLE_FORMAT_MODE.getTranslatedKeyMessage() : this.pendingKey.getDisplayName());
    }

private Component getPageLimitButtonText() {
        return bookpaste$text("text.bookpaste.config.pages.custom_button",
                bookpaste$text(this.customBookPages ? "gui.yes" : "gui.no"));
    }

    private void updateKeyBindingButtonText() {
        if (this.keyBindingButton != null) {
            this.keyBindingButton.setMessage(this.getKeyBindingButtonText());
        }
    }

    private boolean handleKeyBindingChange(int keyCode) {
        if (keyCode <= 0 || keyCode == this.activationKey) return true;

        if (keyCode == InputConstants.KEY_ESCAPE) {

            this.waitingForKey = false;
            this.activationKey = -1;
            this.updateKeyBindingButtonText();
            return true;
        }

        this.pendingKey = InputConstants.Type.KEYSYM.getOrCreate(keyCode);

        this.waitingForKey = false;
        this.activationKey = -1;
        this.updateKeyBindingButtonText();
        return true;
    }

    private void handleMouseBindingChange(int button) {

        this.pendingKey = InputConstants.Type.MOUSE.getOrCreate(button);

        this.waitingForKey = false;
        this.activationKey = -1;
        this.updateKeyBindingButtonText();
    }
}
