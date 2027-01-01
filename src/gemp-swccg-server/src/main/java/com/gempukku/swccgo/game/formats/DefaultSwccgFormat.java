package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.cards.packs.RarityReader;
import com.gempukku.swccgo.cards.packs.SetRarity;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.collection.LegacyCardPool;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.time.LocalDate;
import java.util.*;

public class DefaultSwccgFormat implements SwccgFormat, Cloneable {
    private SwccgCardBlueprintLibrary _library;
    private String _code;
    private String _name;
    private boolean _downloadBattlegroundRule;
    private boolean _loreHeroicRule;
    private boolean _jpSealedRule;
    private boolean _playtesting;
    private int _requiredDeckSize = 60;
    private int _minDeckSize = 60;
    private int _maxDeckSize = 60;
    private int _minDeckSizeOption = com.gempukku.swccgo.game.DeckSize.MIN_SUPPORTED;
    private int _maxDeckSizeOption = com.gempukku.swccgo.game.DeckSize.MAX_SUPPORTED;
    private boolean _skipFormatPool;
    // Older text states of printings (2_45o, 2_45d; docs/legacy-versions.md "Text states") are legal here
    private boolean _textStates;
    private boolean _packRule;
    // swccg-guild/work#141: Anything Goes decks may hold several Objectives; the player chooses one at game start
    private boolean _multipleObjectives;
    private int _defaultGameTimerMinutes = 60;
    private boolean _startingCredits;
    // Virtual Modern occupancy: former PC ids rewrite to 701/702 when this date is strictly before until
    private LocalDate _occupancyDate;
    // A dated pool: its first and last day. Older texts that were in force on one of them are legal; no last day = still open
    private LocalDate _textsFrom;
    private LocalDate _textsUntil;
    private CardTextSelection _cardTexts;

    @Override
    public boolean supportsStartingCredits() { return _startingCredits; }

    @Override
    public boolean allowsMultipleObjectives() { return _multipleObjectives; }

    protected void setStartingCredits(boolean enabled) { _startingCredits = enabled; }
    private List<String> _bannedIcons = new ArrayList<String>();
    private List<String> _bannedCards = new ArrayList<String>();
    private List<String> _restrictedCards = new ArrayList<String>();
    private List<String> _validCards = new ArrayList<String>();
    private List<Integer> _validSets = new ArrayList<Integer>();
    private List<String> _bannedRarity = new ArrayList<String>();
    private Map<Integer, SetRarity> _rarity = new HashMap<Integer, SetRarity>();
    private volatile List<SwccgCardBlueprint> _allCardBlueprints;
    private final Object _allCardBlueprintsLock = new Object();
    private String _tenetsLink;

    public DefaultSwccgFormat(SwccgCardBlueprintLibrary library, String name, boolean downloadBattlegroundRule, boolean loreHeroicRule, boolean jpSealedRule, boolean playtesting) {
        _library = library;
        _name = name;
        _downloadBattlegroundRule = downloadBattlegroundRule;
        _loreHeroicRule = loreHeroicRule;
        _jpSealedRule = jpSealedRule;
        _playtesting = playtesting;

        RarityReader rarityReader = new RarityReader();
        _rarity.put(15, rarityReader.getSetRarity("15"));
        for (int i = 1; i < (1 + CardCounts.FULL_SETS_CARD_COUNTS.length); i++) {
            _rarity.put(i, rarityReader.getSetRarity(String.valueOf(i)));
        }
        for (int i = 101; i < (101 + CardCounts.PREMIUM_SETS_CARD_COUNTS.length); i++) {
            _rarity.put(i, rarityReader.getSetRarity(String.valueOf(i)));
        }
        for (int i = 200; i < (200 + CardCounts.VIRTUAL_SETS_CARD_COUNTS.length); i++) {
            _rarity.put(i, rarityReader.getSetRarity(String.valueOf(i)));
        }
        for (int i = 301; i < (301 + CardCounts.VIRTUAL_PREMIUM_SETS_CARD_COUNTS.length); i++) {
            _rarity.put(i, rarityReader.getSetRarity(String.valueOf(i)));
        }
    }

