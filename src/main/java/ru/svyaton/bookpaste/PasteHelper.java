package ru.svyaton.bookpaste;

import java.util.Locale;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;*/
//?}
//? if >=1.19 {
//? if <26.1 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
//?}
//?}
//? if <1.19 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;*/
//?}

public final class PasteHelper {
    private static final int BOOK_HINT_CHAR_LIMIT = 32768;
    private static final int BOOK_HINT_PAGE_LIMIT = 128;
    private static final int SIGN_HINT_CHAR_LIMIT = 8192;
    private static final int SIGN_HINT_LINE_LIMIT = 512;

    private PasteHelper() {
    }

    public static String continueFormatting(String page, String remaining) {
        return remaining.isEmpty() ? remaining : formattingPrefix(page) + remaining;
    }

    static String formattingPrefix(String page) {
        char color = 'r';
        int decorations = 0;
        boolean formatted = false;
        String flags = "klmno";
        for (int i = 0; i + 1 < page.length(); i++) {
            if (page.charAt(i) != '\u00a7') continue;
            char code = Character.toLowerCase(page.charAt(++i));
            if (code == 'r' || "0123456789abcdef".indexOf(code) >= 0) {
                color = code;
                decorations = 0;
                formatted = true;
            } else {
                int flag = flags.indexOf(code);
                if (flag >= 0) {
                    decorations |= 1 << flag;
                    formatted = true;
                }
            }
        }
        if (!formatted) return "";
        StringBuilder prefix = new StringBuilder().append('\u00a7').append(color);
        for (int i = 0; i < flags.length(); i++) {
            if ((decorations & 1 << i) != 0) prefix.append('\u00a7').append(flags.charAt(i));
        }
        return prefix.toString();
    }

