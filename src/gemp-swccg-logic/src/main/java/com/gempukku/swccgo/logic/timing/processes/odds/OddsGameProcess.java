package com.gempukku.swccgo.logic.timing.processes.odds;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.asteroid.ShownCard;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.odds.OddsCard;
import com.gempukku.swccgo.logic.odds.OddsCard.Kind;
import com.gempukku.swccgo.logic.odds.OddsEvent;
import com.gempukku.swccgo.logic.odds.OddsOption;
import com.gempukku.swccgo.logic.odds.OddsPiece;
import com.gempukku.swccgo.logic.odds.OddsSide;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

/**
 * The whole of a game of Never Tell Me The Odds, in place of the starting effects, starting locations and turns of a
 * normal game. See {@link OddsTable} for the rules.
 *
 * <p>Each call to {@link #process} does one step and returns; the game answers any question the step asked before it
 * calls the next one. A step that leads to more puts that in front of what is still to do, so an insert that comes up
 * in the middle of something is dealt with first.</p>
 */
public class OddsGameProcess implements GameProcess {
    private interface Step {
        void take(SwccgGame game);
    }

    /** The cards a first game begins with in hand, so that what there is to learn comes up. */
    private static final List<String> FIRST_LIGHT = List.of("6_1", "2_15", "1_25", "8_10", "4_27", "1_18", "1_162", "8_57");
    private static final List<String> FIRST_DARK = List.of("6_100", "2_101", "1_193", "8_107", "4_114", "1_186", "1_322", "8_135");

    private static final int CONTROL = 0;
    private static final int DEPLOY = 1;
    private static final int MOVE = 2;
    private static final int DRAW = 3;
    private static final String[] PHASES = {"control", "deploy", "move", "draw"};

    private final OddsTable _table;
    private final Deque<Step> _todo = new ArrayDeque<>();
    /** How far the turn has come: what belongs to an earlier phase can't be done any more. */
    private int _reached;

    public OddsGameProcess(OddsTable table) {
        _table = table;
        _todo.add(this::setUp);
    }

    @Override
    public void process(SwccgGame game) {
        Step step = _todo.poll();
        if (step != null)
            step.take(game);
    }

    @Override
    public GameProcess getNextProcess() {
        return this;
    }

    /** Puts steps in front of what is still to do, in this order. */
    private void first(Step... steps) {
        for (int i = steps.length - 1; i >= 0; i--)
            _todo.addFirst(steps[i]);
    }

    // ---- before the first turn

    private void setUp(SwccgGame game) {
        GameState gameState = game.getGameState();
        OddsSide light = _table.getSide(Side.LIGHT), dark = _table.getSide(Side.DARK);
        for (int site = 0; site < OddsTable.SITES; site++) {
            OddsSide owner = site == OddsTable.SITES - 1 ? dark : light;
            PhysicalCard card = takeFromDeck(gameState, owner.getSeat(), OddsTable.SITE_CARDS[site]);
            gameState.addCardToZone(card, Zone.SIDE_OF_TABLE, owner.getSeat());
            _table.setSite(site, card);
        }
        for (OddsSide side : _table.getSides()) {
            // Battle Plan and Battle Order are on table from the start: a Force drain costs 3 Force
            PhysicalCard plan = takeFromDeck(gameState, side.getSeat(), (side.getSide() == Side.LIGHT ? OddsCard.BATTLE_PLAN : OddsCard.BATTLE_ORDER).getBlueprintId());
            gameState.addCardToZone(plan, Zone.SIDE_OF_TABLE, side.getSeat());
            side.setPlan(plan);
            gameState.shuffleReserveDeck(side.getSeat());
            if (_table.isTutorial() && !side.isAi())
                prepareFirstGame(gameState, side);
            for (int i = 0; i < OddsTable.STARTING_HAND; i++)
                drawFromReserve(gameState, side);
        }
        gameState.sendMessage("Never Tell Me The Odds: " + light.getName() + " against " + dark.getName() + " on Endor. Nobody is on table yet.");
        _table.event(game, "start", null).text("Nobody is on table yet. Deploy characters for their numbers, and insert your card in their Reserve Deck: when it comes to the top, the lower total loses the difference.");
        _todo.add(this::askForBet);
        // As in the card game, the Dark Side goes first
        _todo.add(g -> startTurn(g, dark));
    }

    private static PhysicalCard takeFromDeck(GameState gameState, String seat, String blueprintId) {
        for (PhysicalCard card : gameState.getReserveDeck(seat))
            if (blueprintId.equals(card.getBlueprintId(true))) {
                gameState.removeCardsFromZone(List.of(card));
                return card;
            }
        throw new IllegalStateException("The deck of " + seat + " needs " + blueprintId);
    }

    /** In a first game the learner begins with cards to learn from. */
    private void prepareFirstGame(GameState gameState, OddsSide side) {
        List<String> wanted = new ArrayList<>(side.getSide() == Side.LIGHT ? FIRST_LIGHT : FIRST_DARK);
        java.util.Collections.reverse(wanted);
        for (String id : wanted)
            for (PhysicalCard card : new ArrayList<>(gameState.getReserveDeck(side.getSeat())))
                if (id.equals(card.getBlueprintId(true))) {
                    gameState.removeCardsFromZone(List.of(card));
                    gameState.addCardToTopOfZone(card, Zone.RESERVE_DECK, card.getOwner());
                    break;
                }
    }

    private void askForBet(SwccgGame game) {
        Stakes stakes = _table.getStakes();
        if (stakes == null)
            return;
        OddsSide side = _table.getSide(stakes.getPlayer());
        int most = stakes.getMaximumBet();
        if (most < 1) {
            game.getGameState().sendMessage(side.getSeat() + " has no credits to bet");
            return;
        }
        game.getUserFeedback().sendAwaitingDecision(side.getSeat(), new IntegerAwaitingDecision("Choose your bet (1 to " + most + " credits)", 1, most, Math.min(10, most)) {
            @Override
            public void decisionMade(int bet) {
                stakes.setBet(bet);
                String credits = bet + " credit" + GameUtils.s(bet);
                game.getGameState().sendMessage(side.getSeat() + " bets " + credits);
                _table.event(game, "bet", side).with("amount", bet).text(side.getName() + " bets " + credits + ".");
            }
        });
    }

    // ---- a turn: activate phase

    private void startTurn(SwccgGame game, OddsSide active) {
        if (isOver(game))
            return;
        _table.nextTurn(active);
        _table.setPhase("activate");
        _reached = CONTROL;
        log(game, "turn", active, possessive(active.getName()) + " turn.");
        List<Step> steps = new ArrayList<>();
        // "Explodes at beginning of your next turn"
        for (OddsTable.Mine mine : _table.getMines())
            if (mine.owner() == active && mine.turn() < _table.getTurn())
                steps.add(g -> explode(g, mine));
        steps.add(g -> askToActivate(g, active));
        first(steps.toArray(new Step[0]));
    }

    // ---- Timer Mine

