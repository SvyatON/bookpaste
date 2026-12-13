package ru.svyaton.bookpaste;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

public final class BookPasteConfigLayout {
    public final int width;
    public final int left;
    public final int halfWidth;
    public final int fieldX;
    public final int fieldWidth;
    public final int pagesY;
    public final int limitY;
    public final int modeY;
    public final int keyY;
    public final int actionsY;
    public final int footerY;
    public final List<Label> labels = new ArrayList<>();

    interface Localize {
        String get(String key, Object... args);
    }

    private final Localize text;
    private final ToIntFunction<String> measure;
    private final int fixedLabels;
    private final int helpY;
    private final int center;
    private BookPageLimitInfo current;
    private String narration = "";

    BookPasteConfigLayout(int screenWidth, int screenHeight, Localize text, ToIntFunction<String> measure) {
        this.text = text;
        this.measure = measure;
        this.center = screenWidth / 2;
        this.width = Math.min(360, screenWidth - 24);
        this.left = (screenWidth - this.width) / 2;
        this.halfWidth = (this.width - 8) / 2;
        this.fieldWidth = Math.min(100, this.width / 3);
        this.fieldX = this.left + this.width - this.fieldWidth;
        this.footerY = screenHeight - 28;
        List<String> heading = wrap(text.get("pages.heading"), this.width, measure);
        int helpRows = Math.max(wrap(text.get("pages.help_local"), this.width, measure).size(),
                wrap(text.get("pages.help_server"), this.width, measure).size());
        List<String> mode = wrap(text.get("mode.label"), this.width, measure);
        List<String> key = wrap(text.get("hotkey.label"), this.width, measure);
        int fullHeight = (heading.size() + helpRows + mode.size() + key.size()) * 12 + 158;
        boolean compact = fullHeight > this.footerY - 40;
        int height = compact ? (heading.size() + helpRows) * 12 + 136 : fullHeight;
        boolean minimal = height > screenHeight - 64;
        int gap = minimal ? Math.min(6, Math.max(2, (screenHeight - 164) / 4)) : 6;
        int step = 20 + gap;
        if (minimal) {
            compact = true;
            height = 100 + gap * 4;
        }
        int y = Math.max(28, 28 + (this.footerY - 36 - height) / 2);
        if (!minimal) {
            this.helpY = add(heading, center, y, 0xFFFFFFFF) + 4;
            y = this.helpY + helpRows * 12 + 8;
        } else {
            this.helpY = -1;
        }
        this.pagesY = y;
        this.limitY = y + step;
        y = this.limitY + step;
        if (!compact) y = add(mode, center, y + 10, 0xFFA0A0A0) + 2;
        this.modeY = y;
        y += step;
        if (!compact) y = add(key, center, y + 6, 0xFFA0A0A0) + 2;
        this.keyY = y;
        this.actionsY = y + step;
        this.fixedLabels = this.labels.size();
    }

    boolean updateLimit(BookPageLimitInfo info) {
        if (this.labels.size() > this.fixedLabels && (info == null ? current == null : info.sameAs(current))) return false;
        this.current = info;
        this.labels.subList(this.fixedLabels, this.labels.size()).clear();
        if (this.helpY >= 0) {
            String help = text.get(info == null ? "pages.help_local" : "pages.help_server");
            add(wrap(help, width, measure), center, helpY, 0xFFA0A0A0);
        }
        String label = text.get(info == null ? "max_pages.label" : "max_pages.server_label");
        List<String> limit = wrap(label, width - fieldWidth - 12, measure);
        add(limit, left + (width - fieldWidth - 12) / 2,
                limitY + (20 - limit.size() * 10) / 2, 0xFFE0E0E0, 10);
        this.narration = "";
        if (info != null) {
            List<String> source = info.explain(text);
            this.narration = ". " + label + " " + info.value() + ". " + String.join(" ", source);
            List<String> rows = new ArrayList<>();
            for (String line : source) rows.addAll(wrap(line, width, measure));
            add(rows, center, pagesY + (20 - rows.size() * 10) / 2, 0xFFE0E0E0, 10);
        }
        return true;
    }

    String narration() {
        return this.narration;
    }

    private int add(List<String> lines, int x, int y, int color) {
        return add(lines, x, y, color, 12);
    }

    private int add(List<String> lines, int x, int y, int color, int lineHeight) {
        for (String line : lines) {
            this.labels.add(new Label(line, x, y, color));
            y += lineHeight;
        }
        return y;
    }

    private static List<String> wrap(String text, int width, ToIntFunction<String> measure) {
        List<String> lines = new ArrayList<>();
        String remaining = text;
        while (!remaining.isEmpty()) {
            int end = remaining.length();
            if (measure.applyAsInt(remaining) > width) {
                end = 0;
                int space = -1;
                while (end < remaining.length()) {
                    int next = end + Character.charCount(remaining.codePointAt(end));
                    if (measure.applyAsInt(remaining.substring(0, next)) > width && end > 0) break;
                    if (Character.isWhitespace(remaining.charAt(end))) space = end;
                    end = next;
                }
                if (space > 0 && end < remaining.length()) end = space;
            }
            lines.add(remaining.substring(0, end).trim());
            remaining = remaining.substring(end).trim();
        }
        return lines;
    }

    public static final class Label {
        public final String text;
        public final int x;
        public final int y;
        public final int color;

        private Label(String text, int x, int y, int color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }
}
