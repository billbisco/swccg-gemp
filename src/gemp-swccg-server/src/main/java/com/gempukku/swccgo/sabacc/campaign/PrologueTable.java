package com.gempukku.swccgo.sabacc.campaign;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.DecisionGuard;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.sabacc.SabaccHandHook;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccShownCard;
import com.gempukku.swccgo.logic.sabacc.SabaccSwap;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.sabacc.SabaccDealers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One scripted table of the Sabacc campaign's prologue (swccg-guild/work#1802; Bill, 25 Dec 2026: "in the beginning,
 * like, you're winning the hands because we're prearranging what gets drawn ... the game kind of forces you to do the
 * moves it says").
 *
 * <p>Real sabacc with the real engine, but nothing left to chance:</p>
 * <ul>
 *   <li><b>The shoe</b> ({@link #beforeDeal}): before each hand, the cards each side will draw are put on top of their
 *   Reserve Decks, in order.</li>
 *   <li><b>The dealer</b> ({@link #dealerDraws}, {@link #dealerValue}): draws as often as the script says and gives
 *   wild cards the script's values (see {@code ScriptedSabaccAi}).</li>
 *   <li><b>The cheat</b> ({@link #beforeReveal}): once values are set, the dealer may swap one card of his hand for
 *   another from his shoe — the prologue's Lando turning a 5 into a 6.</li>
 *   <li><b>The player</b> ({@link #refuse}): each hand has tutorial steps; the server refuses any other move than the
 *   one the coach asks for, and says what to do instead.</li>
 *   <li><b>The money</b> ({@link #beforeBet}, {@link #settle}): the table's own purse and debt (story money, never the
 *   campaign purse); a hand can add to the purse before betting (the player's starship going onto the table, or a
 *   marker from the house, which is owed).</li>
 * </ul>
 */
public class PrologueTable implements SabaccTableListener, SabaccHandHook, DecisionGuard {
    /** Told when the table closes. */
    public interface Done {
        void tableClosed(PrologueTable table);
    }

    private final PrologueBook.Item _item;
    private final PrologueBook.TableScript _script;
    private final SabaccDealers.Dealer _dealer;
    private final String _punter;
    private final Done _done;
    private SabaccTable _table;

    private int _hand;          // the hand being bet on or played (0-based)
    private int _step;          // the next tutorial step of that hand
    private int _dealerDrew;    // the dealer's extra draws this hand
    private int _purse;
    private int _debt;          // what the player owes the house, in the story
    private int _putDown = -1;  // the last hand whose credits (the ship, a marker) were put on the table
    private boolean _cheated;
    private SabaccSwap _swap;   // the card changed this hand
    private String _refusal;    // the last refusal, for the page
    private String _gameId;
    private volatile java.util.function.Consumer<String> _earner;

    public PrologueTable(PrologueBook.Item item, SabaccDealers.Dealer dealer, String punter, Done done) {
        _item = item;
        _script = item.table();
        _dealer = dealer;
        _punter = punter;
        _done = done;
        _purse = _script.purse();
    }

    public void setTable(SabaccTable table) {
        _table = table;
    }

    public void setGameId(String gameId) {
        _gameId = gameId;
    }

    public String getGameId() {
        return _gameId;
    }

    /** Where this table's achievements go: the game's {@code earnAchievement} for the punter (#1660). */
    public void setEarner(java.util.function.Consumer<String> earner) {
        _earner = earner;
    }

    /** Where this table's achievements go, or null (the finale's last stand hands it to the campaign, #1828). */
    public java.util.function.Consumer<String> getEarner() {
        return _earner;
    }

    /**
     * A prologue engine event at this table: {@code prologueCompleted} earns Fleeced, {@code cheatCalled} earns
     * Called It; anything else earns nothing (#1660). Without a game, nothing happens.
     */
    public void onPrologueEvent(String event) {
        String id = com.gempukku.swccgo.achievements.SabaccCampaignAwards.forPrologueEvent(event);
        java.util.function.Consumer<String> earner = _earner;
        if (earner != null && id != null)
            earner.accept(id);
    }

    /** True once every scripted hand has been played (the table wasn't left early). */
    public synchronized boolean playedThrough() {
        return _hand >= handCount();
    }

    public String getPunter() {
        return _punter;
    }

    public PrologueBook.Item getItem() {
        return _item;
    }

    public SabaccDealers.Dealer getDealer() {
        return _dealer;
    }

    /** The site laid on the table: the script's place, or else the dealer's lair. */
    public String getLair() {
        return _script.lair() != null ? _script.lair() : _dealer.getLair();
    }

    /** The place in the page's heading: the script's, or else the dealer's lair. */
    public String getLairTitle() {
        return _script.lairTitle() != null ? _script.lairTitle() : _dealer.getLairTitle();
    }

    /** How many hands the table deals (it closes after the last). */
    public int handCount() {
        return _script.hands().size();
    }

    private PrologueBook.Hand hand() {
        return _hand < _script.hands().size() ? _script.hands().get(_hand) : null;
    }

    private PrologueBook.Step step() {
        PrologueBook.Hand hand = hand();
        return hand != null && _step < hand.steps().size() ? hand.steps().get(_step) : null;
    }

    // ---- the decks: each side's house deck plus every card the script deals it

    public SwccgDeck dealerDeck() {
        SwccgDeck deck = _dealer.deck(_dealer.getName() + "'s sabacc deck");
        if (_script.lair() != null)
            deck.addCard(_script.lair());
        for (PrologueBook.Hand hand : _script.hands()) {
            for (String card : hand.dealerCards())
                deck.addCard(card);
            if (hand.cheat() != null && hand.cheat().in() != null)
                deck.addCard(hand.cheat().in());
        }
        return deck;
    }

    public SwccgDeck playerDeck(SabaccDealers.Dealer house) {
        SwccgDeck deck = house.deck("Your sabacc deck");
        for (PrologueBook.Hand hand : _script.hands())
            for (String card : hand.punterCards())
                deck.addCard(card);
        return deck;
    }

    // ---- the shoe

    @Override
    public void beforeDeal(SwccgGame game, String dealer, String punter) {
        PrologueBook.Hand hand = hand();
        _dealerDrew = 0;
        _cheated = false;
        _swap = null;
        if (hand == null)
            return;
        stack(game.getGameState(), dealer, hand.dealerCards());
        stack(game.getGameState(), punter, hand.punterCards());
    }

    /** Puts these cards (by blueprint) on top of the player's Reserve Deck, the first to be drawn on top. */
    static void stack(GameState gameState, String playerId, List<String> blueprints) {
        List<PhysicalCard> chosen = new ArrayList<>();
        for (String blueprint : blueprints) {
            PhysicalCard card = find(gameState.getReserveDeck(playerId), blueprint, chosen);
            if (card == null)
                card = find(gameState.getUsedPile(playerId), blueprint, chosen);
            if (card == null)
                throw new IllegalStateException("The prologue's shoe for " + playerId + " has no " + blueprint);
            chosen.add(card);
        }
        gameState.removeCardsFromZone(chosen);
        for (int i = chosen.size() - 1; i >= 0; i--) {
            chosen.get(i).setSabaccValue(-1);
            gameState.addCardToTopOfZone(chosen.get(i), Zone.RESERVE_DECK, playerId);
        }
    }

    private static PhysicalCard find(List<PhysicalCard> cards, String blueprint, List<PhysicalCard> taken) {
        for (PhysicalCard card : cards)
            if (!taken.contains(card) && (blueprint.equals(card.getBlueprintId(true)) || blueprint.equals(card.getBlueprintId(false))))
                return card;
        return null;
    }

    @Override
    public void afterDrawing(SwccgGame game, String dealer, String punter) {
    }

    // ---- the dealer's moves

    /** True if the scripted dealer draws another card now (and counts it). */
    public boolean dealerDraws() {
        PrologueBook.Hand hand = hand();
        if (hand == null || _dealerDrew >= hand.dealerDraws())
            return false;
        _dealerDrew++;
        return true;
    }

    /** The script's value for this dealer card if it's wild, or null to let the AI choose. */
    public Integer dealerValue(PhysicalCard card) {
        PrologueBook.Hand hand = hand();
        if (hand == null || card == null)
            return null;
        Integer value = hand.dealerValues().get(card.getBlueprintId(true));
        return value != null ? value : hand.dealerValues().get(card.getBlueprintId(false));
    }

    // ---- the cheat

    @Override
    public void beforeReveal(SwccgGame game, String dealer, String punter) {
        PrologueBook.Hand hand = hand();
        if (hand == null || hand.cheat() == null || _cheated)
            return;
        PrologueBook.Cheat cheat = hand.cheat();
        GameState gameState = game.getGameState();
        List<PhysicalCard> held = new ArrayList<>(gameState.getSabaccHand(dealer));
        PhysicalCard out = find(held, cheat.out(), List.of());
        PhysicalCard in = find(gameState.getReserveDeck(dealer), cheat.in(), List.of());
        if (in == null)
            in = find(gameState.getUsedPile(dealer), cheat.in(), List.of());
        if (out == null || in == null)
            return;
        _cheated = true;
        // The page shows the hand as it stood, then this card turning into the other: the tell is said there, in its time
        int index = held.indexOf(out);
        _swap = new SabaccSwap(index, new SabaccShownCard(out.getBlueprintId(true), out.getBlueprint().getTitle(), Math.round(out.getSabaccValue()), "fixed"),
                null, Math.round(game.getModifiersQuerying().getSabaccTotal(gameState, dealer)), null, cheat.tell());
        gameState.removeCardsFromZone(List.of(out, in));
        out.setSabaccValue(-1);
        gameState.addCardToSpecificPositionInZone(in, Zone.SABACC_HAND, dealer, index);
        in.setSabaccValue(game.getModifiersQuerying().getDestiny(gameState, in));
        gameState.addCardToZone(out, Zone.RESERVE_DECK, dealer);
    }

    @Override
    public SabaccSwap swapThisHand() {
        return _swap;
    }

    /** True if the script's cheat was played in the hand now being settled. */
    public boolean cheatedThisHand() {
        return _cheated;
    }

    // ---- the player's moves (the coach)

    /** The kind of tutorial step a decision answers, or null for one the script doesn't gate. */
    static String family(AwaitingDecision decision) {
        String text = decision.getText() == null ? "" : decision.getText();
        AwaitingDecisionType type = decision.getDecisionType();
        if (type == AwaitingDecisionType.INTEGER && text.contains("choose your bet"))
            return "bet";
        if (type == AwaitingDecisionType.INTEGER && text.startsWith("Choose wild card value"))
            return "wild";
        if (type == AwaitingDecisionType.MULTIPLE_CHOICE && text.startsWith("Do you want to draw another sabacc card"))
            return "drawOrStand";
        if (type == AwaitingDecisionType.MULTIPLE_CHOICE && text.startsWith("Do you want use") && text.contains("as a wild card"))
            return "useWild";
        if (type == AwaitingDecisionType.MULTIPLE_CHOICE && text.contains("as the clone card value"))
            return "cloneValue";
        if ((type == AwaitingDecisionType.CARD_SELECTION || type == AwaitingDecisionType.ARBITRARY_CARDS) && text.startsWith("Choose card to set sabacc value"))
            return "pick";
        if ((type == AwaitingDecisionType.CARD_SELECTION || type == AwaitingDecisionType.ARBITRARY_CARDS) && text.startsWith("Choose card to clone value"))
            return "cloneOf";
        // Lando's last stand: the punter must call his cheat (swccg-guild/work#1828)
        if (type == AwaitingDecisionType.MULTIPLE_CHOICE && text.startsWith(com.gempukku.swccgo.logic.timing.processes.sabacc.SabaccTableGameProcess.CALL_THE_CHEAT))
            return "callCheat";
        return null;
    }

    static String familyOf(String stepKind) {
        if ("draw".equals(stepKind) || "stand".equals(stepKind))
            return "drawOrStand";
        return stepKind;
    }

    /** The answer as the script writes it: "yes"/"no", a number, or a card's blueprint. */
    static String normalize(SwccgGame game, AwaitingDecision decision, String answer) {
        if (answer == null)
            return "";
        switch (decision.getDecisionType()) {
            case MULTIPLE_CHOICE: {
                String[] results = decision.getDecisionParameters().get("results");
                try {
                    int index = Integer.parseInt(answer.trim());
                    if (results != null && index >= 0 && index < results.length)
                        return results[index].trim().toLowerCase();
                } catch (NumberFormatException e) {
                    return answer.trim().toLowerCase();
                }
                return answer.trim().toLowerCase();
            }
            case CARD_SELECTION:
            case ARBITRARY_CARDS: {
                String first = answer.split(",")[0].trim();
                try {
                    PhysicalCard card = game.getGameState().findCardById(Integer.parseInt(first));
                    if (card != null)
                        return card.getBlueprintId(true);
                } catch (NumberFormatException e) {
                    // fall through
                }
                return first;
            }
            default:
                return answer.trim();
        }
    }

    static boolean matches(String kind, String wanted, String got) {
        if ("draw".equals(kind))
            return "yes".equals(got);
        if ("stand".equals(kind))
            return "no".equals(got);
        if (wanted == null || wanted.isEmpty())
            return true;
        if ("pick".equals(kind) || "cloneOf".equals(kind))
            return got.equals(wanted) || got.replace("*", "").equals(wanted.replace("*", ""));
        return wanted.trim().equalsIgnoreCase(got);
    }

    @Override
    public synchronized String refuse(SwccgGame game, String playerId, AwaitingDecision decision, String answer) {
        if (!_punter.equals(playerId))
            return null;
        String family = family(decision);
        if (family == null)
            return null;
        PrologueBook.Step step = step();
        if (step == null || !familyOf(step.kind()).equals(family))
            return null; // a prompt the script doesn't cover: any answer goes
        String got = normalize(game, decision, answer);
        String wanted = step.answer();
        if ("bet".equals(step.kind()) && "all".equalsIgnoreCase(wanted)) {
            String[] max = decision.getDecisionParameters().get("max");
            wanted = max != null && max.length > 0 ? max[0] : wanted;
        }
        if (!matches(step.kind(), wanted, got)) {
            _refusal = step.coach() != null ? step.coach() : "Not yet: follow the coach.";
            return _refusal;
        }
        _refusal = null;
        _step++;
        return null;
    }

    // ---- the money

    @Override
    public synchronized int balance(String punterId) {
        return _purse;
    }

    /** What the player owes the house (story money, shown at the table only). */
    public synchronized int debt() {
        return _debt;
    }

    /** The hand's own credits go on the table before its bet, once: the ship's worth, or a marker, which is owed. */
    @Override
    public synchronized int beforeBet(String punterId, int balance) {
        PrologueBook.Hand hand = hand();
        if (hand != null && _putDown < _hand) {
            _putDown = _hand;
            _purse += hand.addToPurse() + hand.marker();
            _debt += hand.marker();
        }
        return _purse;
    }

    @Override
    public synchronized int settle(int handNumber, int bet, SabaccHandResult result, int change) {
        _purse = Math.max(0, _purse + change);
        PrologueBook.Hand played = hand();
        if (played != null && change < 0)
            _debt += played.owesIfLost();
        String reveal = played != null && played.cheat() != null && _cheated ? played.cheat().reveal() : null;
        _hand++;
        _step = 0;
        _refusal = null;
        _pendingReveal = reveal;
        return _purse;
    }

    private String _pendingReveal;

    @Override
    public int betCap() {
        return Integer.MAX_VALUE;
    }

    @Override
    public String currency() {
        return "credits";
    }

    @Override
    public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
        PrologueBook.Hand hand;
        synchronized (this) {
            // "open" and "bet" belong to the hand about to be played; the results to the hand just settled
            boolean settled = "dealerWins".equals(event) || "punterWins".equals(event) || "draw".equals(event)
                    || "cheatCalled".equals(event) || "falseCall".equals(event);
            int index = settled ? _hand - 1 : _hand;
            hand = index >= 0 && index < _script.hands().size() ? _script.hands().get(index) : null;
        }
        if ("close".equals(event)) {
            if (_done != null)
                _done.tableClosed(this);
            return;
        }
        String key = "dealerWins".equals(event) || "falseCall".equals(event) ? "lose"
                : "punterWins".equals(event) ? "win" : "cheatCalled".equals(event) ? "called" : event;
        if (hand != null) {
            PrologueBook.Say say = hand.says().get(key);
            if (say != null && _table != null) {
                _table.say(say.say(), say.means(), say.mood());
                game.getGameState().sendMessage(_dealer.getName() + ": " + say.say()
                        + (say.means() != null && !say.means().isEmpty() ? " (" + say.means() + ")" : ""));
            }
        }
        String reveal;
        synchronized (this) {
            reveal = _pendingReveal;
            _pendingReveal = null;
        }
        if (reveal != null)
            game.getGameState().sendMessage(reveal);
    }

    // ---- what the table page shows

    /** The coach, the hand and the scene for the table page (the "prologue" block of /sabacc/view). */
    public synchronized Map<String, Object> view() {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("item", _item.id());
        view.put("hand", Math.min(_hand + 1, handCount()));
        view.put("hands", handCount());
        PrologueBook.Hand hand = hand();
        PrologueBook.Step step = step();
        if (step != null) {
            view.put("step", step.toJson());
            view.put("coach", step.coach());
        }
        if (_refusal != null)
            view.put("refused", _refusal);
        String portrait = _script.portrait(), background = _script.background();
        for (int i = 0; i <= Math.min(_hand, handCount() - 1); i++) {
            PrologueBook.Hand h = _script.hands().get(i);
            if (h.portrait() != null)
                portrait = h.portrait();
            if (h.background() != null)
                background = h.background();
        }
        if (portrait != null)
            view.put("portrait", portrait);
        if (background != null)
            view.put("background", background);
        if (_script.music() != null)
            view.put("music", _script.music());
        if (hand != null && _step == 0 && hand.sceneBefore() != null) {
            view.put("sceneBefore", hand.sceneBefore());
            view.put("sceneKey", _item.id() + "/" + _hand + "/before");
        }
        if (_hand > 0 && _hand - 1 < handCount() && _script.hands().get(_hand - 1).sceneAfter() != null) {
            view.put("sceneAfter", _script.hands().get(_hand - 1).sceneAfter());
            view.put("sceneAfterKey", _item.id() + "/" + (_hand - 1) + "/after");
        }
        view.put("purse", _purse);
        if (_debt > 0)
            view.put("debt", _debt);
        // What was put on the table for this hand's bet: the page keeps it back while the scene that offers it plays
        if (hand != null && _putDown == _hand && _step == 0 && hand.addToPurse() + hand.marker() > 0) {
            view.put("putDown", hand.addToPurse() + hand.marker());
            view.put("lent", hand.marker());
        }
        return view;
    }
}
