package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.decks.WikiDeckFile;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.Assert.assertTrue;

public class WikiDeckFileTests {
    private static final Set<String> KNOWN = Set.of("1_172", "1_127", "13_54", "200_123", "7_297", "1_19o", "702_210042", "702_200093", "702_200027", "200_16", "203_11o1");

    private static WikiDeckFile read(String xml) throws WikiDeckFile.UnreadableDeckException {
        return WikiDeckFile.read(xml.getBytes(StandardCharsets.UTF_8), id -> KNOWN.contains(BlueprintModifiers.strip(id)));
    }

    private static void assertUnreadable(String xml) {
        assertThrows(WikiDeckFile.UnreadableDeckException.class, () -> read(xml));
    }

    @Test
    public void RealNamesAreAllowed() {
        for (String name : List.of("PANH TRM Sorgjerd LS 1996 Worlds.txt", "2020-worlds-d1-d'AmboiseDS-TTO.txt",
                "2022-mpc-Drew_L_-_day_1_(I_think)_-_DARK.txt", "PANH_Dark_Side_Super_Control!_Witkowski.txt",
                "PTat HD .prototype. DS 2001 DeckTech.txt", "Rock & Roll.txt", "M\u00fcller\u2019s Ma\u00f1ana.txt"))
            assertTrue(name, WikiDeckFile.isValidName(name));
    }

    @Test
    public void NamesThatPointElsewhereOrCarryMarkupAreRefused() {
        for (String name : new String[]{null, "", ".txt", "deck.xml", "a.txt.html", "../a.txt", "a..b.txt", "a/b.txt", "a\\b.txt",
                "https://evil.example/x.txt", "//evil.example/x.txt", "x@evil.example:80.txt", "a%2Fb.txt", "a?b.txt", "a#b.txt",
                "a\n.txt", "a\r\nHost: evil.txt", "a\u0000.txt", "<script>.txt", "a\"b.txt", "a|b.txt", "a".repeat(200) + ".txt"})
            assertFalse(String.valueOf(name), WikiDeckFile.isValidName(name));
        assertThrows(IllegalArgumentException.class, () -> WikiDeckFile.pathOf("../a.txt"));
    }

    @Test
    public void ThePathIsWhereTheWikiKeepsTheFile() {
        // Addresses the wiki itself gives for these files.
        assertEquals("1/13/PANH_All_Around_Perfect_Griswold_DS_1996.txt", WikiDeckFile.pathOf("PANH All Around Perfect Griswold DS 1996.txt"));
        assertEquals("1/13/PANH_All_Around_Perfect_Griswold_DS_1996.txt", WikiDeckFile.pathOf("pANH_All_Around_Perfect_Griswold_DS_1996.txt"));
        assertEquals("f/f6/2020-worlds-d1-d%27AmboiseDS-TTO.txt", WikiDeckFile.pathOf("2020-worlds-d1-d'AmboiseDS-TTO.txt"));
        assertEquals("5/56/2022-mpc-Drew_L_-_day_1_%28I_think%29_-_DARK.txt", WikiDeckFile.pathOf("2022-mpc-Drew L - day 1 (I think) - DARK.txt"));
    }

    @Test
    public void ARetiredCardIsFoundUnderItsNewIdAndNotCalledMissing() throws Exception {
        WikiDeckFile deck = read("<deck><card blueprintId=\"1_172\"/><cardOutsideDeck blueprintId=\"200_93\" title=\"A Useless Gesture\"/>"
                + "<cardOutsideDeck blueprintId=\"200_27*\" title=\"Goldenrod\"/><card blueprintId=\"200_16\"/><card blueprintId=\"200_94\" title=\"Death Star Sentry\"/></deck>");
        assertEquals(List.of("702_200093", "702_200027*"), deck.cardsOutsideDeck);
        // An id that now belongs to another card stays; a retired card this GEMP lacks is still named as missing.
        assertEquals(List.of("1_172", "200_16"), deck.cards);
        assertEquals(Map.of("Death Star Sentry", 1), deck.missing);
    }

    @Test
    public void TheDeckBuildersTableOfRetiredIdsIsTheServersTable() throws Exception {
        String js = java.nio.file.Files.readString(java.nio.file.Paths.get("src/main/web/js/gemp-016/cards/Card.js"));
        String table = js.substring(js.indexOf("static FormerBlueprintIds = {"), js.indexOf("};", js.indexOf("static FormerBlueprintIds = {")));
        java.util.regex.Matcher row = java.util.regex.Pattern.compile("\"(\\d+_\\d+)\": \"(702_\\d+)\"").matcher(table);
        int rows = 0;
        for (; row.find(); rows++)
            assertEquals(row.group(2), com.gempukku.swccgo.game.formats.OccupancyRewriter.currentIdOf(row.group(1)));
        assertEquals(23, rows);
    }

    @Test
    public void AFileMadeFromAWikiPageNamesTheDeckAndWhatWasLeftOut() throws Exception {
        WikiDeckFile deck = read("<deck><!-- deck: PVB7.1 Vile Culpepper DS 2010 Worlds --><!-- page: https://swccg.com/wiki/X -->"
                + "<!-- missing: 2x Bubo --><!-- not identified: 1x Blasted Orchid --><!-- other side: 1x Battle Plan --><card blueprintId=\"1_172\"/></deck>");
        assertEquals("PVB7.1 Vile Culpepper DS 2010 Worlds", deck.name);
        assertEquals(Map.of("Bubo", 2), deck.missing);
        assertEquals(Map.of("Blasted Orchid", 1), deck.notIdentified);
        assertEquals(Map.of("Battle Plan", 1), deck.otherSide);
        assertEquals(List.of("1_172"), deck.cards);
        assertEquals(null, read("<deck><card blueprintId=\"1_172\"/></deck>").name);
    }