    private void explode(SwccgGame game, OddsTable.Mine mine) {
        if (isOver(game) || !_table.getMines().contains(mine))
            return;
        OddsSide owner = mine.owner(), other = _table.getOther(owner);
        drawDestiny(game, owner, "Timer Mine", (g, drawn) -> {
            if (!_table.getMines().remove(mine))
                return;
            int number = OddsPiece.destiny(drawn), there = other.getAt(mine.site()).size(), lost = Math.min(number, there);
            g.getGameState().removeCardsFromZone(List.of(mine.card()));
            put(g, mine.card(), Zone.LOST_PILE);
            log(g, "explode", owner, "Timer Mine explodes at " + OddsTable.SITE_NAMES[mine.site()] + ": destiny " + number + ". "
                    + (lost == 0 ? "Nobody of " + other.getName() + " is there." : other.getName() + " loses " + (lost == there ? (there == 1 ? "the character" : "all " + there + " characters") : lost + " of " + there + " characters") + " there."))
                    .card(ShownCard.of(mine.card())).with("site", mine.site()).with("number", number).with("mine", true);
            Step[] steps = new Step[lost];
            for (int i = 0; i < lost; i++)
                steps[i] = h -> loseToMine(h, other, mine.site());
            first(steps);
        });
    }

    /** "Owner's choice": who lost a character to a mine chooses which. */
    private void loseToMine(SwccgGame game, OddsSide side, int site) {
        List<OddsPiece> there = side.getAt(site);
        if (isOver(game) || there.isEmpty())
            return;
        if (there.size() == 1) {
            removePiece(game, there.get(0), "mine");
            return;
        }
        List<OddsOption> options = new ArrayList<>();
        for (OddsPiece piece : there)
            options.add(new OddsOption("piece", "mine", piece.getTitle(), "Destiny " + piece.getDestiny() + (piece.getAbility() > 0 ? ", ability " + piece.getAbility() : ", a droid"), 0, ShownCard.of(piece.getCard()), 0, site, piece.getCard().getCardId(), 0));
        ask(game, side, "mine", "The Timer Mine takes one of your characters at " + OddsTable.SITE_NAMES[site] + ". Choose which.", options, index -> removePiece(game, there.get(index), "mine"));
    }

    /** A mining droid defuses a mine at its site for 1 Force, in its owner's turn. */
    private void addDefuses(SwccgGame game, OddsSide active, List<OddsOption> options, List<Step> steps) {
        if (force(game, active) < OddsCard.DEFUSE_PRICE)
            return;
        for (OddsTable.Mine mine : _table.getMines()) {
            if (mine.owner() == active)
                continue;
            for (OddsPiece droid : active.getAt(mine.site()))
                if (droid.isMiningDroid()) {
                    add(options, steps, new OddsOption("piece", "defuse", "Defuse the Timer Mine", droid.getTitle() + " at " + OddsTable.SITE_NAMES[mine.site()] + " defuses it.", OddsCard.DEFUSE_PRICE,
                            ShownCard.of(mine.card()), 0, mine.site(), 0, droid.getCard().getCardId()), g -> {
                        if (!_table.getMines().remove(mine))
                            return;
                        payForce(g, active, OddsCard.DEFUSE_PRICE);
                        g.getGameState().removeCardsFromZone(List.of(mine.card()));
                        put(g, mine.card(), Zone.LOST_PILE);
                        log(g, "defuse", active, droid.getTitle() + " defuses the Timer Mine at " + OddsTable.SITE_NAMES[mine.site()] + ".").card(ShownCard.of(mine.card())).with("site", mine.site());
                    });
                    break;
                }
        }
    }

    /** How much Force: each takes a card off the top of the Reserve Deck, and so brings an insert in it nearer. */
    private void askToActivate(SwccgGame game, OddsSide active) {
        int most = Math.min(_table.getForceGeneration(active), reserve(game, active));
        List<OddsOption> options = new ArrayList<>();
        for (int i = 0; i <= most; i++) {
            int chance = OddsTable.chance(game.getGameState(), active.getSeat(), i);
            options.add(new OddsOption("activate", "activate", i == 0 ? "Activate no Force" : "Activate " + i + " Force",
                    i == 0 || OddsTable.places(game.getGameState(), active.getSeat()) == 0 ? null : chance + "% that the insert comes up", 0, null, i, -1, 0, chance));
        }
        ask(game, active, "activate", "Activate Force", options, index -> {
            Step[] steps = new Step[index + 1];
            for (int i = 0; i < index; i++)
                steps[i] = g -> activateOne(g, active);
            steps[index] = g -> {
                log(g, "activate", active, active.getName() + " activates " + (index == 0 ? "no" : String.valueOf(index)) + " Force" + (index < most ? ", of " + most : "") + ".")
                        .with("amount", index).with("most", most);
                first(h -> askBefore(h, active));
            };
            first(steps);
        });
    }