    public static String normalizeClipboard(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    public static PageSlice buildPage(String base, String remaining, PageFitter fitter, boolean finalBookPage) {
        if (remaining.isEmpty()) return new PageSlice(base, "");

        int maxAppend = findMaxAppend(base, remaining, fitter, false);
        if (maxAppend <= 0) return new PageSlice(base, remaining);
        if (maxAppend == remaining.length()) return new PageSlice(base + remaining, "");

        if (BookPasteConfigManager.getConfig().formatMode() == PasteFormatMode.WHOLE_PARAGRAPHS) {
            int paragraph = findLastBoundary(remaining, "\n\n", maxAppend, 0.0D);
            if (paragraph > 0) {
                String addition = trimRight(remaining.substring(0, paragraph));
                if (!addition.isEmpty()) return new PageSlice(base + addition, remaining.substring(paragraph + 2));
            }
            if (!base.isEmpty() || fitter.reservesTail()) return new PageSlice(base, remaining);
        }

        int preferredCut = chooseCutIndex(remaining, maxAppend, finalBookPage);
        if (preferredCut < maxAppend) preferredCut = CursorPaste.graphemeBoundary(remaining, preferredCut);
        String addition = trimRight(remaining.substring(0, preferredCut));
        if (addition.isEmpty()) {
            return new PageSlice(base + remaining.substring(0, maxAppend), remaining.substring(maxAppend));
        }

        int next = skipSignWhitespace(remaining, addition.length());
        if (next < remaining.length() && remaining.charAt(next) == '\n') {
            next++;
            if (next < remaining.length() && remaining.charAt(next) == '\n') next++;
        }
        return new PageSlice(base + addition, remaining.substring(next));
    }

    //? if >=26.1 {
    /*public static Component createStatusMessage(int pagesUsed, String remaining, PageFitter fitter) {
        String languageCode = getLanguageCode();
        if (remaining.isEmpty()) {
            return Component.literal(I18n.get("text.bookpaste.done", pagesUsed,
                    translateCountWord("page", pagesUsed, languageCode)));
        }

        int booksNeeded = remaining.length() > BOOK_HINT_CHAR_LIMIT ? 0
                : estimateBooksNeeded(remaining, fitter, BOOK_HINT_PAGE_LIMIT);
        if (booksNeeded == 0) {
            if (pagesUsed == 0) return Component.literal(I18n.get("text.bookpaste.no_fit"));
            return Component.literal(I18n.get("text.bookpaste.remaining",
                    remaining.codePointCount(0, remaining.length())));
        }
        if (pagesUsed == 0) {
            return Component.literal(I18n.get("text.bookpaste.nospace", booksNeeded,
                    translateCountWord("book", booksNeeded, languageCode)));
        }

        return Component.literal(I18n.get("text.bookpaste.partial", remaining.codePointCount(0, remaining.length()), booksNeeded,
                translateCountWord("book", booksNeeded, languageCode)));
    }

    public static Component createSignStatusMessage(int linesUsed, String remaining, PageFitter fitter) {*/
    //?}
    //? if >=26.4 {
    /*    return createSignStatusMessage(linesUsed, remaining, remaining, fitter);
    }

    static Component createSignStatusMessage(int linesUsed, String remaining, String fittingRemainder, PageFitter fitter) {*/
    //?} else if >=26.1 {
    /*    String fittingRemainder = remaining;*/
    //?}
    //? if >=26.1 {
    /*    if (remaining == null || remaining.isEmpty()) {
            int shownLines = Math.max(1, linesUsed);
            return Component.literal(I18n.get("text.bookpaste.sign.done",
                    shownLines,
                    translateCountWord("line", shownLines, getLanguageCode())));
        }

        int signsNeeded = remaining.length() > SIGN_HINT_CHAR_LIMIT ? 0
                : estimateSignsNeeded(fittingRemainder, fitter, SIGN_HINT_LINE_LIMIT);
        if (signsNeeded == 0) {
            if (linesUsed <= 0) return Component.literal(I18n.get("text.bookpaste.no_fit"));
            return Component.literal(I18n.get("text.bookpaste.sign.remaining",
                    remaining.codePointCount(0, remaining.length())));
        }
        if (linesUsed <= 0) {
            return Component.literal(I18n.get("text.bookpaste.sign.nospace",
                    signsNeeded,
                    translateCountWord("sign", signsNeeded, getLanguageCode())));
        }

        return Component.literal(I18n.get("text.bookpaste.sign.partial",
                remaining.codePointCount(0, remaining.length()),
                signsNeeded,
                translateCountWord("sign", signsNeeded, getLanguageCode())));
    }*/
    //?}
    //? if >=1.19 {
    //? if <26.1 {
    public static Text createStatusMessage(int pagesUsed, String remaining, PageFitter fitter) {
        String languageCode = getLanguageCode();
        if (remaining.isEmpty()) {
            return Text.literal(I18n.translate("text.bookpaste.done", pagesUsed,
                    translateCountWord("page", pagesUsed, languageCode)));
        }

        int booksNeeded = remaining.length() > BOOK_HINT_CHAR_LIMIT ? 0
                : estimateBooksNeeded(remaining, fitter, BOOK_HINT_PAGE_LIMIT);
        if (booksNeeded == 0) {
            if (pagesUsed == 0) return Text.literal(I18n.translate("text.bookpaste.no_fit"));
            return Text.literal(I18n.translate("text.bookpaste.remaining",
                    remaining.codePointCount(0, remaining.length())));
        }
        if (pagesUsed == 0) {
            return Text.literal(I18n.translate("text.bookpaste.nospace", booksNeeded,
                    translateCountWord("book", booksNeeded, languageCode)));
        }

        return Text.literal(I18n.translate("text.bookpaste.partial", remaining.codePointCount(0, remaining.length()), booksNeeded,
                translateCountWord("book", booksNeeded, languageCode)));
    }

    public static Text createSignStatusMessage(int linesUsed, String remaining, PageFitter fitter) {
        if (remaining == null || remaining.isEmpty()) {
            int shownLines = Math.max(1, linesUsed);
            return Text.literal(I18n.translate("text.bookpaste.sign.done",
                    shownLines,
                    translateCountWord("line", shownLines, getLanguageCode())));
        }

        int signsNeeded = remaining.length() > SIGN_HINT_CHAR_LIMIT ? 0
                : estimateSignsNeeded(remaining, fitter, SIGN_HINT_LINE_LIMIT);
        if (signsNeeded == 0) {
            if (linesUsed <= 0) return Text.literal(I18n.translate("text.bookpaste.no_fit"));
            return Text.literal(I18n.translate("text.bookpaste.sign.remaining",
                    remaining.codePointCount(0, remaining.length())));
        }
        if (linesUsed <= 0) {
            return Text.literal(I18n.translate("text.bookpaste.sign.nospace",
                    signsNeeded,
                    translateCountWord("sign", signsNeeded, getLanguageCode())));
        }

        return Text.literal(I18n.translate("text.bookpaste.sign.partial",
                remaining.codePointCount(0, remaining.length()),
                signsNeeded,
                translateCountWord("sign", signsNeeded, getLanguageCode())));
    }
    //?}
    //?}
    //? if <1.19 {
    /*public static Text createStatusMessage(int pagesUsed, String remaining, PageFitter fitter) {
        String languageCode = getLanguageCode();
        if (remaining.isEmpty()) {
            return new LiteralText(I18n.translate("text.bookpaste.done", pagesUsed,
                    translateCountWord("page", pagesUsed, languageCode)));
        }

        int booksNeeded = remaining.length() > BOOK_HINT_CHAR_LIMIT ? 0
                : estimateBooksNeeded(remaining, fitter, BOOK_HINT_PAGE_LIMIT);
        if (booksNeeded == 0) {
            if (pagesUsed == 0) return new LiteralText(I18n.translate("text.bookpaste.no_fit"));
            return new LiteralText(I18n.translate("text.bookpaste.remaining",
                    remaining.codePointCount(0, remaining.length())));
        }
        if (pagesUsed == 0) {
            return new LiteralText(I18n.translate("text.bookpaste.nospace", booksNeeded,
                    translateCountWord("book", booksNeeded, languageCode)));
        }

        return new LiteralText(I18n.translate("text.bookpaste.partial", remaining.codePointCount(0, remaining.length()), booksNeeded,
                translateCountWord("book", booksNeeded, languageCode)));
    }

    public static Text createSignStatusMessage(int linesUsed, String remaining, PageFitter fitter) {
        if (remaining == null || remaining.isEmpty()) {
            int shownLines = Math.max(1, linesUsed);
            return new LiteralText(I18n.translate("text.bookpaste.sign.done",
                    shownLines,
                    translateCountWord("line", shownLines, getLanguageCode())));
        }

        int signsNeeded = remaining.length() > SIGN_HINT_CHAR_LIMIT ? 0
                : estimateSignsNeeded(remaining, fitter, SIGN_HINT_LINE_LIMIT);
        if (signsNeeded == 0) {
            if (linesUsed <= 0) return new LiteralText(I18n.translate("text.bookpaste.no_fit"));
            return new LiteralText(I18n.translate("text.bookpaste.sign.remaining",
                    remaining.codePointCount(0, remaining.length())));
        }
        if (linesUsed <= 0) {
            return new LiteralText(I18n.translate("text.bookpaste.sign.nospace",
                    signsNeeded,
                    translateCountWord("sign", signsNeeded, getLanguageCode())));
        }

        return new LiteralText(I18n.translate("text.bookpaste.sign.partial",
                remaining.codePointCount(0, remaining.length()),
                signsNeeded,
                translateCountWord("sign", signsNeeded, getLanguageCode())));
    }*/
    //?}

    public static int estimateSignsNeeded(String remaining, PageFitter fitter) {
        return estimateSignsNeeded(remaining, fitter, Integer.MAX_VALUE);
    }

    private static int estimateSignsNeeded(String remaining, PageFitter fitter, int lineBudget) {
        if (remaining == null || remaining.isEmpty()) {
            return 0;
        }

        String text = normalizeClipboard(remaining);
        int start = 0;
        int usedLines = 0;

        while (start < text.length()) {
            if (usedLines >= lineBudget) return 0;
            SignLineSlice slice = fitSignLine("", text, start, fitter, usedLines % 4 == 3);
            if (slice.nextIndex <= start) {
                return (int) ((usedLines + 3L) / 4) + 1;
            }
            start = slice.nextIndex;
            usedLines++;
        }

        return Math.max(1, (int) ((usedLines + 3L) / 4));
    }

    static final int MAX_SIGN_LENGTH = 384;

    public static PageSlice buildSignLine(String base, String remaining, PageFitter fitter, boolean finalSignLine) {
        String safeBase = base == null ? "" : base;
        String text = remaining == null ? "" : remaining;
        SignLineSlice slice = fitSignLine(safeBase, text, 0, fitter, finalSignLine);
        return new PageSlice(slice.line, text.substring(slice.nextIndex), slice.hardBreak,
                !slice.hardBreak && slice.nextIndex == text.length() && slice.nextIndex > MAX_SIGN_LENGTH);
    }

    private static SignLineSlice fitSignLine(String base, String text, int start, PageFitter fitter, boolean finalSignLine) {
        if (start == text.length()) return new SignLineSlice(base, start, false);
        if (text.charAt(start) == '\n') return new SignLineSlice(base, start + 1, true);

        int capacity = Math.max(0, MAX_SIGN_LENGTH - base.length());
        int scanEnd = start + Math.min(text.length() - start, capacity + 2);
        if (scanEnd < text.length() && Character.isSurrogatePair(text.charAt(scanEnd - 1), text.charAt(scanEnd))) scanEnd++;
        int end = start;
        while (end < scanEnd && text.charAt(end) != '\n') end++;

        String segment = text.substring(start, end);
        int maxAppend = findMaxAppend(base, segment, fitter, true);
        if (maxAppend <= 0) return new SignLineSlice(base, start, false);

        int cut = chooseSignCutIndex(segment, maxAppend, finalSignLine);
        if (cut < maxAppend) cut = CursorPaste.graphemeBoundary(segment, cut);
        String addition = cut == segment.length() ? segment : trimRight(segment.substring(0, cut));
        if (addition.isEmpty()) {
            cut = maxAppend;
            addition = segment.substring(0, cut);
        }

        int next = start + cut;
        if (cut < segment.length()) next = skipSignWhitespace(text, next);
        boolean hardBreak = next < text.length() && text.charAt(next) == '\n';
        return new SignLineSlice(base + addition, hardBreak ? next + 1 : next, hardBreak);
    }

    private static final class SignLineSlice {
        private final String line;
        private final int nextIndex;
        private final boolean hardBreak;

        private SignLineSlice(String line, int nextIndex, boolean hardBreak) {
            this.line = line;
            this.nextIndex = nextIndex;
            this.hardBreak = hardBreak;
        }
    }

    private static int chooseSignCutIndex(String text, int maxAppend, boolean finalSignLine) {
        if (maxAppend <= 0 || maxAppend >= text.length()) {
            return Math.max(0, Math.min(maxAppend, text.length()));
        }

        int paragraphBreak = text.lastIndexOf('\n', maxAppend - 1);
        if (paragraphBreak > 0) {
            return paragraphBreak + 1;
        }

        int punctuation = findSoftPunctuationBoundary(text, maxAppend, 0.45D);
        if (punctuation > 0) {
            return punctuation;
        }

        int sentence = findSentenceBoundary(text, maxAppend, 0.5D);
        if (sentence > 0) {
            return sentence;
        }

        int whitespace = findWhitespaceBoundary(text, maxAppend, finalSignLine ? 0.25D : 0.65D);
        if (whitespace > 0) {
            return whitespace;
        }

        return maxAppend;
    }
    public static int estimateBooksNeeded(String remaining, PageFitter fitter) {
        return estimateBooksNeeded(remaining, fitter, Integer.MAX_VALUE);
    }

    private static int estimateBooksNeeded(String remaining, PageFitter fitter, int pageBudget) {
        if (remaining == null || remaining.isEmpty()) return 0;
        String text = normalizeClipboard(remaining);
        int start = 0;
        int usedPages = 0;
        int pageLimit = BookPasteBookLimits.pageLimit();

        while (start < text.length()) {
            if (usedPages >= pageBudget) return 0;
            String window = text.substring(start, CursorPaste.windowEnd(text, start));
            PageSlice slice = buildPage("", window, fitter, usedPages % pageLimit == pageLimit - 1);
            int consumed = window.length() - slice.remainingText().length();
            if (consumed <= 0) return 1;
            start += consumed;
            usedPages++;
        }

        return (usedPages - 1) / pageLimit + 1;
    }

    public static PageFitter withPageLengthHint(String input, PageFitter fitter) {
        if (input.length() <= 2 * BookPasteBookLimits.MAX_PAGE_LENGTH || fitter.reservesTail()
                || input.indexOf('\n') >= 0 || input.indexOf('\r') >= 0 || input.indexOf('\u00a7') >= 0) {
            return fitter;
        }
        return new PageMeasure(fitter);
    }

    private static final class PageMeasure implements PageFitter {
        private final PageFitter delegate;
        private int lastLength;
        private boolean stable;

        private PageMeasure(PageFitter delegate) {
            this.delegate = delegate;
        }

        public boolean fits(String candidate) {
            return delegate.fits(candidate);
        }
    }

    private static int findMaxAppend(String base, String remaining, PageFitter fitter, boolean sign) {
        int low = 0;
        int limit = sign ? MAX_SIGN_LENGTH : BookPasteBookLimits.MAX_PAGE_LENGTH;
        int high = Math.min(remaining.length(), Math.max(0, limit - base.length()));

        PageMeasure measure = !sign && base.isEmpty() && fitter instanceof PageMeasure ? (PageMeasure) fitter : null;
        if (measure != null && measure.stable && measure.lastLength < high) {
            int guess = measure.lastLength;
            if (!fitsPrefix(base, remaining, guess, fitter)) high = guess - 1;
            else if (!fitsPrefix(base, remaining, guess + 1, fitter)) low = high = guess;
            else low = guess + 1;

            if (high - low > 16) {
                int near = low == 0 ? high - 15 : low + 16;
                if (fitsPrefix(base, remaining, near, fitter)) low = near;
                else high = near - 1;
            }
        }

        if (sign) {
            for (int probe = 16; probe < high; probe *= 2) {
                if (!fitsPrefix(base, remaining, probe, fitter)) {
                    high = probe - 1;
                    break;
                }
                low = probe;
            }
        }
        while (low < high) {
            int mid = (low + high + 1) / 2;
            if (fitsPrefix(base, remaining, mid, fitter)) low = mid;
            else high = mid - 1;
        }

        if (measure != null) {
            measure.stable = low > 0 && measure.lastLength > 0 && Math.abs(measure.lastLength - low) <= 16;
            measure.lastLength = low;
        }
        if (low > 0 && low < remaining.length()) {
            low = CursorPaste.graphemeBoundary(remaining, low);
            int markerStart = low;
            while (markerStart > 0 && remaining.charAt(markerStart - 1) == '\u00a7') markerStart--;
            if ((low - markerStart) % 2 != 0) low = CursorPaste.graphemeBoundary(remaining, low - 1);
        }
        return low;
    }

    private static boolean fitsPrefix(String base, String input, int end, PageFitter fitter) {
        if (end < input.length() && Character.isSurrogatePair(input.charAt(end - 1), input.charAt(end))) end--;
        return fitter.fits(base + input.substring(0, end));
    }

    private static int chooseCutIndex(String remaining, int maxAppend, boolean finalBookPage) {
        if (maxAppend >= remaining.length()) {
            return remaining.length();
        }

        if (finalBookPage) {
            int paragraphCut = findLastBoundary(remaining, "\n\n", maxAppend, 0.3D);
            if (paragraphCut > 0) {
                return paragraphCut;
            }

            int lineCut = findLastBoundary(remaining, "\n", maxAppend, 0.45D);
            if (lineCut > 0) {
                return lineCut;
            }

            int strongSentenceCut = findSentenceBoundary(remaining, maxAppend, 0.45D);
            if (strongSentenceCut > 0) {
                return strongSentenceCut;
            }

            int softPunctuationCut = findSoftPunctuationBoundary(remaining, maxAppend, 0.6D);
            if (softPunctuationCut > 0) {
                return softPunctuationCut;
            }

            int whitespaceCut = findWhitespaceBoundary(remaining, maxAppend, 0.78D);
            if (whitespaceCut > 0) {
                return whitespaceCut;
            }
        }

        int paragraphCut = findLastBoundary(remaining, "\n\n", maxAppend, 0.7D);
        if (paragraphCut > 0) {
            return paragraphCut;
        }

        int lineCut = findLastBoundary(remaining, "\n", maxAppend, 0.8D);
        if (lineCut > 0) {
            return lineCut;
        }

        int sentenceCut = findSentenceBoundary(remaining, maxAppend, 0.85D);
        if (sentenceCut > 0) {
            return sentenceCut;
        }

        int whitespaceCut = findWhitespaceBoundary(remaining, maxAppend, 0.92D);
        if (whitespaceCut > 0) {
            return whitespaceCut;
        }

        return maxAppend;
    }

    private static int findSoftPunctuationBoundary(String text, int maxIndex, double minFillRatio) {
        int minIndex = Math.max(1, (int)Math.floor(maxIndex * minFillRatio));
        for (int i = Math.min(maxIndex - 1, text.length() - 1); i >= minIndex; i--) {
            char current = text.charAt(i);
            if (isSoftPunctuationBoundaryChar(current)) {
                return i + 1;
            }

            if (isClosingChar(current) && i > 0 && isSoftPunctuationBoundaryChar(text.charAt(i - 1))) {
                return i + 1;
            }
        }
        return -1;
    }

    private static boolean isSoftPunctuationBoundaryChar(char character) {
        return character == ';' || character == ':' || character == '\u2014';
    }

    private static boolean isClosingChar(char character) {
        return character == '"' || character == '\'' || character == ')' || character == ']'
                || character == '}' || character == '\u00BB';
    }

    private static int findLastBoundary(String text, String token, int maxIndex, double minFillRatio) {
        int minIndex = Math.max(1, (int)Math.floor(maxIndex * minFillRatio));
        int boundary = text.lastIndexOf(token, Math.min(maxIndex, text.length() - 1));
        return boundary >= minIndex ? boundary : -1;
    }

    private static int findSentenceBoundary(String text, int maxIndex, double minFillRatio) {
        int minIndex = Math.max(1, (int)Math.floor(maxIndex * minFillRatio));
        for (int i = Math.min(maxIndex - 1, text.length() - 1); i >= minIndex; i--) {
            char current = text.charAt(i);
            if (current == '.' || current == '!' || current == '?' || current == '\u2026') {
                return i + 1;
            }

            if (isClosingChar(current) && i > 0) {
                char previous = text.charAt(i - 1);
                if (previous == '.' || previous == '!' || previous == '?' || previous == '\u2026') {
                    return i + 1;
                }
            }
        }
        return -1;
    }

    private static int findWhitespaceBoundary(String text, int maxIndex, double minFillRatio) {
        int minIndex = Math.max(1, (int)Math.floor(maxIndex * minFillRatio));
        for (int i = Math.min(maxIndex - 1, text.length() - 1); i >= minIndex; i--) {
            if (Character.isWhitespace(text.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    static int skipSignWhitespace(String text, int index) {
        int start = index;
        while (index < text.length() && text.charAt(index) != '\n' && Character.isWhitespace(text.charAt(index))) {
            index++;
        }
        return index == start ? index : Math.max(start, CursorPaste.graphemeBoundary(text, index));
    }

    private static String trimRight(String text) {
        int index = text.length();
        while (index > 0 && Character.isWhitespace(text.charAt(index - 1))) {
            index--;
        }
        return text.substring(0, index);
    }

    private static String getLanguageCode() {
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        if (client == null) {
            return "en_us";
        }
        Object language = client.getLanguageManager().getSelected();*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) {
            return "en_us";
        }
        Object language = client.getLanguageManager().getLanguage();
        //?}
        if (language instanceof String) {
            return (String) language;
        }

        try {
            Object code = language.getClass().getMethod("getCode").invoke(language);
            if (code instanceof String) {
                return (String) code;
            }
        } catch (ReflectiveOperationException ignored) {
        }

        return "en_us";
    }

    private static String translateCountWord(String noun, int count, String languageCode) {
        String pluralForm = getPluralForm(count, languageCode);
        String key = "text.bookpaste.unit." + noun + "." + pluralForm;
        //? if >=26.1 {
        /*if (I18n.get(key).equals(key)) {
            key = "text.bookpaste.unit." + noun + ".other";
        }
        return I18n.get(key);*/
        //?} else {
        if (!I18n.hasTranslation(key)) {
            key = "text.bookpaste.unit." + noun + ".other";
        }
        return I18n.translate(key);
        //?}
    }

    private static String getPluralForm(int count, String languageCode) {
        int value = Math.abs(count);
        String normalizedLanguage = languageCode.toLowerCase(Locale.ROOT);
        if (normalizedLanguage.startsWith("ru") || normalizedLanguage.startsWith("uk")) {
            int mod10 = value % 10;
            int mod100 = value % 100;
            if (mod10 == 1 && mod100 != 11) {
                return "one";
            }
            if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {
                return "few";
            }
            return "many";
        }

        return value == 1 ? "one" : "other";
    }

    @FunctionalInterface
    public interface PageFitter {
        boolean fits(String candidate);

        default boolean reservesTail() {
            return false;
        }
    }

    public static final class PageSlice {
        private final String pageText;
        private final String remainingText;
        private final boolean hardBreak;
        final boolean endsInSignSeparator;

        public PageSlice(String pageText, String remainingText) {
            this(pageText, remainingText, false, false);
        }

        private PageSlice(String pageText, String remainingText, boolean hardBreak, boolean endsInSignSeparator) {
            this.pageText = pageText;
            this.remainingText = remainingText;
            this.hardBreak = hardBreak;
            this.endsInSignSeparator = endsInSignSeparator;
        }

        boolean hardBreak() {
            return this.hardBreak;
        }

        public String pageText() {
            return this.pageText;
        }

        public String remainingText() {
            return this.remainingText;
        }
    }
}
