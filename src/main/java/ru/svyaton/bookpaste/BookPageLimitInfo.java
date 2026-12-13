package ru.svyaton.bookpaste;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class BookPageLimitInfo {
    private final int pages;
    private final int confirmed;
    private final String protocol;
    private final int protocolPages;
    private final int protocolLength;

    BookPageLimitInfo(Object connection, int pages) {
        this(connection, pages, null, 0, 0);
    }

    BookPageLimitInfo(Object connection, int pages, String protocol, int protocolPages, int protocolLength) {
        this.pages = pages;
        this.confirmed = ServerBookCapabilities.confirmedPageLimit(connection);
        this.protocol = protocol;
        this.protocolPages = protocolPages;
        this.protocolLength = protocolLength;
    }

    boolean sameAs(BookPageLimitInfo other) {
        return other != null && pages == other.pages && confirmed == other.confirmed
                && Objects.equals(protocol, other.protocol) && protocolPages == other.protocolPages
                && protocolLength == other.protocolLength;
    }

    String value() {
        return Integer.toString(pages == Integer.MAX_VALUE ? 0 : pages);
    }

    List<String> explain(BookPasteConfigLayout.Localize text) {
        List<String> lines = new ArrayList<>(2);
        if (confirmed == Integer.MAX_VALUE) {
            lines.add(text.get("pages.source_unlimited"));
        } else if (confirmed != 0) {
            lines.add(text.get("pages.source_server", confirmed));
        }
        if (protocol != null) {
            lines.add(text.get("pages.source_protocol", protocol, protocolPages, protocolLength));
        } else if (pages < (confirmed == 0 ? BookPasteBookLimits.MAX_PAGE_COUNT : confirmed)) {
            lines.add(text.get("pages.source_client", pages));
        } else if (confirmed == 0) {
            lines.add(text.get("pages.source_default", BookPasteBookLimits.MAX_PAGE_COUNT));
        }
        return lines;
    }
}
