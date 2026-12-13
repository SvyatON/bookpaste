package ru.svyaton.bookpaste;

import java.util.List;

public final class BookPagePolicy {
    private BookPagePolicy() {
    }

    public static int effectiveCount(List<String> pages) {
        int count = pages.size();
        while (count > 0 && pages.get(count - 1).isEmpty()) count--;
        return count;
    }

    public static boolean fits(List<String> pages, int pageLimit) {
        return pages.size() <= pageLimit || effectiveCount(pages) <= pageLimit;
    }
}
