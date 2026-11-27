package ru.svyaton.bookpaste.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ru.svyaton.bookpaste.BookPasteBookEditAccess;
import ru.svyaton.bookpaste.BookPasteInputUtil;
import ru.svyaton.bookpaste.BookPasteMessages;
import ru.svyaton.bookpaste.BookPasteScreenHandler;
import ru.svyaton.bookpaste.PasteHelper;
import ru.svyaton.bookpaste.PasteUndo;
import ru.svyaton.bookpaste.EditorSelection;
import ru.svyaton.bookpaste.CursorPaste;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class BookEditScreenModernMixin implements BookPasteScreenHandler, BookPasteBookEditAccess {
    @Unique
    private static final int BOOKPASTE_PAGE_WIDTH = 114;

    @Unique
    private static final int BOOKPASTE_PAGE_HEIGHT = 128;

    @Shadow
    private int currentPage;

    @Shadow
    private List<String> pages;

    @Shadow @Final
    private TextFieldHelper pageEdit;

    @Shadow
    private Player owner;

    @Shadow
    private boolean isModified;

    @Shadow
    private boolean isSigning;

    @Shadow
    private String getCurrentPageText() {
        throw new AssertionError();
    }

    @Shadow
    private void setCurrentPageText(String content) {
    }

    @Shadow
    private void clearDisplayCacheAfterPageChange() {
    }

    @Shadow
    private void updateButtonVisibility() {
    }

    @Shadow
    private void saveChanges(boolean sign) {
    }

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (!this.isSigning && ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers) && bookpaste$handleLargePaste()))) {
            cir.setReturnValue(true);
        }
    }

    @Override
    public boolean bookpaste$handleLargePaste() {
        if (!BookPasteMessages.checkBookPageLimit(this.pages.size())) {
            return true;
        }
        if (ru.svyaton.bookpaste.ScribbleCompat.handlePaste()) return true;

        Minecraft client = Minecraft.getInstance();
        String clipboard = client.keyboardHandler.getClipboard();

        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        PasteResult result = bookpaste$fillBook(clipboard, client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard);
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
        EditorSelection selection = bookpaste$selection();
        int caret = selection.bookpaste$cursor();
        int anchor = selection.bookpaste$anchor();
        int emptyAfter = CursorPaste.emptyPagesAfter(workingPages, beforePage);
        int slots = BookPasteBookLimits.pageLimit() - (workingPages.size() - 1 - emptyAfter);
        CursorPaste.Result result = CursorPaste.insert(workingPages.get(beforePage), caret, anchor, PasteHelper.normalizeClipboard(clipboard),
                slots, this::bookpaste$fitsOnPage, PasteHelper::buildPage);
        if (result.used == 0) return new PasteResult(true, clipboard, 0);

        CursorPaste.replacePage(workingPages, beforePage, emptyAfter, result.parts);
        if (!before.equals(workingPages)) {
            bookpaste$applyCursorPaste(workingPages, beforePage + result.cursorPart);
        }
        bookpaste$selection().bookpaste$setSelection(result.offset, result.offset);
        List<String> after = bookpaste$snapshotPages();
        PasteUndo.completePaste(this, clipboard, result.remaining, readClipboard, writeClipboard, () -> {
            if (bookpaste$isSigning() || before.size() > BookPasteBookLimits.pageLimit()
                    || !after.equals(bookpaste$snapshotPages())) return false;
            if (this.currentPage != beforePage || !after.equals(before)) bookpaste$applyCursorPaste(before, beforePage);
            bookpaste$selection().bookpaste$setSelection(caret, anchor);
            return true;
        });
        return new PasteResult(true, result.remaining, result.used);
    }

    @Unique
    private void bookpaste$applyCursorPaste(List<String> pages, int targetPage) {
        bookpaste$setPagesAndCurrentPage(pages, targetPage);
        if (this.pages.size() < pages.size()) {
            this.pages.addAll(pages.subList(this.pages.size(), pages.size()));
        }
    }

    @Override
    public EditorSelection bookpaste$selection() {
        return EditorSelection.of(pageEdit::getCursorPos, pageEdit::getSelectionPos, pageEdit::setSelectionRange);
    }

    @Unique
    private List<String> bookpaste$snapshotPages() {
        List<String> snapshot = new ArrayList<>(this.pages);

        String currentContent = this.getCurrentPageText();
        snapshot.set(this.currentPage, currentContent == null ? "" : currentContent);

        return snapshot;
    }

    @Unique
    private boolean bookpaste$fitsOnPage(String candidate) {
        if (candidate.length() > 1024) {
            return false;
        }

        if (candidate.isEmpty()) {
            return true;
        }

        Minecraft client = Minecraft.getInstance();
        int lineCount = client.font.split(Component.literal(candidate), BOOKPASTE_PAGE_WIDTH).size();
        return lineCount * client.font.lineHeight <= BOOKPASTE_PAGE_HEIGHT;
    }

    @Unique

    private Component bookpaste$createStatusMessage(PasteResult result, Minecraft client) {
        return PasteHelper.createStatusMessage(result.pagesAdded(), result.remaining(),
                candidate -> bookpaste$fitsOnPage(candidate));
    }

    @Override
    public boolean bookpaste$isSigning() {
        return this.isSigning;
    }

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

        this.isModified = true;
        this.setCurrentPageText(this.pages.get(this.currentPage));
        this.clearDisplayCacheAfterPageChange();
        this.updateButtonVisibility();
        this.saveChanges(false);
    }

    @Override
    public Player bookpaste$getPlayer() {
        return this.owner;
    }

    @Unique
    private static final class PasteResult {
        private final boolean handled;
        private final String remaining;
        private final int pagesAdded;

        private PasteResult(boolean handled, String remaining, int pagesAdded) {
            this.handled = handled;
            this.remaining = remaining;
            this.pagesAdded = pagesAdded;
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
