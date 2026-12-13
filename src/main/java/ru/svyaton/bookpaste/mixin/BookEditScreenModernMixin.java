package ru.svyaton.bookpaste.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;*/
//?}
//? if >=1.21.9 {
//? if <26.1 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
//?}
//?}
//? if >=1.21.6 {
//? if <1.21.9 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;*/
//?}
//?}
//? if >=1.19 {
//? if <1.21.6 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;*/
//?}
//?}
//? if <1.19 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;*/
//?}
//? if <1.21.6 {
/*import net.minecraft.client.util.SelectionManager;*/
//?}
import ru.svyaton.bookpaste.BookPasteBookEditAccess;
import ru.svyaton.bookpaste.BookPasteInputUtil;
import ru.svyaton.bookpaste.BookPasteMessages;
import ru.svyaton.bookpaste.BookPasteScreenHandler;
import ru.svyaton.bookpaste.PasteHelper;
import ru.svyaton.bookpaste.PasteUndo;
import ru.svyaton.bookpaste.BookPagePolicy;
import ru.svyaton.bookpaste.EditorSelection;
import ru.svyaton.bookpaste.CursorPaste;
import ru.svyaton.bookpaste.FabricEditorSelection;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class BookEditScreenModernMixin implements BookPasteScreenHandler, BookPasteBookEditAccess {
    @Unique
    private static final int BOOKPASTE_PAGE_WIDTH = 114;

    @Unique
    private static final int BOOKPASTE_PAGE_HEIGHT = 128;

    @Unique
    private int bookpaste$pageTextLimit = BookPasteBookLimits.MAX_PAGE_LENGTH;

    @Shadow
    private int currentPage;

    @Shadow
    private List<String> pages;

    //? if <1.16.2 {
    /*@Shadow @Final
    private SelectionManager field_24269;*/
    //?} else if <1.21.6 {
    /*@Shadow @Final
    private SelectionManager currentPageSelectionManager;*/
    //?}

    //? if >=26.1 {
    /*@Shadow
    private Player owner;

    @Shadow
    private MultiLineEditBox page;*/
    //?}
    //? if >=1.21.9 {
    //? if <26.1 {
    @Shadow
    private PlayerEntity player;

    @Shadow
    private EditBoxWidget editBox;
    //?}
    //?}
    //? if >=26.1 {
    /*@Shadow
    private void updatePageContent() {
    }

    @Shadow
    private void updateButtonVisibility() {
    }*/
    //?}
    //? if >=1.21.6 && <26.1 {
    //? if <1.21.9 {
    /*@Shadow
    private PlayerEntity player;

    @Shadow
    private EditBoxWidget editBox;*/
    //?}
    //?}
    //? if <1.21.6 {
    /*@Shadow
    private PlayerEntity player;

    @Shadow
    private boolean dirty;

    @Shadow
    private boolean signing;

    @Shadow
    private String getCurrentPageContent() {
        throw new AssertionError();
    }

    @Shadow
    private void setPageContent(String content) {
    }

    @Shadow
    private void invalidatePageContent() {
    }

    @Shadow
    private void updateButtons() {
    }*/
    //?}

    //? if <1.16.2 {
    /*@Shadow
    private void method_27872() {
    }

    @Unique
    private void bookpaste$refreshLegacyPage() {
        this.method_27872();
    }*/
    //?} else if <1.21.6 {
    /*@Shadow
    private void changePage() {
    }

    @Unique
    private void bookpaste$refreshLegacyPage() {
        this.changePage();
    }*/
    //?}

    //? if >=1.21.6 && <26.1 {
    @Shadow
    private void updatePage() {
    }

    @Shadow
    private void updatePreviousPageButtonVisibility() {
    }
    //?}

    //? if >=26.1 {
    /*@Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if ((BookPasteInputUtil.isUndoShortcut(input) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(input) && bookpaste$handleLargePaste())) {
            cir.setReturnValue(true);
        }
    }*/
    //?}
    //? if >=1.21.9 {
    //? if <26.1 {
    @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyInput;)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        if ((BookPasteInputUtil.isUndoShortcut(input) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(input) && bookpaste$handleLargePaste())) {
            cir.setReturnValue(true);
        }
    }
    //?}
    //?}
    //? if <1.21.6 {
    /*@Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (!this.signing && ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers) && bookpaste$handleLargePaste()))) {
            cir.setReturnValue(true);
        }
    }*/
    //?}

    //? if >=1.21.6 && <1.21.9 {
    /*@Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers) && bookpaste$handleLargePaste())) {
            cir.setReturnValue(true);
        }
    }*/
    //?}

    @Override
    public boolean bookpaste$handleLargePaste() {
        if (!BookPasteMessages.checkBookPageLimit(Math.max(this.currentPage + 1, BookPagePolicy.effectiveCount(this.pages)))) {
            return true;
        }
        if (ru.svyaton.bookpaste.ScribbleCompat.handlePaste()) return true;
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        String clipboard = client.keyboardHandler.getClipboard();*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        String clipboard = client.keyboard.getClipboard();
        //?}
        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        //? if >=26.1 {
        /*PasteResult result = bookpaste$fillBook(clipboard, client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard);*/
        //?} else {
        PasteResult result = bookpaste$fillBook(clipboard, client.keyboard::getClipboard, client.keyboard::setClipboard);
        //?}
        if (!result.clipboardUpdated()) return true;
        if (!result.handled()) {
            return false;
        }

        BookPasteMessages.show(client, bookpaste$createStatusMessage(result, client));

        return true;
    }

    @Unique
    private PasteResult bookpaste$fillBook(String clipboard, Supplier<String> readClipboard, Consumer<String> writeClipboard) {
        if (this.pages.isEmpty()) {
            return new PasteResult(false, clipboard, 0);
        }

        List<String> before = bookpaste$snapshotPages();
        List<String> workingPages = new ArrayList<>(before);
        int beforePage = this.currentPage;
        int cap = BookPasteBookLimits.pageLimit();
        this.bookpaste$pageTextLimit = BookPasteBookLimits.pageLengthLimit();
        EditorSelection selection = bookpaste$selection();
        int caret = selection.bookpaste$cursor();
        int anchor = selection.bookpaste$anchor();
        CursorPaste.Result result = CursorPaste.insertBook(workingPages, beforePage, caret, anchor,
                PasteHelper.normalizeClipboard(clipboard), cap, PasteHelper.withPageLengthHint(clipboard, this::bookpaste$fitsOnPage));
        if (result.used == 0) return new PasteResult(true, clipboard, 0);

        if (!before.equals(workingPages)) {
            bookpaste$setPagesAndCurrentPage(workingPages, beforePage + result.cursorPart);
        }
        bookpaste$selection().bookpaste$setSelection(result.offset, result.offset);
        //? if <1.21.6 {
        /*this.invalidatePageContent();*/
        //?}
        List<String> after = bookpaste$snapshotPages();
        boolean updated = PasteUndo.completePaste(this, clipboard, result.remaining, readClipboard, writeClipboard, () -> {
            if (bookpaste$isSigning() || !BookPagePolicy.fits(before, BookPasteBookLimits.pageLimit())
                    || !PasteUndo.samePages(after, bookpaste$snapshotPages())) return false;
            if (this.currentPage != beforePage || !after.equals(before) || this.pages.size() != before.size()) {
                bookpaste$setPagesAndCurrentPage(before, beforePage);
            }
            bookpaste$selection().bookpaste$setSelection(caret, anchor);
            //? if <1.21.6 {
            /*this.invalidatePageContent();*/
            //?}
            return true;
        });
        return new PasteResult(true, result.remaining, result.used, updated);
    }

    @Override
    public EditorSelection bookpaste$selection() {
        //? if >=26.1 {
        /*return FabricEditorSelection.multiline(this.page);*/
        //?} else if >=1.21.6 {
        return FabricEditorSelection.multiline(this.editBox);
        //?} else if <1.16.2 {
        /*return EditorSelection.of(field_24269::getSelectionStart, field_24269::getSelectionEnd, field_24269::method_27548);*/
        //?} else {
        /*return EditorSelection.of(currentPageSelectionManager::getSelectionStart, currentPageSelectionManager::getSelectionEnd,
                currentPageSelectionManager::setSelection);*/
        //?}
    }

    @Unique
    private List<String> bookpaste$snapshotPages() {
        List<String> snapshot = new ArrayList<>(this.pages);
        //? if >=26.1 {
        /*snapshot.set(this.currentPage, this.page.getValue());*/
        //?}
        //? if >=1.21.6 {
        //? if <26.1 {
        snapshot.set(this.currentPage, this.editBox.getText());
        //?}
        //?}
        //? if <1.21.6 {
        /*String currentContent = this.getCurrentPageContent();
        snapshot.set(this.currentPage, currentContent == null ? "" : currentContent);*/
        //?}

        return snapshot;
    }

    @Unique
    private boolean bookpaste$fitsOnPage(String candidate) {
        if (candidate.length() > this.bookpaste$pageTextLimit) {
            return false;
        }

        if (candidate.isEmpty()) {
            return true;
        }

        int newline = candidate.indexOf('\n');
        if (newline >= 0 && candidate.indexOf('\u00a7') < 0) {
            int lineBreaks = 0;
            while (newline >= 0) {
                if (++lineBreaks > BOOKPASTE_PAGE_HEIGHT / 9) return false;
                newline = candidate.indexOf('\n', newline + 1);
            }
        }

        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        return client.font.wordWrapHeight(Component.literal(candidate), BOOKPASTE_PAGE_WIDTH) <= BOOKPASTE_PAGE_HEIGHT;*/
        //?}
        //? if >=1.19 {
        //? if <26.1 {
        MinecraftClient client = MinecraftClient.getInstance();
        //? if <1.19.3 {
        /*
        return client.textRenderer.getWrappedLinesHeight(candidate, BOOKPASTE_PAGE_WIDTH) <= BOOKPASTE_PAGE_HEIGHT;*/
        //?} else {
        return client.textRenderer.getWrappedLinesHeight(Text.literal(candidate), BOOKPASTE_PAGE_WIDTH) <= BOOKPASTE_PAGE_HEIGHT;
        //?}
        //?}
        //?}
        //? if <1.19 {
        /*MinecraftClient client = MinecraftClient.getInstance();
        int lineCount = client.textRenderer.getTextHandler().wrapLines(new LiteralText(candidate),
                BOOKPASTE_PAGE_WIDTH, net.minecraft.text.Style.EMPTY).size();
        return lineCount * client.textRenderer.fontHeight <= BOOKPASTE_PAGE_HEIGHT;*/
        //?}
    }

    @Unique
    //? if >=26.1 {
    /*private Component bookpaste$createStatusMessage(PasteResult result, Minecraft client) {
        return PasteHelper.createStatusMessage(result.pagesAdded(), result.remaining(),
                candidate -> bookpaste$fitsOnPage(candidate));
    }*/
    //?} else {
    private Text bookpaste$createStatusMessage(PasteResult result, MinecraftClient client) {
        return PasteHelper.createStatusMessage(result.pagesAdded(), result.remaining(),
                candidate -> bookpaste$fitsOnPage(candidate));
    }
    //?}

    //? if <1.21.6 {
    /*@Override
    public boolean bookpaste$isSigning() {
        return this.signing;
    }*/
    //?}

    @Override
    public List<String> bookpaste$getPages() {
        return this.pages;
    }

    @Override
    public int bookpaste$getCurrentPage() {
        return this.currentPage;
    }

    @Override
    public void bookpaste$setPagesAndCurrentPage(List<String> pages, int currentPage) {
        this.pages.clear();
        this.pages.addAll(pages);
        this.currentPage = currentPage;
        //? if <1.21.6 {
        /*this.dirty = true;
        this.setPageContent(this.pages.get(this.currentPage));
        this.bookpaste$refreshLegacyPage();
        this.updateButtons();*/
        //?}
        //? if >=26.1 {
        /*this.updatePageContent();
        this.updateButtonVisibility();*/
        //?}
        //? if >=1.21.6 && <26.1 {
        this.updatePage();
        this.updatePreviousPageButtonVisibility();
        //?}
    }

    //? if >=26.1 {
    /*@Override
    public Player bookpaste$getPlayer() {
        return this.owner;
    }*/
    //?} else {
    @Override
    public PlayerEntity bookpaste$getPlayer() {
        return this.player;
    }
    //?}

    @Unique
    private static final class PasteResult {
        private final boolean handled;
        private final String remaining;
        private final int pagesAdded;
        private final boolean clipboardUpdated;

        private PasteResult(boolean handled, String remaining, int pagesAdded) {
            this(handled, remaining, pagesAdded, true);
        }

        private PasteResult(boolean handled, String remaining, int pagesAdded, boolean clipboardUpdated) {
            this.clipboardUpdated = clipboardUpdated;
            this.handled = handled;
            this.remaining = remaining;
            this.pagesAdded = pagesAdded;
        }

        public boolean clipboardUpdated() {
            return this.clipboardUpdated;
        }

        public boolean handled() {
            return this.handled;
        }

        public String remaining() {
            return this.remaining;
        }

        public int pagesAdded() {
            return this.pagesAdded;
        }
    }
}
