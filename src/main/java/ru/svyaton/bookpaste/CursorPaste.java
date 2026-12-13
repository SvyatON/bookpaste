package ru.svyaton.bookpaste;

import com.ibm.icu.text.BreakIterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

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

    public static Result insertBook(List<String> pages, int page, int cursor, int anchor, String input,
            int pageLimit, PasteHelper.PageFitter fitter) {
        return insertBook(pages, page, cursor, anchor, input, pageLimit, fitter, false);
    }

    public static Result insertFormattedBook(List<String> pages, int page, int cursor, int anchor, String input,
            int pageLimit, PasteHelper.PageFitter fitter) {
        return insertBook(pages, page, cursor, anchor, input, pageLimit, fitter, true);
    }

    private static Result insertBook(List<String> pages, int page, int cursor, int anchor, String input,
            int pageLimit, PasteHelper.PageFitter fitter, boolean formatted) {
        int occupied = BookPagePolicy.effectiveCount(pages);
        if (page >= pageLimit || occupied > pageLimit) return unchanged(input);

        int emptyAfter = emptyPagesAfter(pages, page);
        int following = Math.max(0, occupied - page - 1 - emptyAfter);
        int slots = pageLimit - page - following;
        String original = pages.get(page);
        Result result = formatted
                ? insertFormatted(original, cursor, anchor, input, slots, fitter)
                : insert(original, cursor, anchor, input, slots, fitter, PasteHelper::buildPage);
        if (result.used == 0) return result;

        int growth = Math.max(0, result.parts.size() - 1 - emptyAfter);
        int keep = pageLimit - growth;
        if (keep < occupied) return unchanged(input);
        if (pages.size() > keep) pages.subList(keep, pages.size()).clear();
        replacePage(pages, page, emptyAfter, result.parts);
        return result;
    }

    public static Result insert(String original, int cursor, int anchor, String input, int slots,
            PasteHelper.PageFitter fitter, Splitter splitter) {
        return insert(original, cursor, anchor, input, slots, fitter, splitter, false);
    }

    public static Result insertFormatted(String original, int cursor, int anchor, String input, int slots,
            PasteHelper.PageFitter fitter) {
        return insert(original, rawOffset(original, cursor), rawOffset(original, anchor), safeFormatting(input), slots,
                fitter, PasteHelper::buildPage, true);
    }

    private static String safeFormatting(String input) {
        StringBuilder safe = null;
        int from = 0;
        for (int i = input.indexOf('\u00a7'); i >= 0; i = input.indexOf('\u00a7', i + 2)) {
            if (i + 1 < input.length()) {
                char next = input.charAt(i + 1);
                if (!Character.isWhitespace(next) && !Character.isSurrogate(next)) continue;
            }
            if (safe == null) safe = new StringBuilder(input.length());
            safe.append(input, from, i);
            from = i + 1;
        }
        return safe == null ? input : safe.append(input, from, input.length()).toString();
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
        PasteHelper.PageFitter reservedFit = reserveTail(fitter, suffix);
        List<String> parts = new ArrayList<>();
        int used = 0;
        int cursorPart = 0;
        int offset = prefix.length();
        int position = 0;
        String carry = "";

        for (int slot = 0; slot < slots; slot++) {
            boolean last = slot == slots - 1;
            int limit = windowEnd(input, position);
            boolean finalWindow = limit == input.length();
            String pending = carry + input.substring(position, limit);
            if (finalWindow && pending.length() <= BookPasteBookLimits.MAX_PAGE_LENGTH
                    && reservedFit.fits(prefix + pending)) {
                if (!pending.isEmpty()) {
                    used++;
                    cursorPart = slot;
                    offset = prefix.length() + pending.length();
                }
                parts.add(prefix + pending + suffix);
                return new Result(parts, "", used, cursorPart, offset);
            }
            if (pending.isEmpty()) return unchanged(input);

            PasteHelper.PageSlice reserved = last || finalWindow
                    ? splitter.split(prefix, pending, reservedFit, last) : null;
            boolean finish = last || (reserved != null && reserved.remainingText().isEmpty() && !reserved.hardBreak());
            PasteHelper.PageSlice slice = finish || (reserved != null && suffix.isEmpty())
                    ? reserved : splitter.split(prefix, pending, fitter, false);
            boolean hardBreak = slice.hardBreak();
            int consumed = limit - position - slice.remainingText().length();
            if (!finalWindow && slice.endsInSignSeparator) {
                int next = PasteHelper.skipSignWhitespace(input, limit - 1);
                hardBreak = next < input.length() && input.charAt(next) == '\n';
                consumed = next - position + (hardBreak ? 1 : 0);
                if (next == input.length() && (suffix.isEmpty() || reservedFit.fits(slice.pageText()))) finish = true;
            }
            if (finish) {
                String page = slice.pageText();
                if (consumed <= 0 || (hardBreak && !suffix.isEmpty())) {
                    page = prefix;
                } else {
                    position += consumed;
                    used++;
                    cursorPart = slot;
                    offset = page.length();
                    carry = formatted && position < input.length() ? PasteHelper.formattingPrefix(page) : "";
                }
                if (used == 0 || !reservedFit.fits(page)) return unchanged(input);
                parts.add(page + suffix);
                return new Result(parts, carry + input.substring(position), used, cursorPart, offset);
            }

            if (consumed <= 0 && prefix.isEmpty()) {
                if (used == 0 || !fitter.fits(suffix)) return unchanged(input);
                if (!suffix.isEmpty() || cursorPart == slot) parts.add(suffix);
                return new Result(parts, carry + input.substring(position), used, cursorPart, offset);
            }
            String page = consumed > 0 ? slice.pageText() : prefix;
            parts.add(page);
            if (consumed > 0) {
                position += consumed;
                used++;
                cursorPart = slot;
                offset = page.length();
            }
            if (hardBreak) {
                cursorPart = slot + 1;
                offset = 0;
                if (position == input.length()) {
                    if (!fitter.fits(suffix)) return unchanged(input);
                    parts.add(suffix);
                    return new Result(parts, "", used, cursorPart, offset);
                }
            }
            carry = formatted && position < input.length() ? PasteHelper.formattingPrefix(page) : "";
            prefix = "";
        }
        return unchanged(input);
    }

    static int windowEnd(String input, int start) {
        int end = start + Math.min(input.length() - start, BookPasteBookLimits.MAX_PAGE_LENGTH + 2);
        if (end < input.length() && Character.isSurrogatePair(input.charAt(end - 1), input.charAt(end))) end++;
        return end;
    }

    private static PasteHelper.PageFitter reserveTail(PasteHelper.PageFitter fitter, String suffix) {
        if (suffix.isEmpty()) return fitter;
        return new PasteHelper.PageFitter() {
            @Override
            public boolean fits(String text) {
                return fitter.fits(text + suffix);
            }

            @Override
            public boolean reservesTail() {
                return true;
            }
        };
    }

    private static int boundary(String text, int position, boolean forward) {
        int index = Math.max(0, Math.min(position, text.length()));
        if (index > 0 && index < text.length() && Character.isSurrogatePair(text.charAt(index - 1), text.charAt(index))) {
            return index + (forward ? 1 : -1);
        }
        return index;
    }

    static int graphemeBoundary(String text, int index) {
        if (index == 0 || index == text.length()) return index;
        char left = text.charAt(index - 1);
        char right = text.charAt(index);
        if (left < 128 && right < 128 && !(left == '\r' && right == '\n')) return index;
        BreakIterator chars = BreakIterator.getCharacterInstance(Locale.ROOT);
        chars.setText(text);
        return chars.isBoundary(index) ? index : chars.preceding(index);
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
