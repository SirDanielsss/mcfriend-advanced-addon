package net.donila.friend.mind;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;


public final class Transcript {
    private static final int KEEP = 60;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Deque<Transcript.Entry> ENTRIES = new ArrayDeque<>();
    private static String systemPrompt = "";

    private Transcript() {
    }

    public static synchronized void init() {
        write();
    }

    public static synchronized void rememberSystem(String prompt) {
        systemPrompt = prompt;
    }

    public static synchronized void add(String sent, String got, long millis, boolean failed) {
        ENTRIES.addFirst(new Transcript.Entry(LocalTime.now().format(CLOCK), sent, got, millis, failed));

        while (ENTRIES.size() > 60) {
            ENTRIES.removeLast();
        }

        write();
    }

    public static Path file() {
        return Platform.get().gameDir().resolve("mcfriend-chat.html");
    }

    private static void write() {
        StringBuilder html = new StringBuilder(8192);
        html.append(
            "<!doctype html><html lang=\"ru\"><head><meta charset=\"utf-8\">\n<meta http-equiv=\"refresh\" content=\"3\">\n<title>Что говорит друг</title>\n<style>\nbody{background:#0f1218;color:#e7eaf0;font:14px/1.55 \"Segoe UI\",system-ui,sans-serif;\n     margin:0;padding:24px;max-width:1000px}\nh1{font-size:18px;margin:0 0 4px}\n.sub{color:#6d7789;font:12px \"Cascadia Mono\",Consolas,monospace;margin-bottom:20px}\ndetails{background:#161a22;border:1px solid #262d39;border-radius:8px;\n        padding:10px 14px;margin-bottom:20px}\nsummary{cursor:pointer;color:#99a3b4;font-size:13px}\npre{white-space:pre-wrap;word-break:break-word;margin:10px 0 0;\n    font:12px/1.5 \"Cascadia Mono\",Consolas,monospace;color:#99a3b4}\n.turn{border:1px solid #262d39;border-radius:8px;margin-bottom:12px;overflow:hidden}\n.head{display:flex;gap:14px;align-items:baseline;background:#1c212b;\n      padding:7px 14px;font:11px \"Cascadia Mono\",Consolas,monospace;color:#6d7789}\n.head .ms{margin-left:auto}\n.slow{color:#e0a041}\n.sent{padding:10px 14px;border-bottom:1px solid #1f2530}\n.sent pre{margin:0;color:#7ba0ef}\n.got{padding:12px 14px;font-size:15px;color:#e7eaf0}\n.got.bad{color:#e0808f;font:12px \"Cascadia Mono\",Consolas,monospace}\n.empty{color:#6d7789;padding:40px 0;text-align:center}\n</style></head><body>\n<h1>Что говорит друг</h1>\n<div class=\"sub\">страница обновляется сама каждые 3 секунды &middot; новые сверху</div>\n"
        );
        html.append("<details><summary>Характер — уходит в каждый запрос отдельной ролью</summary><pre>")
            .append(escape(systemPrompt.isEmpty() ? "(ещё не было ни одного запроса)" : systemPrompt))
            .append("</pre></details>\n");
        if (ENTRIES.isEmpty()) {
            html.append("<div class=\"empty\">Пока ничего. Поставь перед ним руду.</div>\n");
        }

        for (Transcript.Entry e : ENTRIES) {
            html.append("<div class=\"turn\"><div class=\"head\"><span>")
                .append(e.time())
                .append("</span><span class=\"ms")
                .append(e.millis() > 4000L ? " slow" : "")
                .append("\">")
                .append(e.millis())
                .append(" мс</span></div>\n<div class=\"sent\"><pre>")
                .append(escape(e.sent()))
                .append("</pre></div>\n<div class=\"got")
                .append(e.failed() ? " bad" : "")
                .append("\">")
                .append(escape(e.got()))
                .append("</div></div>\n");
        }

        html.append("</body></html>");

        try {
            Files.writeString(file(), html.toString(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            McFriend.LOGGER.warn("Не смог записать протокол: {}", ex.getMessage());
        }
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private record Entry(String time, String sent, String got, long millis, boolean failed) {
    }
}