    public void setCode(String code) {
        _code = code;
    }

    @Override
    public String getCode() {
        return _code;
    }

    @Override
    public String getName() {
        return _name;
    }

    @Override
    public boolean hasDownloadBattlegroundRule() {
        return _downloadBattlegroundRule;
    }

    @Override
    public boolean hasLoreHeroicRule() {
        return _loreHeroicRule;
    }

    @Override
    public boolean hasJpSealedRule() {
        return _jpSealedRule;
    }

    @Override
    public boolean isPlaytesting() {
        return _playtesting;
    }

    @Override
    public List<Integer> getValidSets() {
        return Collections.unmodifiableList(_validSets);
    }

    @Override
    public List<String> getBannedCards() {
        return Collections.unmodifiableList(_bannedCards);
    }

    @Override
    public List<String> getBannedIcons() {
        return Collections.unmodifiableList(_bannedIcons);
    }

    @Override
    public List<String> getBannedRarities() {
        return Collections.unmodifiableList(_bannedRarity);
    }

    @Override
    public List<String> getRestrictedCards() {
        return Collections.unmodifiableList(_restrictedCards);
    }

    @Override
    public List<String> getValidCards() {
        return Collections.unmodifiableList(_validCards);
    }

    @Override
    public int getRequiredDeckSize() {
        return _requiredDeckSize;
    }

    @Override
    public int getMinimumDeckSize() {
        return _minDeckSize;
    }

    @Override
    public int getMaximumDeckSize() {
        return _maxDeckSize;
    }

    @Override
    public boolean skipsFormatPool() {
        return _skipFormatPool;
    }

    protected void setRequiredDeckSize(int requiredDeckSize) {
        _requiredDeckSize = requiredDeckSize;
        _minDeckSize = requiredDeckSize;
        _maxDeckSize = requiredDeckSize;
    }

    /** The smallest deck size that may be chosen at setup (#80); swccgFormats.json {@code minDeckSizeOption}. */
    protected void setMinDeckSizeOption(int minDeckSizeOption) {
        _minDeckSizeOption = minDeckSizeOption;
    }

    @Override
    public int getMinDeckSizeOption() {
        return _minDeckSizeOption;
    }

    /** The largest deck size that may be chosen at setup (#120); swccgFormats.json {@code maxDeckSizeOption}. */
    protected void setMaxDeckSizeOption(int maxDeckSizeOption) {
        _maxDeckSizeOption = maxDeckSizeOption;
    }

    @Override
    public int getMaxDeckSizeOption() {
        return _maxDeckSizeOption;
    }

    protected void setDeckSizeRange(int minDeckSize, int maxDeckSize) {
        _minDeckSize = minDeckSize;
        _maxDeckSize = maxDeckSize;
        _requiredDeckSize = maxDeckSize;
    }

    /** Allows older text states of printings (e.g. 2_45o, 2_45d); Anything Goes only (docs/legacy-versions.md). */
    protected void setPackRule(boolean packRule) {
        _packRule = packRule;
    }

    @Override
    public boolean hasPackRule() {
        return _packRule;
    }

    protected void setTextStates(boolean textStates) {
        _textStates = textStates;
    }

    public boolean allowsTextStates() {
        return _textStates;
    }

    protected void setSkipFormatPool(boolean skipFormatPool) {
        _skipFormatPool = skipFormatPool;
    }

    protected void setMultipleObjectives(boolean multipleObjectives) {
        _multipleObjectives = multipleObjectives;
    }

    protected void setTextsInForce(LocalDate from, LocalDate until) {
        _textsFrom = from;
        _textsUntil = until;
    }

