package ru.svyaton.bookpaste;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CursorPaste {
    private CursorPaste() {
    }

    public static int emptyPagesAfter(List<String> pages, int page) {
        int next = page + 1;
        while (next < pages.size() && pages.get(next).isEmpty()) next++;
        return next - page - 1;
    }

    public static void replacePage(List<String> pages, int page, int emptyAfter, List<String> replacement) {
        pages.subList(page, page + Math.min(emptyAfter + 1, replacement.size())).clear();
        pages.addAll(page, replacement);
    }

    public static Result insert(String original, int cursor, int anchor, String input, int slots,
            PasteHelper.PageFitter fitter, Splitter splitter) {
        return insert(original, cursor, anchor, input, slots, fitter, splitter, false);
    }

    public static Result insertFormatted(String original, int cursor, int anchor, String input, int slots,
            PasteHelper.PageFitter fitter) {
        return insert(original, rawOffset(original, cursor), rawOffset(original, anchor), input, slots,
                fitter, PasteHelper::buildPage, true);
    }

    private static Result insert(String original, int cursor, int anchor, String input, int slots,
            PasteHelper.PageFitter fitter, Splitter splitter, boolean formatted) {
        int start = boundary(original, Math.min(cursor, anchor), false);
        int end = boundary(original, Math.max(cursor, anchor), cursor != anchor);
        String prefix = original.substring(0, start);
        String suffix = original.substring(end);
        if (formatted && !suffix.isEmpty() && (original.indexOf('\u00a7') >= 0 || input.indexOf('\u00a7') >= 0)) {
            suffix = "\u00a7r" + PasteHelper.continueFormatting(original.substring(0, end), suffix);
        }
        String tail = suffix;
        String remaining = input;
        List<String> parts = new ArrayList<>();
        int used = 0;
        int cursorPart = 0;
        int offset = prefix.length();

        for (int slot = 0; slot < slots; slot++) {
            boolean last = slot == slots - 1;
            if (remaining.length() <= BookPasteBookLimits.MAX_PAGE_LENGTH && fitter.fits(prefix + remaining + suffix)) {
                if (!remaining.isEmpty()) {
                    used++;
                    cursorPart = slot;
                    offset = prefix.length() + remaining.length();
                }
                parts.add(prefix + remaining + suffix);
                return new Result(parts, "", used, cursorPart, offset);
            }
            if (remaining.isEmpty()) {
                return unchanged(input);
            }

            PasteHelper.PageSlice reserved = splitter.split(prefix, remaining,
                    text -> fitter.fits(text + tail), last);
            if (last || reserved.remainingText().isEmpty()) {
                String rest = carryFormatting(formatted, reserved);
                String page = reserved.pageText();
                if (rest.equals(remaining) || page.equals(prefix) && !rest.isEmpty()) {
                    rest = remaining;
                    page = prefix;
                } else {
                    used++;
                    cursorPart = slot;
                    offset = page.length();
                }
                if (used == 0 || !fitter.fits(page + suffix)) return unchanged(input);
                parts.add(page + suffix);
                return new Result(parts, rest, used, cursorPart, offset);
            }

            PasteHelper.PageSlice slice = splitter.split(prefix, remaining, fitter, false);
            String rest = carryFormatting(formatted, slice);
            boolean advanced = !rest.equals(remaining);
            if (!advanced && prefix.isEmpty()) {
                if (used == 0 || !fitter.fits(suffix)) return unchanged(input);
                if (!suffix.isEmpty()) parts.add(suffix);
                return new Result(parts, remaining, used, cursorPart, offset);
            }
            parts.add(advanced ? slice.pageText() : prefix);
            if (advanced) {
                used++;
                cursorPart = slot;
                offset = slice.pageText().length();
            }
            remaining = rest;
            prefix = "";
        }
        return unchanged(input);
    }

    private static int boundary(String text, int position, boolean forward) {
        int index = Math.max(0, Math.min(position, text.length()));
        if (index > 0 && index < text.length() && Character.isSurrogatePair(text.charAt(index - 1), text.charAt(index))) {
            return index + (forward ? 1 : -1);
        }
        return index;
    }

    private static String carryFormatting(boolean formatted, PasteHelper.PageSlice slice) {
        return formatted ? PasteHelper.continueFormatting(slice.pageText(), slice.remainingText()) : slice.remainingText();
    }

    private static int rawOffset(String text, int visible) {
        int index = 0;
        int count = 0;
        while (index < text.length()) {
            if (text.charAt(index) == '\u00a7' && index + 1 < text.length()) {
                index += 2;
            } else if (count < visible) {
                count++;
                index++;
            } else {
                break;
            }
        }
        return index;
    }

    public static int visibleOffset(String text, int raw) {
        int visible = 0;
        for (int index = 0; index < Math.min(raw, text.length()); index++) {
            if (text.charAt(index) == '\u00a7' && index + 1 < text.length()) index++;
            else visible++;
        }
        return visible;
    }

    private static Result unchanged(String input) {
        return new Result(Collections.emptyList(), input, 0, 0, 0);
    }

    @FunctionalInterface
    public interface Splitter {
        PasteHelper.PageSlice split(String base, String text, PasteHelper.PageFitter fitter, boolean last);
    }

    public static final class Result {
        public final List<String> parts;
        public final String remaining;
        public final int used;
        public final int cursorPart;
        public final int offset;

        private Result(List<String> parts, String remaining, int used, int cursorPart, int offset) {
            this.parts = parts;
            this.remaining = remaining;
            this.used = used;
            this.cursorPart = cursorPart;
            this.offset = offset;
        }
    }
}