    @Test
    public void OnlyANumberMakesThePageDecksName() {
        assertTrue(WikiDeckFile.isPageDeck("deck-12345.txt"));
        for (String name : new String[]{null, "deck-.txt", "deck-0.txt", "Deck-12.txt", "deck-12.txt.txt", "deck-tech.txt", "deck-1234567890.txt"})
            assertFalse(String.valueOf(name), WikiDeckFile.isPageDeck(name));
    }

    @Test
    public void AnOlderTextWithANumberedIdIsKept() throws Exception {
        WikiDeckFile deck = read("<deck><!-- Luke played: GEMP has no card with its text; 203_11o1 (Luke) stands in --><card blueprintId=\"203_11o1\"/><card blueprintId=\"203_11o1*\"/></deck>");
        assertEquals(List.of("203_11o1", "203_11o1*"), deck.cards);
        assertEquals(Map.of("203_11o1", Set.of("Luke")), deck.standIns);
    }

    @Test
    public void DeckAndOutsideCardsAreKeptApart() throws Exception {
        WikiDeckFile deck = read("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?><deck>"
                + "<card blueprintId=\"1_172\" horizontal=\"false\" title=\"Luke Skywalker\"/><card blueprintId=\"1_172\"/>"
                + "<card blueprintId=\"7_297~*\"/><cardOutsideDeck blueprintId=\"13_54\"/><card blueprintId=\"13_54\" cardOutsideDeck=\"true\"/></deck>");
        assertEquals(List.of("1_172", "1_172", "7_297*~"), deck.cards);
        assertEquals(List.of("13_54", "13_54"), deck.cardsOutsideDeck);
        assertTrue(deck.missing.isEmpty());
        assertTrue(deck.standIns.isEmpty());
    }

    @Test
    public void EveryKindOfCardIdIsRead() throws Exception {
        assertEquals(List.of("1_19o", "702_210042", "1_172*"),
                read("<deck><card blueprintId=\"1_19o\"/><card blueprintId=\"702_210042\"/><card blueprintId=\"1_172*\"/></deck>").cards);
    }

    @Test
    public void CardsGempLacksAreCountedAndNamed() throws Exception {
        WikiDeckFile deck = read("<deck><card blueprintId=\"1_172\"/><card blueprintId=\"999_1\" title=\"New  Card\"/>"
                + "<card blueprintId=\"999_1\" title=\"New Card\"/><card blueprintId=\"javascript:alert(1)\"/></deck>");
        assertEquals(List.of("1_172"), deck.cards);
        assertEquals(Map.of("New Card", 2, "a card without a name", 1), deck.missing);
    }

    @Test
    public void StandInCommentsNameTheCardThePlayerUsed() throws Exception {
        // Files list these comments together at the top, not above the card they are about.
        WikiDeckFile deck = read("<deck>\n<!-- Sith Fury (V) played: GEMP has no card with its text; 200_123 (Sith Fury) stands in; 1250_27 has the same text -->\n"
                + "<!-- Goldenrod (Virtual Set D) played: GEMP has no card with its text; 702_200027 (Goldenrod) stands in -->\n"
                + "<card blueprintId=\"1_172\"/>\n<card blueprintId=\"200_123*\" title=\"Sith Fury\"/>\n<!-- just a note -->\n<card blueprintId=\"1_127\"/>\n"
                + "<!-- stand-in: Yavin 4 (slip) -->\n<cardOutsideDeck blueprintId=\"13_54\"/></deck>");
        assertEquals(Map.of("200_123", Set.of("Sith Fury (V)"), "13_54", Set.of("Yavin 4 (slip)")), deck.standIns);
    }

    @Test
    public void MarkupInACardNameStaysTextAndIsCutShort() throws Exception {
        WikiDeckFile deck = read("<deck><card blueprintId=\"x\" title=\"&lt;img src=x onerror=alert(1)&gt;" + "y".repeat(500) + "\"/></deck>");
        String title = deck.missing.keySet().iterator().next();
        assertTrue(title.startsWith("<img src=x onerror=alert(1)>y"));
        assertTrue(title.length() <= 103);
    }

    @Test
    public void FilesThatAreNoDeckAreRefused() {
        assertUnreadable("");
        assertUnreadable("plain text");
        assertUnreadable("<html><body>404</body></html>");
        assertUnreadable("<deck></deck>");
        assertUnreadable("<deck><card blueprintId=\"1_172\">");
        assertUnreadable("<deck>" + "<card blueprintId=\"1_172\"/>".repeat(501) + "</deck>");
    }

    @Test
    public void EntitiesAreNeverRead() {
        assertUnreadable("<!DOCTYPE deck [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><deck><card blueprintId=\"9_9\" title=\"a\"/>&x;</deck>");
        assertUnreadable("<!DOCTYPE deck [<!ENTITY a \"aaaa\"><!ENTITY b \"&a;&a;&a;\">]><deck><card blueprintId=\"9_9\" title=\"&b;\"/></deck>");
    }

    @Test
    public void TheDeckNameIsTheFileName() {
        assertEquals("PANH TRM Sorgjerd LS 1996 Worlds", WikiDeckFile.deckNameOf("PANH_TRM_Sorgjerd_LS_1996_Worlds.txt"));
    }
}