    /** Whether this older text was in force on a day of this format's period. Without a period (every format but the dated pools): no. */
    private boolean isTextOfPeriod(String blueprintId) {
        if (_textsFrom == null)
            return false;
        SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(blueprintId);
        TextState state = card == null ? null : card.getTextState();
        if (state == null || state.supersededOn() == null || !state.supersededOn().isAfter(_textsFrom))
            return false;
        // The first text of a card was there from its set on; the day GEMP has for it can be that of the oldest picture that was found
        return TextState.ORIGINAL.equals(TextState.stateOf(blueprintId)) || _textsUntil == null || state.printedOn() != null && !state.printedOn().isAfter(_textsUntil);
    }

    protected void setOccupancyDate(LocalDate occupancyDate) {
        _occupancyDate = occupancyDate;
    }

    @Override
    public LocalDate getOccupancyDate() {
        return _occupancyDate;
    }

    @Override
    public SwccgDeck applyOccupancy(SwccgDeck deck) {
        return OccupancyRewriter.applyDeck(deck, _occupancyDate);
    }

    /** The cards that are played with another text here than their current one: {card id: id of the text}. */
    public Map<String, String> getCardTextOverrides() {
        return _cardTexts == null ? Map.of() : _cardTexts.choices();
    }

    protected void setCardTextOverrides(Map<String, String> choices) {
        _cardTexts = new CardTextSelection(_library, choices);
        _allCardBlueprints = null;
    }