    private void activateOne(SwccgGame game, OddsSide side) {
        if (isOver(game) || reserve(game, side) == 0)
            return;
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(side.getSeat());
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.FORCE_PILE);
        checkInsert(game, side);
    }

    /** Before the control phase the other player may relocate: "at any time", and the last moment before weapons fire. */
    private void askBefore(SwccgGame game, OddsSide active) {
        OddsSide other = _table.getOther(active);
        List<OddsOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        addTransports(game, other, options, steps);
        if (options.isEmpty()) {
            first(g -> startActing(g, active));
            return;
        }
        options.add(new OddsOption("pass", "pass", "Do nothing", null, 0, null, 0, -1, 0, 0));
        ask(game, other, "before", possessive(active.getName()) + " control phase begins. Relocate first?", options, index -> {
            if (index < steps.size())
                first(steps.get(index), g -> startActing(g, active));
            else
                first(g -> startActing(g, active));
        });
    }

    // ---- the insert

    /** After the top of a Reserve Deck changed: an insert that is on top now is lost, and the totals are compared. */
    private void checkInsert(SwccgGame game, OddsSide side) {
        GameState gameState = game.getGameState();
        PhysicalCard top = gameState.getTopOfReserveDeck(side.getSeat());
        if (top == null || !top.isInserted() || isOver(game))
            return;
        OddsSide owner = _table.getSide(top.getOwner());
        ShownCard shown = ShownCard.of(top);
        gameState.removeCardsFromZone(List.of(top));
        put(game, top, Zone.LOST_PILE);
        owner.setTicking(null);
        int here = side.getTotal(), theirs = owner.getTotal();
        OddsSide loser = here < theirs ? side : theirs < here ? owner : null;
        int amount = Math.abs(here - theirs);
        String text = shown.title() + " reaches the top of " + possessive(side.getName()) + " Reserve Deck. " + side.getName() + " " + here + ", " + owner.getName() + " " + theirs + ": "
                + (loser == null ? "a tie, nobody loses Force." : loser.getName() + " loses " + amount + " Force.");
        game.getGameState().sendMessage(text);
        _table.event(game, "insert", side).card(shown).text(text)
                .with("owner", owner.getSeat()).with("totals", java.util.Map.of(side.getSeat(), here, owner.getSeat(), theirs))
                .with("counted", java.util.Map.of(side.getSeat(), counted(side), owner.getSeat(), counted(owner)))
                .with("loser", loser != null ? loser.getSeat() : null).with("amount", amount);
        if (loser != null)
            first(g -> loseForce(g, loser, amount, "insert"));
    }

    /** The characters whose numbers were totaled, as plain data for the page. */
    private static List<java.util.Map<String, Object>> counted(OddsSide side) {
        List<java.util.Map<String, Object>> cards = new ArrayList<>();
        for (OddsPiece piece : side.getCounted()) {
            java.util.Map<String, Object> card = new java.util.LinkedHashMap<>();
            card.put("cardId", piece.getCard().getCardId());
            card.put("blueprintId", piece.getCard().getBlueprintId(true));
            card.put("title", piece.getTitle());
            card.put("number", piece.getDestiny());
            cards.add(card);
        }
        return cards;
    }

    // ---- losing Force

    /** Force is lost one at a time, each from hand or from the top of the Reserve Deck, Force Pile or Used Pile. */
    private void loseForce(SwccgGame game, OddsSide side, int amount, String cause) {
        if (amount <= 0 || isOver(game))
            return;
        first(g -> loseOne(g, side, amount, cause, false));
    }

    private void loseOne(SwccgGame game, OddsSide side, int left, String cause, boolean allFromReserve) {
        if (left <= 0 || isOver(game))
            return;
        GameState gameState = game.getGameState();
        String seat = side.getSeat();
        int reserve = reserve(game, side), force = force(game, side), used = gameState.getUsedPile(seat).size();
        List<PhysicalCard> hand = hand(game, side);
        if (reserve + force + used + hand.size() == 0)
            return;
        if (allFromReserve && reserve > 0) {
            first(g -> lose(g, side, Zone.RESERVE_DECK, null, cause), g -> loseOne(g, side, left - 1, cause, true));
            return;
        }
        List<OddsOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        if (reserve > 0) {
            add(options, steps, new OddsOption("pile", "lose", "Top of your Reserve Deck", "The next card comes up.", 0, null, 1, 0, 0, 0), g -> lose(g, side, Zone.RESERVE_DECK, null, cause));
            if (left > 1 && reserve >= left)
                add(options, steps, new OddsOption("pile", "loseAll", "All " + left + " from your Reserve Deck", null, 0, null, left, 0, 0, 0), null);
        }
        if (force > 0)
            add(options, steps, new OddsOption("pile", "lose", "Top of your Force Pile", "Force you could have used.", 0, null, 1, 1, 0, 0), g -> lose(g, side, Zone.FORCE_PILE, null, cause));
        if (used > 0)
            add(options, steps, new OddsOption("pile", "lose", "Top of your Used Pile", null, 0, null, 1, 2, 0, 0), g -> lose(g, side, Zone.USED_PILE, null, cause));
        for (PhysicalCard card : hand)
            add(options, steps, new OddsOption("card", "lose", "Lose this card", null, 0, ShownCard.of(card), 1, -1, 0, 0), g -> lose(g, side, Zone.HAND, card, cause));
        if (options.size() == 1) {
            first(steps.get(0), g -> loseOne(g, side, left - 1, cause, false));
            return;
        }
        ask(game, side, "lose", "Lose " + left + " Force: from where?", options, index -> {
            Step step = steps.get(index);
            if (step == null)
                first(g -> loseOne(g, side, left, cause, true));
            else
                first(step, g -> loseOne(g, side, left - 1, cause, false));
        });
    }

    private void lose(SwccgGame game, OddsSide side, Zone from, PhysicalCard card, String cause) {
        GameState gameState = game.getGameState();
        String seat = side.getSeat();
        if (card == null)
            card = from == Zone.RESERVE_DECK ? (reserve(game, side) > 0 ? gameState.getTopOfReserveDeck(seat) : null)
                    : from == Zone.FORCE_PILE ? gameState.getTopOfForcePile(seat) : gameState.getTopOfUsedPile(seat);
        if (card == null)
            return;
        ShownCard shown = ShownCard.of(card);
        gameState.removeCardsFromZone(List.of(card));
        put(game, card, Zone.LOST_PILE);
        _table.countLost(seat, cause, 1);
        String where = from == Zone.RESERVE_DECK ? "the Reserve Deck" : from == Zone.FORCE_PILE ? "the Force Pile" : from == Zone.USED_PILE ? "the Used Pile" : "hand";
        log(game, "lose", side, side.getName() + " loses " + shown.title() + " from " + where + ".").card(shown).with("from", from.name()).with("cause", cause);
        if (gameState.getPlayerLifeForce(seat) <= 0) {
            finish(game, _table.getOther(side), cause);
            return;
        }
        if (from == Zone.RESERVE_DECK)
            checkInsert(game, side);
    }

    // ---- destiny

    /** Draws destiny: the card goes face up on the Used Pile. An insert under it acts first, then Program Trap, then what it was drawn for. */
    private void drawDestiny(SwccgGame game, OddsSide side, String what, BiConsumer<SwccgGame, PhysicalCard> then) {
        if (reserve(game, side) == 0) {
            log(game, "noDestiny", side, side.getName() + " has no card left in the Reserve Deck: no destiny.");
            first(g -> then.accept(g, null));
            return;
        }
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(side.getSeat());
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.USED_PILE);
        int number = OddsPiece.destiny(card);
        log(game, "destiny", side, side.getName() + " draws destiny: " + title(card) + ", " + number + ".").card(ShownCard.of(card)).with("what", what).with("value", number);
        first(g -> checkInsert(g, side), g -> checkTraps(g, number), g -> then.accept(g, card));
    }

    /** Program Trap: a destiny that matches the number of characters at the droid's site. */
    private void checkTraps(SwccgGame game, int number) {
        if (isOver(game))
            return;
        for (OddsSide side : _table.getSides())
            for (OddsPiece droid : side.getActive()) {
                if (droid.getTrap() == null)
                    continue;
                List<OddsPiece> here = _table.getCharactersAt(droid.getSite());
                if (here.size() != number)
                    continue;
                log(game, "explode", droid.getOwner(), "Program Trap: the destiny matches the " + number + " character" + GameUtils.s(number) + " at " + OddsTable.SITE_NAMES[droid.getSite()] + ". " + droid.getTitle() + " explodes.")
                        .card(ShownCard.of(droid.getTrap())).with("site", droid.getSite());
                for (OddsPiece piece : here)
                    removePiece(game, piece, "trap");
            }
    }

    /** A character is lost, with what it carries. */
    private void removePiece(SwccgGame game, OddsPiece piece, String why) {
        OddsSide owner = piece.getOwner();
        if (owner.getPiece(piece.getCard().getCardId()) == null)
            return;
        GameState gameState = game.getGameState();
        ShownCard shown = ShownCard.of(piece.getCard());
        for (PhysicalCard carried : new PhysicalCard[]{piece.getWeapon(), piece.getTrap()})
            if (carried != null) {
                gameState.removeCardsFromZone(List.of(carried));
                put(game, carried, Zone.LOST_PILE);
            }
        piece.setWeapon(null);
        piece.setTrap(null);
        piece.setMissing(false);
        owner.remove(piece);
        gameState.removeCardsFromZone(List.of(piece.getCard()));
        put(game, piece.getCard(), Zone.LOST_PILE);
        log(game, "characterLost", owner, shown.title() + " is lost.").card(shown).with("why", why).with("site", piece.getSite());
    }

    // ---- the rest of the turn

    private void startActing(SwccgGame game, OddsSide active) {
        _reached = CONTROL;
        first(g -> askToAct(g, active));
    }

    private void reach(int phase) {
        _reached = Math.max(_reached, phase);
        _table.setPhase(PHASES[_reached]);
    }

    private void askToAct(SwccgGame game, OddsSide active) {
        if (isOver(game))
            return;
        if (game.getGameState().getPlayerLifeForce(active.getSeat()) <= 0) {
            finish(game, _table.getOther(active), "empty");
            return;
        }
        _table.setPhase(PHASES[_reached]);
        List<OddsOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        if (_reached <= CONTROL) {
            addShots(game, active, options, steps);
            addDrains(game, active, options, steps);
        }
        addDefuses(game, active, options, steps);
        if (_reached <= DEPLOY)
            addDeploys(game, active, options, steps);
        if (_reached <= MOVE)
            addMoves(game, active, options, steps);
        addTransports(game, active, options, steps);
        if (force(game, active) > 0)
            add(options, steps, new OddsOption("draw", "draw", "Draw a card", "The top card of your Force Pile goes to your hand.", 0, null, 0, -1, 0, 0), g -> {
                reach(DRAW);
                PhysicalCard card = g.getGameState().getTopOfForcePile(active.getSeat());
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                log(g, "drawCard", active, active.getName() + " draws a card.");
            });
        options.add(new OddsOption("end", "end", "End your turn", null, 0, null, 0, -1, 0, 0));
        ask(game, active, "turn", "Your turn", options, index -> {
            if (index < steps.size())
                first(steps.get(index), g -> askToAct(g, active));
            else
                first(g -> endTurn(g, active));
        });
    }

    // ---- control phase: weapons

    private void addShots(SwccgGame game, OddsSide shooter, List<OddsOption> options, List<Step> steps) {
        // There are no battles here, so a character fires its weapon once in its owner's control phase
        PhysicalCard fire = null;
        OddsSide other = _table.getOther(shooter);
        int force = force(game, shooter);
        for (OddsPiece piece : shooter.getActive()) {
            OddsCard weapon = piece.getWeaponCard();
            if (weapon == null || weapon.getFire() > force || piece.getFiredInTurn() == _table.getTurn())
                continue;
            if (weapon.getKind() == Kind.GRENADE) {
                if (fire == null)
                    continue;
                for (int site = 0; site < OddsTable.SITES; site++)
                    if (Math.abs(site - piece.getSite()) <= 1 && !other.getAt(site).isEmpty()) {
                        int at = site;
                        add(options, steps, new OddsOption("piece", "throw", "Throw at " + OddsTable.SITE_NAMES[site],
                                title(fire) + ": " + piece.getTitle() + " throws the Concussion Grenade. Every character there with the destiny number drawn is lost; on a 0 only " + piece.getTitle() + ".",
                                0, ShownCard.of(fire), 0, site, 0, piece.getCard().getCardId()), g -> throwGrenade(g, shooter, fire, piece, at));
                    }
                continue;
            }
            for (OddsPiece target : other.getActive()) {
                if (Math.abs(target.getSite() - piece.getSite()) > 1)
                    continue;
                int bonus = bonus(shooter, piece, target, fire);
                add(options, steps, new OddsOption("piece", "fire", "Fire at " + target.getTitle(),
                        piece.getTitle() + " fires the " + title(piece.getWeapon()) + ". Destiny" + (bonus > 0 ? " + " + bonus : "") + " has to be over " + target.getDefenseValue()
                                + (target.isDroid() ? " (a droid has no ability): a sure hit." : " (ability)."),
                        weapon.getFire(), ShownCard.of(piece.getWeapon()), bonus, target.getSite(), target.getCard().getCardId(), piece.getCard().getCardId()), g -> shoot(g, shooter, fire, piece, target));
            }
        }
    }

    /** What is added to a weapon destiny: the weapon, the one who fires, and the A280 from a scout alone at the next site. */
    public static int bonus(OddsSide shooter, OddsPiece piece, OddsPiece target, PhysicalCard fire) {
        OddsCard weapon = piece.getWeaponCard();
        int bonus = weapon.getBonus() + piece.getAim();
        if (piece.isHan() && fire != null && OddsCard.forBlueprint(fire.getBlueprintId(true)) == OddsCard.SORRY_ABOUT_THE_MESS)
            bonus++;
        if (weapon == OddsCard.A280_SHARPSHOOTER_RIFLE && shooter.getAt(piece.getSite()).size() == 1 && target.getSite() != piece.getSite())
            bonus += 2;
        return bonus;
    }

    private void shoot(SwccgGame game, OddsSide shooter, PhysicalCard fire, OddsPiece piece, OddsPiece target) {
        reach(CONTROL);
        OddsCard weapon = piece.getWeaponCard();
        int bonus = bonus(shooter, piece, target, fire);
        if (fire != null)
            play(game, shooter, fire, Zone.LOST_PILE);
        piece.setFiredInTurn(_table.getTurn());
        payForce(game, shooter, weapon.getFire());
        log(game, "fire", shooter, piece.getTitle() + " fires the " + title(piece.getWeapon()) + " at " + target.getTitle() + ".")
                .card(ShownCard.of(piece.getWeapon())).with("by", piece.getCard().getCardId()).with("target", target.getCard().getCardId());
        drawDestiny(game, shooter, "weapon", (g, drawn) -> {
            if (target.getOwner().getPiece(target.getCard().getCardId()) == null)
                return;
            if (drawn == null) {
                log(g, "missed", shooter, "No destiny: the shot misses " + target.getTitle() + ".");
                return;
            }
            int total = OddsPiece.destiny(drawn) + bonus;
            boolean hit = total > target.getDefenseValue();
            log(g, hit ? "hit" : "missed", shooter, "Weapon destiny " + OddsPiece.destiny(drawn) + (bonus > 0 ? " + " + bonus + " = " + total : "") + " against " + target.getDefenseValue() + ": "
                    + (hit ? target.getTitle() + " is hit." : "the shot misses " + target.getTitle() + "."))
                    .with("total", total).with("against", target.getDefenseValue()).with("target", target.getCard().getCardId());
            if (hit)
                removePiece(g, target, "weapon");
        });
    }

    private void throwGrenade(SwccgGame game, OddsSide thrower, PhysicalCard fire, OddsPiece piece, int site) {
        reach(CONTROL);
        PhysicalCard grenade = piece.getWeapon();
        play(game, thrower, fire, Zone.LOST_PILE);
        log(game, "fire", thrower, piece.getTitle() + " throws the Concussion Grenade at " + OddsTable.SITE_NAMES[site] + ".")
                .card(ShownCard.of(grenade)).with("by", piece.getCard().getCardId()).with("site", site);
        drawDestiny(game, thrower, "grenade", (g, drawn) -> {
            boolean carried = piece.getWeapon() == grenade && thrower.getPiece(piece.getCard().getCardId()) != null;
            if (carried) {
                piece.setWeapon(null);
                g.getGameState().removeCardsFromZone(List.of(grenade));
                put(g, grenade, Zone.LOST_PILE);
            }
            if (drawn == null)
                return;
            int number = OddsPiece.destiny(drawn);
            if (number == 0) {
                log(g, "grenade", thrower, "Destiny 0: only " + piece.getTitle() + " is lost.").with("value", 0);
                removePiece(g, piece, "grenade");
                return;
            }
            List<OddsPiece> lost = new ArrayList<>();
            for (OddsPiece here : _table.getCharactersAt(site))
                if (here.getDestiny() == number)
                    lost.add(here);
            log(g, "grenade", thrower, "Destiny " + number + ": " + (lost.isEmpty() ? "nobody at " + OddsTable.SITE_NAMES[site] + " has that destiny number."
                    : lost.size() + " character" + GameUtils.s(lost.size()) + " with destiny number " + number + " at " + OddsTable.SITE_NAMES[site] + (lost.size() == 1 ? " is" : " are") + " lost."))
                    .with("value", number).with("site", site);
            for (OddsPiece here : _table.getCharactersAt(site)) {
                PhysicalCard weapon = here.getWeapon();
                if (weapon != null && OddsPiece.destiny(weapon) == number && !lost.contains(here)) {
                    here.setWeapon(null);
                    g.getGameState().removeCardsFromZone(List.of(weapon));
                    put(g, weapon, Zone.LOST_PILE);
                    log(g, "weaponLost", here.getOwner(), title(weapon) + " of " + here.getTitle() + " has destiny number " + number + " too and is lost.").card(ShownCard.of(weapon));
                }
            }
            for (OddsPiece here : lost)
                removePiece(g, here, "grenade");
        });
    }

    // ---- control phase: Force drains

    private void addDrains(SwccgGame game, OddsSide active, List<OddsOption> options, List<Step> steps) {
        int cost = _table.getDrainCost();
        if (force(game, active) < cost)
            return;
        for (int site = 0; site < OddsTable.SITES; site++) {
            if (!_table.controls(active, site) || _table.hasDrained(site))
                continue;
            int at = site, amount = _table.getDrain(active, site);
            add(options, steps, new OddsOption("site", "drain", "Force drain at " + OddsTable.SITE_NAMES[site],
                    _table.getOther(active).getName() + " loses " + amount + " Force." + (cost > 0 ? " Battle Plan or Battle Order: first use " + cost + " Force." : ""),
                    cost, null, amount, site, 0, 0), g -> drain(g, active, at));
        }
    }

    private void drain(SwccgGame game, OddsSide active, int site) {
        reach(CONTROL);
        OddsSide other = _table.getOther(active);
        int amount = _table.getDrain(active, site);
        _table.setDrained(site);
        payForce(game, active, _table.getDrainCost());
        log(game, "drain", active, active.getName() + " Force drains at " + OddsTable.SITE_NAMES[site] + " for " + amount + ".").with("site", site).with("amount", amount);
        PhysicalCard cancel = inHand(game, other, Kind.CANCEL);
        if (cancel == null) {
            first(g -> loseForce(g, other, amount, "drain"));
            return;
        }
        List<OddsOption> options = new ArrayList<>();
        int here = active.getAt(site).size();
        options.add(new OddsOption("card", "cancel", "Cancel the Force drain", "Then you draw destiny: over " + here + ", and you choose one of their " + here + " character" + GameUtils.s(here) + " there to be missing.",
                0, ShownCard.of(cancel), 0, site, 0, 0));
        options.add(new OddsOption("pass", "pass", "Lose " + amount + " Force", null, 0, null, amount, site, 0, 0));
        ask(game, other, "cancel", active.getName() + " Force drains at " + OddsTable.SITE_NAMES[site] + " for " + amount, options, index -> {
            if (index == 0)
                first(g -> cancelDrain(g, other, active, site, cancel));
            else
                first(g -> loseForce(g, other, amount, "drain"));
        });
    }

    private void cancelDrain(SwccgGame game, OddsSide player, OddsSide drainer, int site, PhysicalCard cancel) {
        play(game, player, cancel, Zone.LOST_PILE);
        log(game, "drainCanceled", player, "The Force drain at " + OddsTable.SITE_NAMES[site] + " is canceled.").with("site", site);
        drawDestiny(game, player, "wilderness", (g, drawn) -> {
            List<OddsPiece> here = drainer.getAt(site);
            if (drawn == null || here.isEmpty())
                return;
            int number = OddsPiece.destiny(drawn);
            if (number <= here.size()) {
                log(g, "found", player, "Destiny " + number + " is not over the " + here.size() + " character" + GameUtils.s(here.size()) + " there: nobody goes missing.");
                return;
            }
            if (here.size() == 1) {
                goMissing(g, here.get(0));
                return;
            }
            List<OddsOption> options = new ArrayList<>();
            for (OddsPiece piece : here)
                options.add(new OddsOption("piece", "missing", piece.getTitle(), "Destiny number " + piece.getDestiny() + (piece.isDroid() ? ", a droid." : ", ability " + piece.getAbility() + "."),
                        0, ShownCard.of(piece.getCard()), 0, site, piece.getCard().getCardId(), 0));
            ask(g, player, "missing", "Destiny " + number + " is over their " + here.size() + " characters: choose one to be missing", options, index -> first(h -> goMissing(h, here.get(index))));
        });
    }

    private void goMissing(SwccgGame game, OddsPiece piece) {
        if (piece.getOwner().getPiece(piece.getCard().getCardId()) == null)
            return;
        piece.setMissing(true);
        log(game, "missing", piece.getOwner(), piece.getTitle() + " is missing: no presence, and the destiny number does not count.")
                .card(ShownCard.of(piece.getCard())).with("site", piece.getSite());
    }

    // ---- deploy phase

    private void addDeploys(SwccgGame game, OddsSide active, List<OddsOption> options, List<Step> steps) {
        OddsSide other = _table.getOther(active);
        int force = force(game, active);
        for (PhysicalCard card : hand(game, active)) {
            OddsCard what = what(card);
            ShownCard shown = ShownCard.of(card);
            if (what == null) {
                int cost = OddsPiece.deployCost(card);
                if (cost > force || (OddsPiece.isUnique(card) && active.hasOnTable(card)))
                    continue;
                for (int site = 0; site < OddsTable.SITES; site++) {
                    int at = site;
                    // Emperor Palpatine: "Never deploys or moves to a site opponent occupies"
                    if (OddsCard.EMPEROR_PALPATINE.equals(card.getBlueprintId(true)) && other.hasPresence(site))
                        continue;
                    add(options, steps, new OddsOption("card", "deploy", "Deploy to " + OddsTable.SITE_NAMES[site], null, cost, shown, 0, site, 0, 0), g -> {
                        reach(DEPLOY);
                        payForce(g, active, cost);
                        g.getGameState().removeCardsFromZone(List.of(card));
                        g.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, active.getSeat());
                        active.add(card, at);
                        log(g, "deploy", active, active.getName() + " deploys " + title(card) + " to " + OddsTable.SITE_NAMES[at] + ".").card(ShownCard.of(card)).with("site", at);
                    });
                }
                continue;
            }
            switch (what.getKind()) {
                case INSERT -> {
                    // not in the first turn of the game: the other player has had no chance to deploy anybody
                    if (active.getTicking() == null && _table.getTurn() > 1)
                        add(options, steps, new OddsOption("card", "insert", "Insert in their Reserve Deck", what.getText(), 0, shown, 0, -1, 0, 0), g -> insert(g, active, card));
                }
                case MINE -> {
                    for (int site = 0; site < OddsTable.SITES; site++) {
                        int at = site;
                        boolean droid = false, mined = false;
                        for (OddsPiece piece : active.getAt(site))
                            droid |= piece.isMiningDroid();
                        for (OddsTable.Mine mine : _table.getMines())
                            mined |= mine.owner() == active && mine.site() == site;
                        if (!droid || mined)
                            continue;
                        add(options, steps, new OddsOption("card", "deploy", "Deploy at " + OddsTable.SITE_NAMES[site], what.getText(), 0, shown, 0, site, 0, 0), g -> {
                            reach(DEPLOY);
                            g.getGameState().removeCardsFromZone(List.of(card));
                            g.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, active.getSeat());
                            _table.getMines().add(new OddsTable.Mine(card, active, at, _table.getTurn()));
                            log(g, "deploy", active, active.getName() + " deploys a Timer Mine at " + OddsTable.SITE_NAMES[at] + ". It explodes at the beginning of " + possessive(active.getName()) + " next turn.")
                                    .card(ShownCard.of(card)).with("site", at).with("mine", true);
                        });
                    }
                }
                case RIFLE, GRENADE -> {
                    if (what.getDeploy() > force || !roomFor(active, what))
                        continue;
                    for (OddsPiece piece : active.getActive())
                        if (canCarry(piece, what))
                            add(options, steps, new OddsOption("card", "deploy", "Deploy on " + piece.getTitle(), what.getText(), what.getDeploy(), shown, 0, piece.getSite(), piece.getCard().getCardId(), 0), g -> {
                                reach(DEPLOY);
                                payForce(g, active, what.getDeploy());
                                g.getGameState().removeCardsFromZone(List.of(card));
                                g.getGameState().attachCard(card, piece.getCard());
                                piece.setWeapon(card);
                                log(g, "deploy", active, active.getName() + " deploys " + title(card) + " on " + piece.getTitle() + ".").card(ShownCard.of(card)).with("on", piece.getCard().getCardId());
                            });
                }
                case TRAP -> {
                    if (trapOnTable())
                        continue;
                    for (OddsSide side : new OddsSide[]{other, active})
                        for (OddsPiece piece : side.getActive()) {
                            int cost = side == active ? 1 : what.getDeploy();
                            if (!piece.canBeTrapped() || cost > force)
                                continue;
                            int here = _table.getCharactersAt(piece.getSite()).size();
                            add(options, steps, new OddsOption("card", "deploy", "Deploy on " + (side == active ? "your " : "their ") + piece.getTitle(),
                                    "It explodes when a destiny of " + here + " is drawn: the number of characters at " + OddsTable.SITE_NAMES[piece.getSite()] + " now.",
                                    cost, shown, 0, piece.getSite(), piece.getCard().getCardId(), 0), g -> {
                                reach(DEPLOY);
                                payForce(g, active, cost);
                                g.getGameState().removeCardsFromZone(List.of(card));
                                g.getGameState().attachCard(card, piece.getCard());
                                piece.setTrap(card);
                                log(g, "deploy", active, active.getName() + " deploys Program Trap on " + piece.getTitle() + ".").card(ShownCard.of(card)).with("on", piece.getCard().getCardId());
                            });
                        }
                }
                default -> {
                }
            }
        }
    }

    /** A character carries one weapon; the A280 goes on a scout. */
    public static boolean canCarry(OddsPiece piece, OddsCard weapon) {
        return piece.isWarrior() && piece.getWeapon() == null && (weapon != OddsCard.A280_SHARPSHOOTER_RIFLE || piece.isScout());
    }

    /** The A280 Sharpshooter Rifle is limited to two on table. */
    private static boolean roomFor(OddsSide side, OddsCard weapon) {
        if (weapon != OddsCard.A280_SHARPSHOOTER_RIFLE)
            return true;
        int count = 0;
        for (OddsPiece piece : side.getPieces())
            if (piece.getWeaponCard() == weapon)
                count++;
        return count < 2;
    }

    private boolean trapOnTable() {
        for (OddsSide side : _table.getSides())
            for (OddsPiece piece : side.getPieces())
                if (piece.getTrap() != null)
                    return true;
        return false;
    }

    private void insert(SwccgGame game, OddsSide active, PhysicalCard card) {
        reach(DEPLOY);
        OddsSide other = _table.getOther(active);
        GameState gameState = game.getGameState();
        ShownCard shown = ShownCard.of(card);
        gameState.removeCardsFromZone(List.of(card));
        card.setInserted(true);
        gameState.addCardToZone(card, Zone.RESERVE_DECK, other.getSeat());
        gameState.shufflePile(other.getSeat(), Zone.RESERVE_DECK);
        active.setTicking(card);
        log(game, "insertIn", active, active.getName() + " inserts " + shown.title() + " in " + possessive(other.getName()) + " Reserve Deck, which is shuffled.").card(shown)
                .with("into", other.getSeat()).with("places", OddsTable.places(gameState, other.getSeat()));
        checkInsert(game, other);
    }

    // ---- move phase, and relocating

    private void addMoves(SwccgGame game, OddsSide active, List<OddsOption> options, List<Step> steps) {
        if (force(game, active) < OddsTable.MOVE_PRICE)
            return;
        for (int from = 0; from < OddsTable.SITES; from++) {
            List<OddsPiece> movable0 = new ArrayList<>();
            for (OddsPiece piece : active.getAt(from))
                if (piece.getMovedInTurn() != _table.getTurn())
                    movable0.add(piece);
            List<OddsPiece> all = movable0;
            for (int to : new int[]{from - 1, from + 1}) {
                if (to < 0 || to >= OddsTable.SITES)
                    continue;
                List<OddsPiece> movable = mayGo(all, to);
                if (movable.isEmpty())
                    continue;
                for (OddsPiece piece : movable)
                    add(options, steps, new OddsOption("piece", "move", "Move to " + OddsTable.SITE_NAMES[to], null, OddsTable.MOVE_PRICE, ShownCard.of(piece.getCard()), 0, to, 0, piece.getCard().getCardId()),
                            g -> move(g, active, List.of(piece), to));
                if (movable.size() > 1) {
                    int origin = from;
                    add(options, steps, new OddsOption("site", "moveAll", "Move all " + movable.size() + " from " + OddsTable.SITE_NAMES[from] + " to " + OddsTable.SITE_NAMES[to], null,
                            OddsTable.MOVE_PRICE, null, origin, to, 0, 0), g -> move(g, active, movable, to));
                }
            }
        }
    }

    /** Emperor Palpatine never moves to a site the opponent occupies; everybody else may go. */
    private List<OddsPiece> mayGo(List<OddsPiece> pieces, int to) {
        List<OddsPiece> may = new ArrayList<>();
        for (OddsPiece piece : pieces)
            if (!piece.isEmperor() || !_table.getOther(piece.getOwner()).hasPresence(to))
                may.add(piece);
        return may;
    }

    private void move(SwccgGame game, OddsSide active, List<OddsPiece> pieces, int to) {
        reach(MOVE);
        payForce(game, active, OddsTable.MOVE_PRICE);
        List<Integer> ids = new ArrayList<>();
        for (OddsPiece piece : pieces) {
            piece.setSite(to);
            piece.setMovedInTurn(_table.getTurn());
            ids.add(piece.getCard().getCardId());
        }
        log(game, "move", active, (pieces.size() == 1 ? pieces.get(0).getTitle() + " moves" : pieces.size() + " characters of " + active.getName() + " move") + " to " + OddsTable.SITE_NAMES[to] + ".")
                .with("pieces", ids).with("site", to);
    }

    /** Nabrun Leids and Elis Helrot: all of a player's characters at one site to any other. */
    private void addTransports(SwccgGame game, OddsSide side, List<OddsOption> options, List<Step> steps) {
        PhysicalCard card = inHand(game, side, Kind.TRANSPORT);
        if (card == null)
            return;
        for (int from = 0; from < OddsTable.SITES; from++) {
            int count = side.getAt(from).size();
            if (count == 0)
                continue;
            for (int to = 0; to < OddsTable.SITES; to++) {
                if (to == from || mayGo(side.getAt(from), to).size() < count)
                    continue;
                int origin = from, goal = to;
                add(options, steps, new OddsOption("card", "transport", "Relocate from " + OddsTable.SITE_NAMES[from] + " to " + OddsTable.SITE_NAMES[to],
                        "Your " + count + " character" + GameUtils.s(count) + " there. You draw destiny and use that much Force, or the card is lost and nobody moves.",
                        0, ShownCard.of(card), origin, goal, 0, 0), g -> transport(g, side, card, origin, goal));
            }
        }
    }

    private void transport(SwccgGame game, OddsSide side, PhysicalCard card, int from, int to) {
        String name = title(card);
        game.getGameState().removeCardsFromZone(List.of(card));
        game.getGameState().sendMessage(side.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "play", side).card(ShownCard.of(card)).text(side.getName() + " plays " + name + ": from " + OddsTable.SITE_NAMES[from] + " to " + OddsTable.SITE_NAMES[to] + ".");
        drawDestiny(game, side, "transport", (g, drawn) -> {
            int need = drawn == null ? Integer.MAX_VALUE : OddsPiece.destiny(drawn);
            if (need > force(g, side)) {
                put(g, card, Zone.LOST_PILE);
                log(g, "transportFailed", side, drawn == null ? name + " is lost." : name + " needs " + need + " Force and " + side.getName() + " has " + force(g, side) + ": it is lost and nobody moves.");
                return;
            }
            if (need == 0) {
                relocate(g, side, card, from, to, 0);
                return;
            }
            List<OddsOption> options = new ArrayList<>();
            options.add(new OddsOption("pay", "pay", "Use " + need + " Force and relocate", null, need, null, need, to, 0, 0));
            options.add(new OddsOption("pass", "pass", "Don't: " + name + " is lost", null, 0, null, 0, -1, 0, 0));
            ask(g, side, "pay", name + ": destiny " + need, options, index -> first(h -> {
                if (index == 0)
                    relocate(h, side, card, from, to, need);
                else {
                    put(h, card, Zone.LOST_PILE);
                    log(h, "transportFailed", side, name + " is lost and nobody moves.");
                }
            }));
        });
    }

    private void relocate(SwccgGame game, OddsSide side, PhysicalCard card, int from, int to, int price) {
        payForce(game, side, price);
        put(game, card, Zone.USED_PILE);
        List<Integer> ids = new ArrayList<>();
        for (OddsPiece piece : side.getAt(from)) {
            piece.setSite(to);
            ids.add(piece.getCard().getCardId());
        }
        log(game, "move", side, possessive(side.getName()) + " characters at " + OddsTable.SITE_NAMES[from] + " are relocated to " + OddsTable.SITE_NAMES[to] + (price > 0 ? " for " + price + " Force." : "."))
                .with("pieces", ids).with("site", to);
    }

    // ---- the end

    private void endTurn(SwccgGame game, OddsSide active) {
        for (OddsSide side : _table.getSides())
            game.getGameState().recirculate(side.getSeat());
        _table.event(game, "endTurn", active).text("The Used Piles go under the Reserve Decks.");
        OddsSide next = _table.getOther(active);
        for (OddsSide side : new OddsSide[]{active, next})
            if (game.getGameState().getPlayerLifeForce(side.getSeat()) <= 0) {
                finish(game, _table.getOther(side), "empty");
                return;
            }
        if (_table.getTurn() >= _table.getMostTurns()) {
            // As in a timed game: more Life Force wins; then the higher total; then whoever did not go first
            int one = game.getGameState().getPlayerLifeForce(active.getSeat()), two = game.getGameState().getPlayerLifeForce(next.getSeat());
            OddsSide winner = one != two ? (one > two ? active : next) : active.getTotal() != next.getTotal() ? (active.getTotal() > next.getTotal() ? active : next) : _table.getSide(Side.LIGHT);
            finish(game, winner, "time");
            return;
        }
        _todo.add(g -> startTurn(g, next));
    }

    private void finish(SwccgGame game, OddsSide winner, String cause) {
        if (isOver(game))
            return;
        OddsSide loser = _table.getOther(winner);
        _todo.clear();
        String summary = switch (cause) {
            case "insert" -> winner.getName() + " wins: the insert takes the last of " + possessive(loser.getName()) + " Life Force.";
            case "drain" -> winner.getName() + " wins: Force drains take the last of " + possessive(loser.getName()) + " Life Force.";
            case "time" -> winner.getName() + " wins: after " + _table.getMostTurns() + " turns " + winner.getName() + " has "
                    + (game.getGameState().getPlayerLifeForce(winner.getSeat()) > game.getGameState().getPlayerLifeForce(loser.getSeat()) ? "more Life Force left." : "the same Life Force and the better numbers.");
            default -> winner.getName() + " wins: " + loser.getName() + " has no Life Force left.";
        };
        _table.event(game, "finish", winner).text(summary).with("cause", cause);
        _table.finished(winner.getSeat(), summary, cause);
        game.endOddsTable(winner.getSeat(), summary);
    }

    private boolean isOver(SwccgGame game) {
        return _table.getWinner() != null || game.getWinner() != null;
    }

    // ---- why a card in hand can't be played now

    /**
     * Why a card in this player's hand has no use at this moment of their turn, in words for the player; null when it has one
     * or it is not their turn.
     */
    public static String whyNot(OddsTable table, GameState gameState, OddsSide side, PhysicalCard card) {
        if (table.getActive() != side || !"turn".equals(table.getAsk(side.getSeat())))
            return null;
        String phase = table.getPhase();
        boolean deployOver = "move".equals(phase) || "draw".equals(phase), controlOver = deployOver || "deploy".equals(phase);
        int force = gameState.getForcePile(side.getSeat()).size();
        OddsCard what = what(card);
        if (what == null) {
            if (deployOver)
                return "Your deploy phase is over this turn.";
            if (OddsPiece.isUnique(card) && side.hasOnTable(card))
                return OddsPiece.isArtoo(card) && !side.hasOnTable(title(card)) ? "R2-D2 is on table already: Artoo and R2-D2 are the same droid." : title(card) + " is unique (\u2022): one on table at a time.";
            int cost = OddsPiece.deployCost(card);
            return cost > force ? "Needs " + cost + " Force. You have " + force + "." : null;
        }
        switch (what.getKind()) {
            case INSERT:
                return deployOver ? "Your deploy phase is over this turn." : side.getTicking() != null ? "Your insert is in their Reserve Deck already. One at a time."
                        : table.getTurn() <= 1 ? "Not in the first turn of the game: they have had no chance to deploy." : null;
            case MINE: {
                if (deployOver)
                    return "Your deploy phase is over this turn.";
                boolean droid = false, free = false;
                for (int site = 0; site < OddsTable.SITES; site++) {
                    boolean here = false, mined = false;
                    for (OddsPiece piece : side.getAt(site))
                        here |= piece.isMiningDroid();
                    for (OddsTable.Mine mine : table.getMines())
                        mined |= mine.owner() == side && mine.site() == site;
                    droid |= here;
                    free |= here && !mined;
                }
                return !droid ? "Needs one of your mining droids (LIN) on table: it goes at that site." : free ? null : "Your mine is at that site already.";
            }
            case RIFLE:
            case GRENADE: {
                if (deployOver)
                    return "Your deploy phase is over this turn.";
                if (!roomFor(side, what))
                    return "Only two A280 Sharpshooter Rifles may be on table.";
                boolean carrier = false;
                for (OddsPiece piece : side.getActive())
                    carrier |= canCarry(piece, what);
                if (!carrier)
                    return what == OddsCard.A280_SHARPSHOOTER_RIFLE ? "Needs one of your scouts without a weapon." : "Needs one of your warriors without a weapon.";
                return what.getDeploy() > force ? "Needs " + what.getDeploy() + " Force. You have " + force + "." : null;
            }
            case TRAP: {
                if (deployOver)
                    return "Your deploy phase is over this turn.";
                boolean droid = false;
                for (OddsSide each : table.getSides())
                    for (OddsPiece piece : each.getPieces()) {
                        if (piece.getTrap() != null)
                            return "Program Trap is unique (\u2022) and on table already.";
                        droid |= piece.canBeTrapped() && !piece.isMissing();
                    }
                return !droid ? "Needs a droid on table. Not C-3PO." : force < 1 ? "Needs 1 Force on your droid, 2 on theirs." : null;
            }
            case FIRE: {
                if (controlOver)
                    return "Fire in your control phase: before you deploy.";
                boolean armed = false;
                for (OddsPiece piece : side.getActive())
                    armed |= piece.getWeapon() != null;
                return armed ? "No target in reach, or not enough Force to fire." : "Needs a weapon on one of your warriors.";
            }
            case CANCEL:
                return "Play it when they Force drain you.";
            case TRANSPORT:
                return side.getActive().isEmpty() ? "Needs one of your characters on table." : null;
            default:
                return null;
        }
    }

    // ---- pieces

    private OddsEvent log(SwccgGame game, String type, OddsSide side, String text) {
        game.getGameState().sendMessage(text);
        return _table.event(game, type, side).text(text);
    }

    private void ask(SwccgGame game, OddsSide side, String about, String text, List<OddsOption> options, IntConsumer chosen) {
        String[] labels = new String[options.size()];
        for (int i = 0; i < labels.length; i++) {
            OddsOption option = options.get(i);
            labels[i] = (option.card() != null ? option.card().title() + ": " : "") + option.label() + (option.cost() > 0 ? " (Use " + option.cost() + " Force)" : "");
        }
        _table.setOptions(side.getSeat(), about, options);
        game.getUserFeedback().sendAwaitingDecision(side.getSeat(), new MultipleChoiceAwaitingDecision(text, labels) {
            @Override
            protected void validDecisionMade(int index, String result) {
                _table.setOptions(side.getSeat(), null, null);
                chosen.accept(index);
            }
        });
    }

    private static void add(List<OddsOption> options, List<Step> steps, OddsOption option, Step step) {
        options.add(option);
        steps.add(step);
    }

    /** An Interrupt leaves the hand, for everybody to see. */
    private void play(SwccgGame game, OddsSide side, PhysicalCard card, Zone to) {
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, to);
        game.getGameState().sendMessage(side.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "play", side).card(ShownCard.of(card)).with("lost", to == Zone.LOST_PILE).text(side.getName() + " plays " + title(card) + ".");
    }

    private static void drawFromReserve(GameState gameState, OddsSide side) {
        if (gameState.getReserveDeckSize(side.getSeat()) == 0)
            return;
        PhysicalCard card = gameState.getTopOfReserveDeck(side.getSeat());
        gameState.removeCardsFromZone(List.of(card));
        gameState.addCardToZone(card, Zone.HAND, card.getOwner());
    }

    private static void payForce(SwccgGame game, OddsSide side, int amount) {
        for (int i = 0; i < amount && force(game, side) > 0; i++) {
            PhysicalCard card = game.getGameState().getTopOfForcePile(side.getSeat());
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.USED_PILE);
        }
    }

    /** Puts a card that is in no zone on top of one of its owner's piles, or in hand. */
    private static void put(SwccgGame game, PhysicalCard card, Zone zone) {
        if (zone == Zone.HAND)
            game.getGameState().addCardToZone(card, zone, card.getOwner());
        else
            game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
    }

    private static PhysicalCard inHand(SwccgGame game, OddsSide side, Kind wanted) {
        for (PhysicalCard card : game.getGameState().getHand(side.getSeat()))
            if (kind(card) == wanted)
                return card;
        return null;
    }

    private static List<PhysicalCard> hand(SwccgGame game, OddsSide side) {
        return new ArrayList<>(game.getGameState().getHand(side.getSeat()));
    }

    private static int force(SwccgGame game, OddsSide side) {
        return game.getGameState().getForcePile(side.getSeat()).size();
    }

    /** The cards of a Reserve Deck, without an insert of the other player in it. */
    private static int reserve(SwccgGame game, OddsSide side) {
        return game.getGameState().getReserveDeckSize(side.getSeat());
    }

    private static OddsCard what(PhysicalCard card) {
        return OddsCard.forBlueprint(card.getBlueprintId(true));
    }

    private static Kind kind(PhysicalCard card) {
        OddsCard what = what(card);
        return what != null ? what.getKind() : null;
    }

    private static String title(PhysicalCard card) {
        return card.getBlueprint().getTitle();
    }

    private static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }
}
