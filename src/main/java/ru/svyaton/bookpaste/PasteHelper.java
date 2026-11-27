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
    private PasteHelper() {
    }

    public static String continueFormatting(String page, String remaining) {
        if (remaining.isEmpty()) return remaining;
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
        if (!formatted) return remaining;
        StringBuilder prefix = new StringBuilder().append('\u00a7').append(color);
        for (int i = 0; i < flags.length(); i++) {
            if ((decorations & 1 << i) != 0) prefix.append('\u00a7').append(flags.charAt(i));
        }
        return prefix.append(remaining).toString();
    }

    public static String normalizeClipboard(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    public static PageSlice buildPage(String base, String remaining, PageFitter fitter, boolean finalBookPage) {
        if (remaining.isEmpty()) {
            return new PageSlice(base, "");
        }

        if (BookPasteConfigManager.getConfig().formatMode() == PasteFormatMode.WHOLE_PARAGRAPHS) {
            PageSlice paragraphSlice = buildWholeParagraphPage(base, remaining, fitter, finalBookPage);
            if (paragraphSlice != null) {
                return paragraphSlice;
            }
        }

        int maxAppend = findMaxAppend(base, remaining, fitter);
        if (maxAppend <= 0) {
            return new PageSlice(base, remaining);
        }

        int preferredCut = chooseCutIndex(remaining, maxAppend, finalBookPage);
        String addition = trimRight(remaining.substring(0, preferredCut));
        if (addition.isEmpty()) {
            addition = remaining.substring(0, maxAppend);
            preferredCut = maxAppend;
        }

        return new PageSlice(base + addition, trimLeft(remaining.substring(preferredCut)));
    }

    private static PageSlice buildWholeParagraphPage(String base, String remaining, PageFitter fitter, boolean finalBookPage) {
        int maxAppend = findMaxAppend(base, remaining, fitter);
        if (maxAppend <= 0) {
            return new PageSlice(base, remaining);
        }

        if (maxAppend >= remaining.length()) {
            return new PageSlice(base + trimRight(remaining), "");
        }

        int paragraphCut = findLastBoundary(remaining, "\n\n", maxAppend, 0.0D);
        if (paragraphCut > 0) {
            String addition = trimRight(remaining.substring(0, paragraphCut));
            if (!addition.isEmpty()) {
                return new PageSlice(base + addition, trimLeft(remaining.substring(paragraphCut)));
            }
        }

        if (!base.isEmpty()) {
            return new PageSlice(base, remaining);
        }

        return buildSmartPage(base, remaining, fitter, finalBookPage, maxAppend);
    }

    private static PageSlice buildSmartPage(String base, String remaining, PageFitter fitter, boolean finalBookPage, int maxAppend) {
        int preferredCut = chooseCutIndex(remaining, maxAppend, finalBookPage);
        String addition = trimRight(remaining.substring(0, preferredCut));
        if (addition.isEmpty()) {
            addition = remaining.substring(0, maxAppend);
            preferredCut = maxAppend;
        }

        return new PageSlice(base + addition, trimLeft(remaining.substring(preferredCut)));
    }
    //? if >=26.1 {
    /*public static Component createStatusMessage(int pagesUsed, String remaining, PageFitter fitter) {
        String languageCode = getLanguageCode();
        if (remaining.isEmpty()) {
            return Component.literal(I18n.get("text.bookpaste.done", pagesUsed,
                    translateCountWord("page", pagesUsed, languageCode)));
        }

        int booksNeeded = Math.max(1, estimateBooksNeeded(remaining, fitter));
        if (pagesUsed == 0) {
            return Component.literal(I18n.get("text.bookpaste.nospace", booksNeeded,
                    translateCountWord("book", booksNeeded, languageCode)));
        }

        return Component.literal(I18n.get("text.bookpaste.partial", remaining.length(), booksNeeded,
                translateCountWord("book", booksNeeded, languageCode)));
    }

    public static Component createSignStatusMessage(int linesUsed, String remaining, PageFitter fitter) {
        if (remaining == null || remaining.isEmpty()) {
            int shownLines = Math.max(1, linesUsed);
            return Component.literal(I18n.get("text.bookpaste.sign.done",
                    shownLines,
                    translateCountWord("line", shownLines, getLanguageCode())));
        }

        int signsNeeded = estimateSignsNeeded(remaining, fitter);
        if (linesUsed <= 0) {
            return Component.literal(I18n.get("text.bookpaste.sign.nospace",
                    signsNeeded,
                    translateCountWord("sign", signsNeeded, getLanguageCode())));
        }

        return Component.literal(I18n.get("text.bookpaste.sign.partial",
                remaining.length(),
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

        int booksNeeded = Math.max(1, estimateBooksNeeded(remaining, fitter));
        if (pagesUsed == 0) {
            return Text.literal(I18n.translate("text.bookpaste.nospace", booksNeeded,
                    translateCountWord("book", booksNeeded, languageCode)));
        }

        return Text.literal(I18n.translate("text.bookpaste.partial", remaining.length(), booksNeeded,
                translateCountWord("book", booksNeeded, languageCode)));
    }

    public static Text createSignStatusMessage(int linesUsed, String remaining, PageFitter fitter) {
        if (remaining == null || remaining.isEmpty()) {
            int shownLines = Math.max(1, linesUsed);
            return Text.literal(I18n.translate("text.bookpaste.sign.done",
                    shownLines,
                    translateCountWord("line", shownLines, getLanguageCode())));
        }

        int signsNeeded = estimateSignsNeeded(remaining, fitter);
        if (linesUsed <= 0) {
            return Text.literal(I18n.translate("text.bookpaste.sign.nospace",
                    signsNeeded,
                    translateCountWord("sign", signsNeeded, getLanguageCode())));
        }

        return Text.literal(I18n.translate("text.bookpaste.sign.partial",
                remaining.length(),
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

        int booksNeeded = Math.max(1, estimateBooksNeeded(remaining, fitter));
        if (pagesUsed == 0) {
            return new LiteralText(I18n.translate("text.bookpaste.nospace", booksNeeded,
                    translateCountWord("book", booksNeeded, languageCode)));
        }

        return new LiteralText(I18n.translate("text.bookpaste.partial", remaining.length(), booksNeeded,
                translateCountWord("book", booksNeeded, languageCode)));
    }

    public static Text createSignStatusMessage(int linesUsed, String remaining, PageFitter fitter) {
        if (remaining == null || remaining.isEmpty()) {
            int shownLines = Math.max(1, linesUsed);
            return new LiteralText(I18n.translate("text.bookpaste.sign.done",
                    shownLines,
                    translateCountWord("line", shownLines, getLanguageCode())));
        }

        int signsNeeded = estimateSignsNeeded(remaining, fitter);
        if (linesUsed <= 0) {
            return new LiteralText(I18n.translate("text.bookpaste.sign.nospace",
                    signsNeeded,
                    translateCountWord("sign", signsNeeded, getLanguageCode())));
        }

        return new LiteralText(I18n.translate("text.bookpaste.sign.partial",
                remaining.length(),
                signsNeeded,
                translateCountWord("sign", signsNeeded, getLanguageCode())));
    }*/
    //?}

    public static int estimateSignsNeeded(String remaining, PageFitter fitter) {
        if (remaining == null || remaining.isEmpty()) {
            return 0;
        }

        String text = normalizeClipboard(remaining);
        int start = skipSignWhitespace(text, 0);
        int usedLines = 0;

        while (start < text.length()) {
            SignLineSlice slice = fitSignLine("", text, start, fitter, usedLines % 4 == 3);
            if (slice.nextIndex == start) {
                return (int) ((usedLines + 3L) / 4) + 1;
            }
            start = slice.nextIndex;
            usedLines++;
        }

        return Math.max(1, (int) ((usedLines + 3L) / 4));
    }

    public static PageSlice buildSignLine(String base, String remaining, PageFitter fitter, boolean finalSignLine) {
        String safeBase = base == null ? "" : base;
        String text = remaining == null ? "" : remaining;
        int start = skipSignWhitespace(text, 0);
        SignLineSlice slice = fitSignLine(safeBase, text, start, fitter, finalSignLine);
        return new PageSlice(slice.line, text.substring(slice.nextIndex));
    }

    private static SignLineSlice fitSignLine(String base, String text, int start, PageFitter fitter, boolean finalSignLine) {
        if (start == text.length()) {
            return new SignLineSlice(base, start);
        }

        int capacity = Math.max(0, BookPasteBookLimits.MAX_PAGE_LENGTH - base.length());
        int scanEnd = start + Math.min(text.length() - start, capacity + 1);
        int end = start;
        while (end < scanEnd && text.charAt(end) != '\n') {
            end++;
        }
        boolean hardBreak = end < scanEnd;
        if (end == start) {
            return new SignLineSlice(base, skipSignWhitespace(text, start + 1));
        }

        String segment = text.substring(start, end);
        int maxAppend = findMaxAppend(base, segment, fitter);
        if (maxAppend <= 0) {
            return new SignLineSlice(base, start);
        }

        int cut = maxAppend >= segment.length()
                ? segment.length()
                : chooseSignCutIndex(segment, maxAppend, finalSignLine);
        String addition = trimRight(segment.substring(0, cut));
        if (addition.isEmpty()) {
            cut = maxAppend;
            addition = segment.substring(0, cut);
        }

        int next = start + cut + (hardBreak && cut == segment.length() ? 1 : 0);
        return new SignLineSlice(base + addition, skipSignWhitespace(text, next));
    }

    private static final class SignLineSlice {
        private final String line;
        private final int nextIndex;

        private SignLineSlice(String line, int nextIndex) {
            this.line = line;
            this.nextIndex = nextIndex;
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
        String left = normalizeClipboard(remaining);
        if (left.isEmpty()) {
            return 0;
        }

        int usedPages = 0;
        int pageInBook = 0;
        int pageLimit = BookPasteBookLimits.pageLimit();

        while (!left.isEmpty()) {
            PageSlice slice = buildPage("", left, fitter, pageInBook == pageLimit - 1);
            if (slice.pageText().isEmpty() && slice.remainingText().equals(left)) {
                return 1;
            }

            left = slice.remainingText();
            usedPages++;
            pageInBook = (pageInBook + 1) % pageLimit;
        }

        return Math.max(1, (usedPages - 1) / pageLimit + 1);
    }

    private static int findMaxAppend(String base, String remaining, PageFitter fitter) {
        int low = 0;
        int high = Math.min(remaining.length(), Math.max(0, BookPasteBookLimits.MAX_PAGE_LENGTH - base.length()));

        while (low < high) {
            int mid = (low + high + 1) / 2;
            String candidate = base + remaining.substring(0, mid);
            if (fitter.fits(candidate)) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }

        if (low > 0 && low < remaining.length()) {
            if (Character.isHighSurrogate(remaining.charAt(low - 1)) && Character.isLowSurrogate(remaining.charAt(low))) {
                low--;
            }
            int markerStart = low;
            while (markerStart > 0 && remaining.charAt(markerStart - 1) == '\u00a7') {
                markerStart--;
            }
            if ((low - markerStart) % 2 != 0) {
                low--;
            }
        }
        return low;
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
        int boundary = text.lastIndexOf(token, Math.min(maxIndex - 1, text.length() - 1));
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

    private static int skipSignWhitespace(String text, int index) {
        while (index < text.length() && text.charAt(index) != '\n' && Character.isWhitespace(text.charAt(index))) {
            index++;
        }
        return index;
    }

    private static String trimLeft(String text) {
        int index = 0;
        while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
            index++;
        }
        return text.substring(index);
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
    }

    public static final class PageSlice {
        private final String pageText;
        private final String remainingText;

        public PageSlice(String pageText, String remainingText) {
            this.pageText = pageText;
            this.remainingText = remainingText;
        }

        public String pageText() {
            return this.pageText;
        }

        public String remainingText() {
            return this.remainingText;
        }
    }
}