    /**
     * Per-game snapshot of the loaded metadata, replacing only immutable text selection and its derived pool cache.
     * Loaded format metadata is read-only during play; the library format is never changed by a table's option.
     */
    DefaultSwccgFormat withCardTextChoice(String family, String selected) {
        try {
            DefaultSwccgFormat copy = (DefaultSwccgFormat) super.clone();
            CardTextSelection previous = _cardTexts != null ? _cardTexts : new CardTextSelection(_library, Map.of());
            copy._cardTexts = previous.withForcedChoice(family, selected);
            copy._allCardBlueprints = null;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public SwccgDeck resolveDeck(SwccgDeck deck) {
        SwccgDeck occupied = applyOccupancy(deck);
        return _cardTexts == null ? occupied : _cardTexts.apply(occupied);
    }

    @Override
    public String resolveCardId(String cardId) {
        String occupied = OccupancyRewriter.apply(cardId, _occupancyDate);
        return _cardTexts == null ? occupied : _cardTexts.resolve(occupied);
    }

    @Override
    public int getDefaultGameTimerMinutes() {
        return _defaultGameTimerMinutes;
    }

    protected void setDefaultGameTimerMinutes(int defaultGameTimerMinutes) {
        _defaultGameTimerMinutes = defaultGameTimerMinutes;
    }



    protected void addBannedCard(String baseBlueprintId) {
        if (baseBlueprintId.contains("-")) {
            String[] parts = baseBlueprintId.split("_");
            String set = parts[0];
            int from = Integer.parseInt(parts[1].split("-")[0]);
            int to = Integer.parseInt(parts[1].split("-")[1]);
            for (int i = from; i <= to; i++)
                _bannedCards.add(set + "_" + i);
        } else
            _bannedCards.add(baseBlueprintId);
    }

    public void addTenetsLink(String tenetsLink) {
        _tenetsLink = tenetsLink;
    }

    public String getTenetsLink() {
        return _tenetsLink;
    }

    protected void addRestrictedCard(String baseBlueprintId) {
        if (baseBlueprintId.contains("-")) {
            String[] parts = baseBlueprintId.split("_");
            String set = parts[0];
            int from = Integer.parseInt(parts[1].split("-")[0]);
            int to = Integer.parseInt(parts[1].split("-")[1]);
            for (int i = from; i <= to; i++)
                _restrictedCards.add(set + "_" + i);
        } else
            _restrictedCards.add(baseBlueprintId);
    }

    protected void addValidCard(String baseBlueprintId) {
        if (baseBlueprintId.contains("-")) {
            String[] parts = baseBlueprintId.split("_");
            String set = parts[0];
            int from = Integer.parseInt(parts[1].split("-")[0]);
            int to = Integer.parseInt(parts[1].split("-")[1]);
            for (int i = from; i <= to; i++)
                _validCards.add(set + "_" + i);
        } else
            _validCards.add(baseBlueprintId);
    }

    protected void addBannedIcon(String iconString) {
        Icon icon = Icon.getIconFromName(iconString);
        if (icon != null) {
            _bannedIcons.add(iconString);
        }
    }

    protected void addBannedRarity(String bannedRarity) {
        Rarity rarity = Rarity.getRarityFromString(bannedRarity);
        if (rarity != null) {
            _bannedRarity.add(bannedRarity);
        }

    }

    protected void addValidSet(int setNo) {
        _validSets.add(setNo);
    }

    @Override
    public void validateCard(String blueprintId, boolean skipIfNotExists) throws DeckInvalidException {
        validateCard(blueprintId, skipIfNotExists, _validSets);
    }

    /**
     * Checks one card against this format's pool, with {@code validSets} in place of the format's own sets (a
     * tournament's custom card pool, #222). Everything else is the format's: banned cards, icons and rarities.
     */
    void validateCard(String blueprintId, boolean skipIfNotExists, List<Integer> validSets) throws DeckInvalidException {
        if (_cardTexts != null)
            blueprintId = _cardTexts.resolve(blueprintId);
        String listedBlueprintId = blueprintId;
        blueprintId = _library.getBaseBlueprintId(blueprintId);
        SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(blueprintId);
        if (blueprint == null) {
            if (skipIfNotExists)
                return;

            throw new DeckInvalidException("<span class=\"validate-invalid-card\">" + blueprintId + "</span> card not permitted in this format.");
        }

        String fullName = GameUtils.getFullName(_library.getSwccgoCardBlueprint(blueprintId));

        if (blueprint.getCardCategory() == CardCategory.GAME_AID)
            throw new DeckInvalidException("Deck contains card type, from card <span class=\"validate-invalid-card-type\">" + fullName + "</span>, not permitted in this format.");

        // An older text state (2_45o, 2_45d) is legal only where the format allows text states (docs/legacy-versions.md)
        // (an aliased state, 15_1o, is checked by the id in the deck: its base id is the bare card)
        if (TextState.isTextStateBlueprint(listedBlueprintId) && !_textStates && !isTextOfPeriod(listedBlueprintId)
                && (_cardTexts == null || !_cardTexts.selects(listedBlueprintId)))
            throw new DeckInvalidException("Deck contains an older text of a card, <span class=\"validate-invalid-card-set\">" + fullName + "</span>, not permitted in this format.");

        if (_validCards.contains(blueprintId) || _validCards.contains(listedBlueprintId)
                || (_textsFrom != null && TextState.isTextStateBlueprint(listedBlueprintId) && _validCards.contains(TextState.currentIdOf(listedBlueprintId))))
            return;

        if (!validSets.isEmpty() && !isValidInSets(listedBlueprintId, validSets) && !isValidInSets(blueprintId, validSets))
            throw new DeckInvalidException("Deck contains card, <span class=\"validate-invalid-card-set\">" + fullName + "</span>, from set banned in this format.");

        if (_skipFormatPool)
            return;

        // Banned icons
        for (String iconName : _bannedIcons) {
            Icon icon = Icon.getIconFromName(iconName);
            if (icon != null && blueprint.hasIcon(icon))
                throw new DeckInvalidException("<span class=\"validate-invalid-icon\">" + icon.getHumanReadable() + "</span> icon, from card <span class=\"validate-invalid-icon-cardname\">"+fullName+"</span> not permitted in this format.");
        }

        // Banned rarity
        for (String rarityName: _bannedRarity) {
            Rarity rarity = Rarity.getRarityFromString(rarityName);
            for (int validSet : validSets)
                if (blueprintId.startsWith(validSet + "_")
                        || _library.hasAlternateInSet(blueprintId, validSet)) {
                    SetRarity setRarity = _rarity.get(validSet);
                    if (setRarity != null && rarity != null && rarity.equals(setRarity.getCardRarity(blueprintId)))
                        throw new DeckInvalidException("Deck contains a card with a banned rarity: <span class=\"validate-invalid-rarity\">" + fullName + "</span>");
                }
        }

        // Banned cards (a pre-errata Legacy version is banned with its current card)
        String sameCardId = sameCardBlueprintId(listedBlueprintId);
        Set<String> allAlternates = _library.getAllAlternates(blueprintId);
        Set<String> currentAlternates = _library.getAllAlternates(sameCardId);
        for (String bannedBlueprintId : _bannedCards) {
            if (bannedBlueprintId.equals(blueprintId) || bannedBlueprintId.equals(sameCardId)
                    || (allAlternates != null && allAlternates.contains(bannedBlueprintId))
                    || (currentAlternates != null && currentAlternates.contains(bannedBlueprintId)))
                throw new DeckInvalidException("Deck contains a copy of banned card: <span class=\"validate-invalid-card\">" + fullName + "</span>");
        }
    }

    /**
     * The base blueprint id that identifies the card for deck counts and bans: a pre-errata Legacy version
     * (sets 2200-2292) counts as its current printing, so mixing versions never adds copies. A white-border anthology
     * preview (105_x, 107_x and their 57_/58_/59_ ids) counts as its black-border card.
     */
    String sameCardBlueprintId(String blueprintId) {
        String current = LegacyVersion.currentPrintingIdOf(blueprintId);
        // An older text state (2_45d) counts as its bare printing (2_45)
        if (current == null)
            current = TextState.currentIdOf(blueprintId);
        String printing = current != null ? current : _library.stripBlueprintModifiers(blueprintId);
        // An AI printing (with or without a class of its own) counts as its base printing
        String base = _library.getBaseBlueprintId(printing);
        String sameCard = base.equals(printing) ? _library.getBaseBlueprintId(LegacyIds.withoutAlternateImageSuffix(printing)) : base;
        // A white-border anthology preview counts as its black-border card (AnthologyPreviewCards)
        return AnthologyPreviewCards.sameCardId(sameCard);
    }

    /** Rules source hashed into the deck-format index stamp; the format library adds a chosen deck size to it. */
    String rulesStampSource() {
        StringBuilder sb = new StringBuilder();
        sb.append(_code).append('|')
                .append(_minDeckSize).append('|').append(_maxDeckSize).append('|')
                .append(_skipFormatPool).append('|')
                .append(_textStates ? "textStates|" : "")
                .append(_packRule ? "packRule|" : "")
                .append(_multipleObjectives ? "multipleObjectives|" : "")
                .append(_occupancyDate != null ? _occupancyDate.toString() + "|" : "")
                .append(_textsFrom != null ? _textsFrom + "/" + _textsUntil + "|" : "")
                .append(_downloadBattlegroundRule).append('|')
                .append(_loreHeroicRule).append('|')
                .append(_jpSealedRule).append('|')
                .append(_playtesting).append('|');
        appendJoined(sb, _validSets);
        sb.append('|');
        appendJoined(sb, _bannedCards);
        sb.append('|');
        appendJoined(sb, _restrictedCards);
        sb.append('|');
        appendJoined(sb, _bannedIcons);
        sb.append('|');
        appendJoined(sb, _bannedRarity);
        sb.append('|');
        appendJoined(sb, _validCards);
        if (_cardTexts != null && !_cardTexts.choices().isEmpty())
            sb.append("|cardTextOverrides=").append(_cardTexts.choices()).append("|forcedTextFamilies=").append(_cardTexts.forcedFamilies());
        return sb.toString();
    }

    private static void appendJoined(StringBuilder sb, List<?> values) {
        List<String> sorted = new ArrayList<String>();
        for (Object value : values) {
            sorted.add(String.valueOf(value));
        }
        Collections.sort(sorted);
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(sorted.get(i));
        }
    }

    private boolean isValidInSets(String blueprintId, List<Integer> validSets) {
        // A white-border reprint with its own text (53_44) belongs to the set it reprints
        if (TextState.isTextStateBlueprint(blueprintId))
            blueprintId = TextState.currentIdOf(blueprintId);
        for (int validSet : validSets)
            if (blueprintId.startsWith(validSet + "_")
                    || _library.hasAlternateInSet(blueprintId, validSet))
                return true;
        return false;
    }


    /*
     * swccg-guild/work#1514 (Bill, 7 Dec 2026): deck validation no longer caps the Defensive Shields outside the deck
     * at the Starting Effect's number (10 / 15 / 12, added by PR #235). A deck may hold any number of shields there;
     * the Starting Effect's own number is enforced in game, where the player chooses which shields go under it
     * (StackCardsFromOutsideDeckEffect). The 50-card outside-of-deck limit below still applies.
     */

    @Override
    public void validateDeck(SwccgDeck deck) throws DeckInvalidException {
        validateDeck(deck, _minDeckSize, _maxDeckSize);
    }

    /** Validates the deck against this format's card pool and rules, with the given deck size range (#90). */
    public void validateDeck(SwccgDeck deck, int minDeckSize, int maxDeckSize) throws DeckInvalidException {
        validateDeck(deck, minDeckSize, maxDeckSize, DeckRules.NONE);
    }

    /** The same, with the deck rules a table's game options add (#142/#144). */
    public void validateDeck(SwccgDeck deck, int minDeckSize, int maxDeckSize, DeckRules rules) throws DeckInvalidException {
        validateDeck(deck, minDeckSize, maxDeckSize, rules, id -> validateCard(id, false));
    }

    /** How one card is checked against the pool while a deck is validated (#222: a tournament's custom card pool). */
    @FunctionalInterface
    interface CardCheck {
        void check(String blueprintId) throws DeckInvalidException;
    }

    /**
     * The same, with each card checked by {@code cardCheck} instead of this format's pool (#222). Every other deck rule
     * (side, Objectives, Starting Effects, shields, restricted copies, deck size) is unchanged.
     */
    void validateDeck(SwccgDeck deck, int minDeckSize, int maxDeckSize, DeckRules rules, CardCheck cardCheck) throws DeckInvalidException {
        // Occupancy rewrite before set membership: a dated format plays 701/702 for former PC ids
        deck = resolveDeck(deck);
        if (rules.isNoShields()) {
            // "Shields: none" (#144): as Open (no shields), which bans the Defensive Shield icon
            for (java.util.List<String> cards : java.util.Arrays.asList(deck.getCards(), deck.getCardsOutsideDeck())) {
                for (String blueprintId : cards) {
                    SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(blueprintId);
                    if (card != null && card.hasIcon(Icon.DEFENSIVE_SHIELD))
                        throw new DeckInvalidException("<span class=\"validate-invalid-icon\">" + Icon.DEFENSIVE_SHIELD.getHumanReadable()
                                + "</span> icon, from card <span class=\"validate-invalid-icon-cardname\">" + GameUtils.getFullName(card)
                                + "</span> not permitted at this table (Shields: none).");
                }
            }
        }
        if (rules.isFourTwenty()) {
            // "Deck: 420" (#224): inside and outside the deck
            for (java.util.List<String> cards : java.util.Arrays.asList(deck.getCards(), deck.getCardsOutsideDeck())) {
                for (String blueprintId : cards) {
                    SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(blueprintId);
                    String violation = FourTwenty.violation(card);
                    if (violation != null)
                        throw new DeckInvalidException("Card <span class=\"validate-invalid-icon-cardname\">" + GameUtils.getFullName(card)
                                + "</span> not permitted at this table (Deck: 420): " + violation + ".");
                }
            }
        }
        try {
            // Deck
            int dark = 0;
            int light = 0;
            int numObjectives = 0;
            int numStartingEffects = 0;
            int numFlipFalcons = 0;
            int numMythrol = 0;
            int numJabbasPrize = 0;
            int numCCT = 0;

            for (String blueprintId : deck.getCards()) {
                SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(blueprintId);
                if (card == null)
                    throw new DeckInvalidException("Deck contains unrecognizable card");
                if (card.getSide() == Side.DARK)
                    dark++;
                else if (card.getSide() == Side.LIGHT)
                    light++;
                else
                    throw new DeckInvalidException("Deck contains a card that is neither Dark nor Light.");

                if (card.getCardCategory()== CardCategory.OBJECTIVE)
                    numObjectives++;

                if (card.getCardCategory()== CardCategory.EFFECT && card.getCardSubtype()== CardSubtype.STARTING)
                    numStartingEffects++;

                if(Title.The_Falcon_Junkyard_Garbage.equals(card.getTitle()))
                    numFlipFalcons++;

                if(Title.The_Mythrol.equals(card.getTitle()))
                    numMythrol++;

                if (Title.Jabbas_Prize.equals(card.getTitle()))
                    numJabbasPrize++;

                if (Title.Carbon_Chamber_Testing.equals(card.getTitle()))
                    numCCT++;

                if (card.isDoesNotCountTowardDeckLimit())
                    throw new DeckInvalidException("Deck contains card that does not count towards deck limit");
            }
            for (String blueprintId : deck.getCardsOutsideDeck()) {
                SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(blueprintId);
                if(card == null)
                    throw new DeckInvalidException("Deck somehow contains a card that doesn't exist: '" + blueprintId == null ? "null" : blueprintId + "'.");
                if (card.getSide() == Side.DARK)
                    dark++;
                else if (card.getSide() == Side.LIGHT)
                    light++;
                else
                    throw new DeckInvalidException("Deck contains a card that is neither Dark nor Light.");
            }
            if (light > 0 && dark > 0)
                throw new DeckInvalidException("Deck contains both light side and dark side cards");

            if (numObjectives > 1 && !_multipleObjectives && !rules.isMultipleObjectives())
                throw new DeckInvalidException("Deck contains more than one Objective");

            if (numStartingEffects > rules.getStartingEffects())
                throw new DeckInvalidException("Deck contains more than one Starting Effect");

            if (numFlipFalcons > 1)
                throw new DeckInvalidException("Deck contains more than one The Falcon, Junkyard Garbage");

            if (numMythrol > 1)
                throw new DeckInvalidException("Deck contains more than one of The Mythrol");

            if (numJabbasPrize > 1)
                throw new DeckInvalidException("Deck contains more than one Jabba's Prize");

            if (numJabbasPrize == 1 && numCCT == 0)
                throw new DeckInvalidException("Deck contains Jabba's Prize but not Carbon Chamber Testing");

            if (deck.getCardsOutsideDeck().size() > 50)
                throw new DeckInvalidException("Deck specifies more than 50 cards as 'outside of deck'");

            // Verify that all cards are valid
            for (String card : deck.getCards())
                cardCheck.check(card);

            for (String card : deck.getCardsOutsideDeck())
                cardCheck.check(card);

            // Card count in deck
            Map<String, Integer> cardCountByName = new HashMap<String, Integer>();
            Map<String, Integer> cardCountByBaseBlueprintId = new HashMap<String, Integer>();

            for (String blueprintId : deck.getCards())
                processCardCounts(blueprintId, cardCountByName, cardCountByBaseBlueprintId);

            // Restricted cards
            if (!_skipFormatPool) {
                for (String blueprintId : _restrictedCards) {
                    Integer count = cardCountByBaseBlueprintId.get(blueprintId);
                    if (count != null && count > 1)
                        throw new DeckInvalidException("Deck contains more than one copy of an restricted card: " + GameUtils.getFullName(_library.getSwccgoCardBlueprint(blueprintId)));
                }
            }

            int deckSize = deck.getCards().size();
            if (deckSize < minDeckSize || deckSize > maxDeckSize) {
                if (minDeckSize == maxDeckSize) {
                    throw new DeckInvalidException("Deck contains <span class=\"validate-deck-size\">" + deckSize + "</span> cards, however <span class=\"validate-required-deck-size\">" + minDeckSize + "</span> cards are required.");
                }
                throw new DeckInvalidException("Deck contains <span class=\"validate-deck-size\">" + deckSize + "</span> cards, however <span class=\"validate-required-deck-size\">" + minDeckSize + "-" + maxDeckSize + "</span> cards are required.");
            }

        } catch (IllegalArgumentException exp) {
            throw new DeckInvalidException("Deck contains unrecognizable card");
        }
    }


    @Override
    public List<SwccgCardBlueprint> getAllCardBlueprintsValidInFormat() {
        List<SwccgCardBlueprint> known = _allCardBlueprints;
        if (known != null)
            return known;
        // Games of one format share it: nobody may see the list before it is complete
        synchronized (_allCardBlueprintsLock) {
            if (_allCardBlueprints == null)
                _allCardBlueprints = findAllCardBlueprintsValidInFormat();
            return _allCardBlueprints;
        }
    }

    private List<SwccgCardBlueprint> findAllCardBlueprintsValidInFormat() {
        List<SwccgCardBlueprint> blueprints = new ArrayList<SwccgCardBlueprint>();

        // Add cards valid for the format
        addCardsToDefaultCollection(_library, CardCounts.FULL_SETS_CARD_COUNTS, 1, blueprints);
        addCardsToDefaultCollection(_library, CardCounts.PREMIUM_SETS_CARD_COUNTS, 101, blueprints);
        addCardsToDefaultCollection(_library, CardCounts.VIRTUAL_SETS_CARD_COUNTS, 200, blueprints);
        addCardsToDefaultCollection(_library, CardCounts.ORIGINAL_VIRTUAL_SETS_CARD_COUNTS, 1100, blueprints);
        addCardsToDefaultCollection(_library, CardCounts.VIRTUAL_PREMIUM_SETS_CARD_COUNTS, 301, blueprints);
        addCardsToDefaultCollection(_library, CardCounts.DREAM_CARD_SETS_CARD_COUNTS, 401, blueprints);
        addCardsToDefaultCollection(_library, CardCounts.PLAYTESTING_SETS_CARD_COUNTS, 501, blueprints);
        LegacyCardPool.appendValidBlueprints(_library, this, blueprints);
        com.gempukku.swccgo.collection.ReplacedCardPool.appendValidBlueprints(_library, this, blueprints);
        com.gempukku.swccgo.collection.TextStateCardPool.appendValidBlueprints(_library, this, blueprints);

        if (_cardTexts != null)
            _cardTexts.selectPool(blueprints);

        return blueprints;
    }

    /**
     * Adds all the cards that are valid for the format.
     * @param library the card blueprint library
     * @param cardSetCounts the counts of cards in each set
     * @param setIndexOffset the set number of the first array item in cardSetCounts
     * @param cardBlueprints the list of card blueprints valid for this format
     */
    private void addCardsToDefaultCollection(SwccgCardBlueprintLibrary library, int[] cardSetCounts, int setIndexOffset, List<SwccgCardBlueprint> cardBlueprints) {
        for (int i = 0; i < cardSetCounts.length; i++) {
            int setNum = setIndexOffset + i;
            for (int j = 1; j <= cardSetCounts[i]; j++) {
                String blueprintId = setNum + "_" + j;
                try {
                    validateCard(blueprintId, true);
                    SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(blueprintId);
                    if (blueprint != null) {
                        cardBlueprints.add(blueprint);
                    }
                }
                catch (DeckInvalidException exp) {
                }
                catch (IllegalArgumentException exp) {
                }
            }
        }
    }

    private void processCardCounts(String blueprintId, Map<String, Integer> cardCountByName, Map<String, Integer> cardCountByBaseBlueprintId) {
        SwccgCardBlueprint cardBlueprint = _library.getSwccgoCardBlueprint(blueprintId);
        increaseCount(cardCountByName, cardBlueprint.getTitle());
        increaseCount(cardCountByBaseBlueprintId, sameCardBlueprintId(blueprintId));
    }

    private void increaseCount(Map<String, Integer> counts, String name) {
        Integer count = counts.get(name);
        if (count == null) {
            counts.put(name, 1);
        } else {
            counts.put(name, count + 1);
        }
    }
}
