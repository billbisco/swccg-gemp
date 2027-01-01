package com.gempukku.swccgo.async;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** Play as an icon on a phone's home screen (swccg-guild/work#239). */
public class HomeScreenTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws Exception {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void TheManifestHasWhatBrowsersAskFor() throws Exception {
        String text = read("manifest.webmanifest");
        JSONObject manifest = (JSONObject) new JSONParser().parse(text);
        assertEquals("SWCCG Play", manifest.get("name"));
        assertEquals("standalone", manifest.get("display"));
        //test1: only Play's own pages: the wiki and the forum on the same host keep opening in the browser
        assertEquals("./", manifest.get("scope"));
        assertEquals("./", manifest.get("start_url"));
        assertFalse(text.toLowerCase(Locale.ROOT).contains("star wars"));
        //test2: each icon is there in the size it says, 192 and 512 among them
        String sizes = "";
        for (Object o : (JSONArray) manifest.get("icons")) {
            JSONObject icon = (JSONObject) o;
            BufferedImage image = ImageIO.read(WEB.resolve((String) icon.get("src")).toFile());
            assertEquals(icon.get("sizes"), image.getWidth() + "x" + image.getHeight());
            sizes += icon.get("sizes") + " " + icon.get("purpose") + ";";
        }
        assertEquals("192x192 any;512x512 any;512x512 maskable;", sizes);
    }

    @Test
    public void ThePagesNameIt() throws Exception {
        for (String page : new String[]{"index.html", "guest.html", "hall.html"}) {
            String html = read(page);
            assertTrue(html.contains("<link rel=\"manifest\" href=\"manifest.webmanifest\">"), page);
            assertTrue(html.contains("<link rel=\"apple-touch-icon\" href=\"images/app/apple-touch-icon-180.png\">"), page);
        }
        BufferedImage apple = ImageIO.read(WEB.resolve("images/app/apple-touch-icon-180.png").toFile());
        assertEquals(180, apple.getWidth());
        assertFalse(apple.getColorModel().hasAlpha(), "an iPhone shows what is transparent as black");
    }

    /** Just opened from the home screen, Chrome on Android can count an address bar into dvh that is not there. */
    @Test
    public void AsAnAppNoPageIsAsHighAsDvhSays() throws Exception {
        String hall = read("css/gemp-001/hallPhone.css");
        assertTrue(hall.contains("@media not all and (display-mode: standalone) { html, body { height: 100dvh; } }"));
        assertEquals(1, hall.split("height: 100dvh;", -1).length - 1, "only there");
        for (String[] page : new String[][]{{"sabacc", "html, body, #sabacc-viewport"}, {"wompHunt", "#hunt"}, {"senate", "#senate"}, {"senateBattle", "#senate"}}) {
            String css = read("css/gemp-001/" + page[0] + ".css");
            int app = css.indexOf("@media (display-mode: standalone) { " + page[1] + " { height: 100%; } }");
            assertTrue(app > css.indexOf("height: 100dvh;"), page[0] + ": after the rule it replaces");
        }
    }
}
