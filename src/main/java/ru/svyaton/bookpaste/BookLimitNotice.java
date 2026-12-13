package ru.svyaton.bookpaste;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BookLimitNotice {
    private BookLimitNotice() {
    }

    public static String message(String language, int limit) {
        String code = language != null && language.length() >= 2 ? language.substring(0, 2) : "";
        switch (code) {
            case "de": return "Auf diesem Server ist BookPaste installiert und begrenzt die Seitenzahl pro Buch auf " + limit + ". Das Buch wurde nicht gespeichert.";
            case "es": return "En este servidor está instalado BookPaste con un límite de páginas por libro: " + limit + ". No se ha guardado el libro.";
            case "fr": return "Sur ce serveur, BookPaste est installé et limite le nombre de pages par livre à " + limit + ". Le livre n’a pas été enregistré.";
            case "ja": return "このサーバーではBookPasteが導入され、本一冊あたりの上限は" + limit + "ページです。本は保存されませんでした。";
            case "pt": return "O BookPaste instalado neste servidor limita o número de páginas por livro a " + limit + ". O livro não foi salvo.";
            case "ru": return "На этом сервере установлен BookPaste с лимитом страниц на книгу: " + limit + ". Книга не сохранена.";
            case "uk": return "На цьому сервері встановлено BookPaste з лімітом сторінок на книгу: " + limit + ". Книгу не збережено.";
            case "zh": return "本服务器安装的 BookPaste 将每本书的页数限制为" + limit + "页。书未保存。";
            default: return "BookPaste is installed on this server and limits the number of pages per book to " + limit + ". The book was not saved.";
        }
    }

    public interface Editor {
        void bookpaste$onBookOpened();
    }

    public interface Host {
        History bookpaste$openingHistory();
    }

    public static final class History {
        private final Map<UUID, Object> opened = new HashMap<>();
        private int limit;
        private Object revision;

        private void observe(int limit) {
            if (limit == this.limit) return;
            this.limit = limit;
            this.revision = new Object();
        }

        private boolean shouldWarn(UUID player, int limit) {
            observe(limit);
            Object previous = this.opened.put(player, this.revision);
            return previous == null ? limit < 100 : previous != this.revision;
        }
    }

    public static void limitApplied(Object server, int limit) {
        if (!(server instanceof Host)) return;
        History history = ((Host) server).bookpaste$openingHistory();
        if (history != null) history.observe(limit);
    }

    public static boolean shouldWarnOnOpen(Object server, UUID player, int limit) {
        if (!(server instanceof Host)) return false;
        History history = ((Host) server).bookpaste$openingHistory();
        return history != null && history.shouldWarn(player, limit);
    }

    public static String opening(String language, int limit) {
        String code = language != null && language.length() >= 2 ? language.substring(0, 2) : "";
        switch (code) {
            case "de":
                return limit < 100
                        ? "Seiten pro Buch: " + limit + ". Dieses Limit legt BookPaste auf diesem Server fest."
                        : "Editorlimit: 100 Seiten. Das BookPaste-Limit auf diesem Server hat sich geändert.";
            case "es":
                return limit < 100
                        ? "Páginas por libro: " + limit + ". Es el límite de BookPaste en este servidor."
                        : "Editor: 100 páginas máx. El límite de BookPaste en este servidor ha cambiado.";
            case "fr":
                return limit < 100
                        ? "Pages par livre : " + limit + ". C’est la limite fixée par BookPaste sur ce serveur."
                        : "Éditeur : 100 pages max. La limite de BookPaste sur ce serveur a changé.";
            case "ja":
                return limit < 100
                        ? "一冊の上限：" + limit + "ページ。このサーバーのBookPasteで設定された上限です。"
                        : "編集上限：100ページ。このサーバーのBookPasteの上限が変更されました。";
            case "pt":
                return limit < 100
                        ? "Páginas por livro: " + limit + ". É o limite do BookPaste neste servidor."
                        : "Editor: 100 páginas no máximo. O limite do BookPaste neste servidor mudou.";
            case "ru":
                return limit < 100
                        ? "Лимит: " + limit + " стр. на книгу. Это ограничение BookPaste на этом сервере."
                        : "Лимит редактора: 100 стр. Лимит сервера в BookPaste изменился.";
            case "uk":
                return limit < 100
                        ? "Ліміт: " + limit + " стор. на книгу. Це обмеження BookPaste на цьому сервері."
                        : "Ліміт редактора: 100 стор. Ліміт сервера в BookPaste змінився.";
            case "zh":
                return limit < 100
                        ? "每本书上限：" + limit + "页。这是本服务器的 BookPaste 页数限制。"
                        : "编辑器上限：100页。本服务器的 BookPaste 页数限制已更改。";
            default:
                return limit < 100
                        ? "Page limit: " + limit + " per book. This is the BookPaste limit on this server."
                        : "Editor limit: 100 pages. The BookPaste limit on this server has changed.";
        }
    }
}
