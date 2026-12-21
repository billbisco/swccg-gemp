package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.AchievementTitles;
import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToRetrieveForceResult;
import com.gempukku.swccgo.logic.timing.results.ActivatedForceResult;
import com.gempukku.swccgo.logic.timing.results.CancelCardOnTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.RelocatedBetweenLocationsResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Batch 17 (swccg-guild/work#1694): Force retrieval, Force generation and activation, mains decks and
 * Interrupt-heavy play, from achievement-tests/proposals/strategy-and-card-types.md sections 1, 3, 5 and 6.
 * Rows are in catalog-b17.json. Every row is earned at most once per player per game.
 */
public final class Batch17Module implements AchievementListener {
    static final String LUMINOUS = "luminous-beings-are-we";
    static final String WITH_YOU_ALWAYS = "the-force-will-be-with-you-always";
    static final String STRONG_AM_I = "strong-am-i-with-the-force";
    static final String SACRIFICE = "sacrifice";
    static final String TOO_MANY = "too-many-of-them";
    static final String COST_EXTRA = "its-going-to-cost-you-something-extra";
    static final String SAD_DEVOTION = "your-sad-devotion";
    static final String STOLEN_TAPES = "the-stolen-data-tapes";
    static final String IMBALANCE = "imbalance";
    static final String FEEL_THE_FORCE = "feel-the-force";
    static final String ENERGY_SURROUNDS = "its-energy-surrounds-us";
    static final String SAVING_UP = "credits-will-do-fine";
    static final String FRESH_SUPPLIES = "fresh-supplies";
    static final String TIBANNA_GAS_MINING = "tibanna-gas-mining";
    static final String HEROES_OF_YAVIN = "the-heroes-of-yavin";
    static final String EMPERORS_COUNCIL = "the-emperors-council";
    static final String DEATH_STAR_COUNCIL = "death-star-council";
    static final String GETTING_GOOD = "im-getting-good-at-this";
    static final String NOT_THE_DROIDS = "these-arent-the-droids-youre-looking-for";
    static final String EXPRESS_DELIVERY = "express-delivery";

    /** Too Many Of Them: the four "X = copies on table" retrieval Interrupts (and their combo cards, which start the same). */
    private static final List<String> COPY_RETRIEVERS = List.of(
            "abyssin ornament", "nar shaddaa wind chimes", "short range fighters", "short-range fighters", "all wings report in");
    /** Express Delivery: the four 'transport' Interrupts (and their Reflections Gold combos). */
    private static final List<String> TRANSPORTERS = List.of("elis helrot", "nabrun leids", "lana dobreed", "odin nesloor");

    private static final Filter TAGGE = Filters.and(Filters.character, Filters.title(Title.Tagge));
    private static final Filter JANUS = Filters.and(Filters.character, Filters.title("Janus Greejatus"));
    private static final Filter SIM_ALOO = Filters.and(Filters.character, Filters.title("Sim Aloo"));
    private static final List<Filter> HEROES = List.of(Filters.Luke, Filters.Leia, Filters.Han, Filters.Chewie, Filters.C3PO, Filters.R2D2);
    /** The Emperor's Council (Bill 21 Dec 2026: Vader no longer needed). */
    private static final List<Filter> EMPERORS = List.of(Filters.Emperor, JANUS, SIM_ALOO);
    private static final List<Filter> DEATH_STAR = List.of(Filters.Vader, Filters.Tarkin, Filters.Motti, TAGGE);

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Force retrieved this game, per player (one RetrieveForceResult per card retrieved). */
    private final Map<String, Integer> _retrievedThisGame = new HashMap<>();
    /** player + turn -> Force retrieved in that turn. */
    private final Map<String, Integer> _retrievedThisTurn = new HashMap<>();
    /** player + turn -> Force activated in that turn. */
    private final Map<String, Integer> _activatedThisTurn = new HashMap<>();
    /** player + turn -> cards Hydroponics Station drew into hand that turn (its only window is the activate phase). */
    private final Map<String, Integer> _hydroponicsDraws = new HashMap<>();
    /** player + turn -> different Interrupt titles played that turn. */
    private final Map<String, Set<String>> _interruptTitles = new HashMap<>();
    /** Interrupts played this game, per player. */
    private final Map<String, Integer> _interruptsThisGame = new HashMap<>();
    /** Characters placed out of play this game, per owner. */
    private final Map<String, Set<PhysicalCard>> _outOfPlay = new HashMap<>();
    /** Players who just paid under an opponent's Secret Plans or Aim High; cleared when their next retrieval starts. */
    private final Set<String> _paidToRetrieve = new HashSet<>();

    public Batch17Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(game, retrieved);
        else if (result instanceof AboutToRetrieveForceResult about)
            _paidToRetrieve.remove(about.getPerformingPlayerId());
        else if (result instanceof ActivatedForceResult activated)
            onActivated(game, activated);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof LostForceResult lost)
            onLostForce(lost);
        else if (result instanceof PlacedCardOutOfPlayFromTableResult placed)
            onOutOfPlay(game, placed.getCard());
        else if (result instanceof PlacedCardOutOfPlayFromOffTableResult placed)
            onOutOfPlay(game, placed.getCard());
        else if (result instanceof CancelCardOnTableResult canceled)
            onCanceledOnTable(canceled);
        else if (result instanceof RelocatedBetweenLocationsResult relocated)
            onRelocated(game, relocated);
        else if (result instanceof PutCardToHandFromOffTableResult toHand)
            onTakenIntoHand(game, toHand);
    }

    /**
     * Fresh Supplies: Hydroponics Station put an activated Force into its owner's hand. Earned the moment the second card
     * of one turn goes into hand (Bill 21 Dec 2026); the second draw needs a Vaporator on table (the card's own text).
     */
    private void onTakenIntoHand(SwccgGame game, PutCardToHandFromOffTableResult toHand) {
        PhysicalCard source = toHand.getAction() == null ? null : toHand.getAction().getActionSource();
        if (source == null || !Title.Hydroponics_Station.equals(source.getTitle()))
            return;
        String player = source.getOwner();
        PhysicalCard card = toHand.getCard();
        if (player == null || card == null || !player.equals(card.getOwner()))
            return;
        int draws = _hydroponicsDraws.merge(turnKey(game, player), 1, Integer::sum);
        if (draws >= 2)
            give(player, FRESH_SUPPLIES, String.valueOf(draws));
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (factId == null || playerId == null)
            return;
        if ("interrupt-played".equals(factId))
            onInterrupt(game, playerId, card);
        else if (factId.startsWith("retrieval-canceled|"))
            canceledRetrieval(playerId, factId.substring(factId.indexOf('|') + 1));
        else if ("retrieval-paid".equals(factId))
            _paidToRetrieve.add(playerId);
        else if ("sense-alter-canceled".equals(factId))
            onSenseAlterCanceled(playerId, card);
    }

    private void onRetrieved(SwccgGame game, RetrieveForceResult retrieved) {
        String player = retrieved.getPerformingPlayerId();
        if (player == null)
            return;
        int gameTotal = _retrievedThisGame.merge(player, 1, Integer::sum);
        if (gameTotal >= 5)
            give(player, LUMINOUS, String.valueOf(gameTotal));
        if (gameTotal >= 10)
            give(player, WITH_YOU_ALWAYS, String.valueOf(gameTotal));
        int turnTotal = _retrievedThisTurn.merge(turnKey(game, player), 1, Integer::sum);
        if (turnTotal >= 5)
            give(player, STRONG_AM_I, String.valueOf(turnTotal));
        PhysicalCard source = retrieved.getSourceCard();
        if (source != null && retrieved.getAmountOfForceRetrieved() >= 4 && startsWithAny(source.getTitle(), COPY_RETRIEVERS))
            give(player, TOO_MANY, String.valueOf(retrieved.getAmountOfForceRetrieved()));
        if (_paidToRetrieve.remove(player))
            give(player, COST_EXTRA, source == null ? null : source.getTitle());
    }

    private void onActivated(SwccgGame game, ActivatedForceResult activated) {
        String player = activated.getPerformingPlayerId();
        if (player == null)
            return;
        int count = _activatedThisTurn.merge(turnKey(game, player), 1, Integer::sum);
        if (count >= 12)
            give(player, FEEL_THE_FORCE, String.valueOf(count));
        if (count >= 16)
            give(player, ENERGY_SURROUNDS, String.valueOf(count));
        int forcePile = game.getGameState().getForcePileSize(player);
        if (forcePile >= 20)
            give(player, SAVING_UP, String.valueOf(forcePile));
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null)
            return;
        String player = card.getOwner();
        if (Filters.Floating_Refinery.accepts(game, card)) {
            onFloatingRefinery(game, player);
            return;
        }
        if (!Filters.character.accepts(game, card))
            return;
        if (matchesAny(game, card, HEROES) && allOnTable(game, player, HEROES))
            give(player, HEROES_OF_YAVIN, null);
        if (matchesAny(game, card, EMPERORS) && allOnTable(game, player, EMPERORS))
            give(player, EMPERORS_COUNCIL, null);
        if (matchesAny(game, card, DEATH_STAR) && allOnTable(game, player, DEATH_STAR))
            give(player, DEATH_STAR_COUNCIL, null);
    }

    /**
     * Tibanna Gas Mining (Bill, 18 Dec 2026: 2, since Floating Refinery is restricted to 2): one look over the cards in
     * play, only when a Floating Refinery was just deployed. Only the title Floating Refinery counts, not the Virtual
     * Tibanna Floating Refinery.
     */
    private void onFloatingRefinery(SwccgGame game, String player) {
        if (_given.contains(player + "\0" + TIBANNA_GAS_MINING))
            return;
        int refineries = 0;
        for (PhysicalCard onTable : game.getGameState().getCardsInPlay()) {
            if (onTable != null && player.equals(onTable.getOwner()) && Filters.Floating_Refinery.accepts(game, onTable))
                refineries++;
        }
        if (refineries >= 2)
            give(player, TIBANNA_GAS_MINING, String.valueOf(refineries));
    }

    private void onLostForce(LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || source.getTitle() == null || victim == null || victim.equals(source.getOwner()))
            return;
        if (source.getTitle().startsWith("Imbalance"))
            give(source.getOwner(), IMBALANCE, null);
    }

    /**
     * A character placed out of play (from table or from a pile) this game. Counted per owner from the results, not from
     * the out-of-play pile, which also holds cards set aside before the game.
     */
    private void onOutOfPlay(SwccgGame game, PhysicalCard card) {
        if (card == null || card.getOwner() == null || !Filters.character.accepts(game, card))
            return;
        String owner = card.getOwner();
        Set<PhysicalCard> out = _outOfPlay.computeIfAbsent(owner, key -> Collections.newSetFromMap(new IdentityHashMap<>()));
        out.add(card);
        if (out.size() >= 3)
            give(owner, SACRIFICE, String.valueOf(out.size()));
    }

    /** Alter cancels an opponent's retrieving Utinni Effect already on table. */
    private void onCanceledOnTable(CancelCardOnTableResult canceled) {
        PhysicalCard source = canceled.getSourceCard();
        PhysicalCard card = canceled.getCard();
        if (source == null || card == null || !AchievementTitles.hasTitle(source, Title.Alter))
            return;
        if (isUtinniEffect(card) && retrieves(card))
            canceledRetrieval(source.getOwner(), card.getOwner());
    }

    /** Sense cancels a retrieving Interrupt, or Alter a retrieving Utinni Effect being deployed. */
    private void onSenseAlterCanceled(String canceler, PhysicalCard card) {
        if (card == null || card.getBlueprint() == null)
            return;
        boolean interrupt = card.getBlueprint().getCardCategory() == CardCategory.INTERRUPT;
        if ((interrupt || isUtinniEffect(card)) && retrieves(card))
            canceledRetrieval(canceler, card.getOwner());
    }

    /** Secret Plans, Aim High, Sense or Alter: the canceler earns Your Sad Devotion, the retriever The Stolen Data Tapes. */
    private void canceledRetrieval(String canceler, String victim) {
        if (canceler == null || victim == null || canceler.equals(victim))
            return;
        give(canceler, SAD_DEVOTION, null);
        give(victim, STOLEN_TAPES, null);
    }

    private void onRelocated(SwccgGame game, RelocatedBetweenLocationsResult relocated) {
        PhysicalCard source = relocated.getActionSource();
        String player = relocated.getPerformingPlayerId();
        if (source == null || player == null || relocated.getMovedCards() == null || !startsWithAny(source.getTitle(), TRANSPORTERS))
            return;
        int characters = 0;
        for (PhysicalCard moved : relocated.getMovedCards()) {
            if (moved != null && player.equals(moved.getOwner()) && Filters.character.accepts(game, moved))
                characters++;
        }
        if (characters >= 3)
            give(player, EXPRESS_DELIVERY, String.valueOf(characters));
    }

    private void onInterrupt(SwccgGame game, String player, PhysicalCard card) {
        if (card == null || card.getTitle() == null)
            return;
        Set<String> titles = _interruptTitles.computeIfAbsent(turnKey(game, player), key -> new HashSet<>());
        titles.add(card.getTitle());
        if (titles.size() >= 5)
            give(player, GETTING_GOOD, String.valueOf(titles.size()));
        int count = _interruptsThisGame.merge(player, 1, Integer::sum);
        if (count >= 20)
            give(player, NOT_THE_DROIDS, String.valueOf(count));
    }

    /** The turn being played (whoever's it is), so a count started in one turn never carries into the next. */
    private static String turnKey(SwccgGame game, String player) {
        GameState state = game.getGameState();
        String current = state.getCurrentPlayerId();
        int turn = current == null ? 0 : state.getPlayersLatestTurnNumber(current);
        return player + "#" + current + "#" + turn;
    }

    private static boolean isUtinniEffect(PhysicalCard card) {
        return card.getBlueprint() != null && card.getBlueprint().getCardSubtype() == CardSubtype.UTINNI;
    }

    /** The card's game text retrieves Force (Kessel Run 'retrieve' X Lost Force, On The Edge, Noble Sacrifice...). */
    private static boolean retrieves(PhysicalCard card) {
        String text = card.getBlueprint() == null ? null : card.getBlueprint().getGameText();
        return text != null && text.toLowerCase(Locale.ROOT).contains("retrieve");
    }

    private static boolean startsWithAny(String title, List<String> prefixes) {
        if (title == null)
            return false;
        String lower = title.toLowerCase(Locale.ROOT);
        for (String prefix : prefixes) {
            if (lower.startsWith(prefix))
                return true;
        }
        return false;
    }

    private static boolean matchesAny(SwccgGame game, PhysicalCard card, List<Filter> filters) {
        for (Filter filter : filters) {
            if (filter.accepts(game, card))
                return true;
        }
        return false;
    }

    /** One look over the cards in play, only when a card of the group was just deployed. */
    private static boolean allOnTable(SwccgGame game, String player, List<Filter> filters) {
        boolean[] found = new boolean[filters.size()];
        int missing = filters.size();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()))
                continue;
            for (int i = 0; i < found.length; i++) {
                if (!found[i] && filters.get(i).accepts(game, card)) {
                    found[i] = true;
                    missing--;
                }
            }
            if (missing == 0)
                return true;
        }
        return false;
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
