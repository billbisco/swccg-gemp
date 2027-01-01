package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.game.formats.OccupancyRewriter;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A GEMP importable deck file from the wiki ("PANH TRM Sorgjerd LS 1996 Worlds.txt"): which names are allowed, where
 * the wiki keeps the file, and what is in it.
 * <p>
 * Anyone who can edit the wiki can write such a file, so nothing in it is trusted. Only card ids that this GEMP knows
 * are taken from it. The only words kept are the names of cards GEMP lacks, cut short, and the page shows them as text.
 */
public final class WikiDeckFile {
    public static final int MAX_NAME_LENGTH = 160;
    public static final int MAX_CARDS = 500;
    private static final int MAX_TITLE_LENGTH = 100;
    private static final String EXTENSION = ".txt";

    /** Letters, digits, space, underscore and the few marks deck file names use. No slash, percent, colon, quote or angle bracket. */
    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N} _!&'\u2019()+,.~-]*\\.txt");
    /** The file made from the wiki page with this number; no uploaded file has such a name. */
    private static final Pattern PAGE_DECK = Pattern.compile("deck-[1-9]\\d{0,8}\\.txt");
    /** 1_172, 13_3o, 203_11o1 (a second older text), 12_45ai, with or without picture marks */
    private static final String ID = "\\d{1,4}_\\d{1,6}[a-zA-Z]{0,3}\\d?";
    private static final Pattern CARD_ID = Pattern.compile(ID + "[\\^*~]{0,3}");
    /** "Sith Fury (V) played: GEMP has no card with its text; 200_123 (Sith Fury) stands in", anywhere in the file */
    private static final Pattern STANDS_IN = Pattern.compile("^(.{1,200}?) played: [^;]*; (" + ID + ")[\\^*~]{0,3} .*\\bstands in\\b.*$", Pattern.DOTALL);
    /** "stand-in: Sith Fury (V)", on the line above the card */
    private static final Pattern STAND_IN = Pattern.compile("^stand-in:\\s*(.{1,200})$", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    /** "deck: PVB7.1 Vile Culpepper DS 2010 Worlds", in a file made from a wiki page */
    private static final Pattern DECK_NAME = Pattern.compile("^deck:\\s*(.{3,100})$");
    /** "missing: 2x Bubo", "not identified: 1x Blasted Orchid", "other side: 1x Battle Plan" */
    private static final Pattern LEFT_OUT = Pattern.compile("^(missing|not identified|other side): (\\d{1,2})x (.{1,300})$");

    /** The file is not a deck this GEMP can read. */
    public static final class UnreadableDeckException extends Exception {
        UnreadableDeckException(String message) {
            super(message);
        }
    }

    public final List<String> cards = new ArrayList<>();
    public final List<String> cardsOutsideDeck = new ArrayList<>();
    /** Name (or id) of each card GEMP lacks, and how many copies the file has. */
    public final Map<String, Integer> missing = new LinkedHashMap<>();
    /** Words on the deck sheet that nobody could match to a card. */
    public final Map<String, Integer> notIdentified = new LinkedHashMap<>();
    /** Cards of the other side that the player listed. */
    public final Map<String, Integer> otherSide = new LinkedHashMap<>();
    /** The name the file gives the deck, or null. */
    public String name;
    /** The card the player used, by the id of the card that stands in for it. */
    public final Map<String, Set<String>> standIns = new LinkedHashMap<>();

    /** Cards that the file has with an older text than the one in force on the day of the deck: the id they are read as, and the name of what the file has.
     *  Only filled in by the import of the deck catalogue, which knows the day. */
    public final Map<String, String> newerTexts = new LinkedHashMap<>();

    /** The day of the deck as far as it is known ("2001-07-14", "2001-07") and its format, both or {@code null}. Only the deck catalogue knows them. */
    public String date, format;

    WikiDeckFile() {
    }

    public static boolean isValidName(String name) {
        return name != null && name.length() <= MAX_NAME_LENGTH && !name.contains("..") && NAME.matcher(name).matches();
    }

    public static boolean isPageDeck(String name) {
        return name != null && PAGE_DECK.matcher(name).matches();
    }

    /** The name the deck gets when it is saved, unless the player types another one. */
    public static String deckNameOf(String fileName) {
        return fileName.substring(0, fileName.length() - EXTENSION.length()).replace('_', ' ').replaceAll(" +", " ").trim();
    }

    /**
     * Where MediaWiki keeps an uploaded file below its images folder: a folder from the MD5 of the name, then the name.
     * MediaWiki writes spaces as underscores and starts every name with a capital.
     */
    public static String pathOf(String fileName) {
        if (!isValidName(fileName))
            throw new IllegalArgumentException("not a deck file name");
        String key = fileName.replaceAll("[ _]+", "_");
        int first = key.codePointAt(0);
        // One letter stays one letter: PHP leaves a leading "ß" as it is, and so does Character.toUpperCase.
        key = new StringBuilder().appendCodePoint(Character.toUpperCase(first)).append(key.substring(Character.charCount(first))).toString();
        String hash = md5(key);
        return hash.charAt(0) + "/" + hash.substring(0, 2) + "/" + URLEncoder.encode(key, StandardCharsets.UTF_8);
    }

    private static String md5(String text) {
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("MD5").digest(text.getBytes(StandardCharsets.UTF_8)))
                hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @param content the file
     * @param isCard whether this GEMP has a card with that id
     */
    public static WikiDeckFile read(byte[] content, Predicate<String> isCard) throws UnreadableDeckException {
        Element root = parse(content).getDocumentElement();
        if (root == null || !root.getTagName().equals("deck"))
            throw new UnreadableDeckException("not a deck file");

        WikiDeckFile deck = new WikiDeckFile();
        Map<String, Set<String>> standInsById = new LinkedHashMap<>();
        String playedCard = null;
        int count = 0;
        for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node.getNodeType() == Node.COMMENT_NODE) {
                String comment = node.getNodeValue().trim();
                Matcher standsIn = STANDS_IN.matcher(comment);
                Matcher standIn = STAND_IN.matcher(comment);
                if (standsIn.matches())
                    addStandIn(standInsById, standsIn.group(2), clean(standsIn.group(1)));
                else if (standIn.matches())
                    playedCard = clean(standIn.group(1));
                else
                    deck.readNote(comment);
                continue;
            }
            if (!(node instanceof Element))
                continue;
            Element card = (Element) node;
            boolean outside = card.getTagName().equals("cardOutsideDeck") || "true".equals(card.getAttribute("cardOutsideDeck"));
            if (!outside && !card.getTagName().equals("card"))
                continue;
            if (++count > MAX_CARDS)
                throw new UnreadableDeckException("too many cards");

            String id = knownId(card.getAttribute("blueprintId").trim(), isCard);
            if (id != null) {
                (outside ? deck.cardsOutsideDeck : deck.cards).add(id);
                if (playedCard != null)
                    addStandIn(standInsById, BlueprintModifiers.strip(id), playedCard);
            } else {
                String title = clean(card.getAttribute("title"));
                deck.missing.merge(title.isEmpty() ? "a card without a name" : title, 1, Integer::sum);
            }
            playedCard = null;
        }
        if (count == 0)
            throw new UnreadableDeckException("no cards");
        // Only cards that are really in the deck; a stand-in GEMP lacks as well is already named as missing.
        for (List<String> cards : List.of(deck.cards, deck.cardsOutsideDeck)) {
            for (String id : cards) {
                Set<String> played = standInsById.get(BlueprintModifiers.strip(id));
                if (played != null)
                    deck.standIns.put(BlueprintModifiers.strip(id), played);
            }
        }
        return deck;
    }

    /** The id as this GEMP has the card, or {@code null} when it has none. */
    static String knownId(String id, Predicate<String> isCard) {
        if (!CARD_ID.matcher(id).matches())
            return null;
        if (isCard.test(id))
            return BlueprintModifiers.normalize(id);
        // A retired card: files keep its old id (200_93), GEMP has it under a new one (702_200093).
        String current = OccupancyRewriter.currentIdOf(id);
        return current != null && isCard.test(current) ? BlueprintModifiers.normalize(current) : null;
    }

    private void readNote(String comment) {
        Matcher deckName = DECK_NAME.matcher(comment);
        Matcher leftOut = LEFT_OUT.matcher(comment);
        if (deckName.matches() && name == null)
            name = clean(deckName.group(1));
        else if (leftOut.matches()) {
            Map<String, Integer> cards = leftOut.group(1).equals("missing") ? missing : leftOut.group(1).equals("other side") ? otherSide : notIdentified;
            if (cards.size() < MAX_CARDS)
                cards.merge(clean(leftOut.group(3)), Integer.parseInt(leftOut.group(2)), Integer::sum);
        }
    }

    private static void addStandIn(Map<String, Set<String>> standIns, String blueprintId, String playedCard) {
        if (!playedCard.isEmpty())
            standIns.computeIfAbsent(blueprintId, k -> new LinkedHashSet<>()).add(playedCard);
    }

    private static Document parse(byte[] content) throws UnreadableDeckException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // No DTD at all, so no entities: neither "billion laughs" nor files or addresses read through the XML.
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new QuietErrorHandler());
            return builder.parse(new InputSource(new ByteArrayInputStream(content)));
        } catch (Exception e) {
            throw new UnreadableDeckException("not readable as XML");
        }
    }

    private static String clean(String title) {
        String oneLine = title.replaceAll("[\\p{Cntrl}\\p{Cf}\\s]+", " ").trim();
        return oneLine.length() <= MAX_TITLE_LENGTH ? oneLine : oneLine.substring(0, MAX_TITLE_LENGTH).trim() + "...";
    }

    /** The default handler prints to stderr; a broken wiki file is no server error. */
    private static final class QuietErrorHandler implements ErrorHandler {
        @Override
        public void warning(SAXParseException e) {
        }

        @Override
        public void error(SAXParseException e) throws SAXParseException {
            throw e;
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXParseException {
            throw e;
        }
    }
}
