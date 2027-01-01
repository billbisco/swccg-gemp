package com.gempukku.swccgo.logic.timing.processes.senatebattle;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.senatebattle.BattleDestiny;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.EffectOnTable;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.PrintedSenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleOption;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.ShownCard;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.senatebattle.Tactic.When;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The Senate Battle by the printed rules: see {@link PrintedSenateBattleTable}. */
public class PrintedSenateBattleProcess extends SenateBattleProcess {
    private final PrintedSenateBattleTable _printed;
    /** What has been done on this motion that can be done once: "seat objective_fetch". */
    private final Set<String> _done = new HashSet<>();
    /** Who has retrieved Force with Might Of The Republic or Squabbling Delegates, once per game. */
    private final Set<String> _retrieved = new HashSet<>();
    /** The attrition against each side when the damage segment began: what immunity looks at. */
    private final Map<String, Integer> _attrition = new HashMap<>();

    public PrintedSenateBattleProcess(PrintedSenateBattleTable table) {
        super(table);
        _printed = table;
    }

    @Override
    public void process(SwccgGame game) {
        super.process(game);
        if (_table.getNumber() > 0 && _table.getWinner() == null)
            for (Delegation side : _table.getDelegations())
                if (_printed.flips(side))
                    note(game, "flip", side, side.getName() + " flips the Objective: " + _printed.getObjectiveTitle(side) + ".").card(objective(side)).with("flipped", _printed.isFlipped(side));
    }

    private ShownCard objective(Delegation side) {
        return new ShownCard(0, _printed.getObjective(side), _printed.getObjectiveTitle(side), null);
    }

    private boolean once(Delegation side, String what) {
        return !_done.contains(side.getSeat() + " " + what);
    }

    private void done(Delegation side, String what) {
        _done.add(side.getSeat() + " " + what);
    }

    /** The side that proposes the motion is for it: nothing in the printed rules goes by that, so nobody is asked. */
    @Override
    protected void askForPosition(SwccgGame game, Delegation proposer) {
        _done.clear();
        Delegation other = _table.getOther(proposer);
        proposer.setPosition(Position.FOR);
        other.setPosition(Position.AGAINST);
        note(game, "position", proposer, proposer.getName() + " proposes the motion, and will initiate the battle.").with("position", Position.FOR.getId());
        _todo.add(g -> startTurn(g, proposer));
        _todo.add(g -> startTurn(g, other));
        _todo.add(this::rollCall);
    }

    // ---- deploying

    @Override
    protected void addDeployments(SwccgGame game, Delegation side, Choices choices) {
        Set<Politician> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, side))
            addDeployment(game, side, card, null, offered, choices);
        for (EffectOnTable effect : side.getEffects())
            if (effect.getSenator() != null)
                addDeployment(game, side, effect.getSenator(), effect, offered, choices);
    }

    private void addDeployment(SwccgGame game, Delegation side, PhysicalCard card, EffectOnTable from, Set<Politician> offered, Choices choices) {
        Politician politician = politician(card);
        if (politician == null || politician.getDeploy() > force(game, side) || side.barredAsUnique(card) != null || !offered.add(politician))
            return;
        String where = from == null ? "" : " From " + title(from.getCard()) + ".";
        choices.add(new SenateBattleOption("deploy", from == null ? "deploy" : "deploy_back", "Deploy " + politician.getName(), "Politics " + _table.politicsOf(politician) + "." + where,
                use(politician.getDeploy()), shown(card), 0, 0, _table.politicsOf(politician)), g -> {
            payForce(g, side, politician.getDeploy());
            g.getGameState().removeCardsFromZone(List.of(card));
            g.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
            if (from != null)
                from.setSenator(null);
            Senator senator = new Senator(card, politician, false);
            side.join(senator);
            note(g, "deploy", side, politician.getName() + " comes to the Senate for " + side.getName() + ".").card(shown(card)).with("actor", card.getCardId()).with("amount", politician.getDeploy())
                    .with("line", _table.getScript().speaker(_table, "deploy", senator, random(g)));
        });
    }

    // ---- cards in a turn

    @Override
    protected void addTurnCards(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        for (PhysicalCard card : playable(game, side, When.TURN)) {
            Tactic tactic = tactic(card);
            String id = card.getBlueprintId(true);
            switch (tactic) {
                case VOTE_NOW: {
                    int lead = Math.min(4, _table.politics(side) - _table.politics(other));
                    if (lead > 0 && canDraw(game, side))
                        addCard(choices, side, card, "", "Draw destiny: more than 2, and you draw up to " + lead + " card" + GameUtils.s(lead) + ".", null, g -> voteNow(g, side));
                    break;
                }
                case MIGHT: {
                    int senators = 0;
                    for (Senator senator : _table.getLoyal(side))
                        senators += PrintedSenateBattleTable.isSenator(senator.getPolitician()) ? 1 : 0;
                    int amount = Math.min(side.getDamage(), senators);
                    if (amount > 0 && !_retrieved.contains(side.getSeat()))
                        addCard(choices, side, card, "_retrieve", "Once per game: retrieve " + amount + " damage.", null, g -> {
                            _retrieved.add(side.getSeat());
                            retrieve(g, side, amount);
                        });
                    if (!toFetch(game, side).isEmpty())
                        addCard(choices, side, card, "_fetch", "Take a senator into hand from your Reserve Deck; reshuffle.", null, g -> fetchOne(g, side, toFetch(g, side), "Send for a senator"));
                    break;
                }
                case LEADERSHIP:
                    if (_table.hasMajority(side)) {
                        if (canDraw(game, side))
                            addCard(choices, side, card, "_activate", "Activate 1 Force.", null, g -> {
                                activate(g, side, 1);
                                note(g, "activate", side, side.getName() + " activates 1 Force.").with("count", 1);
                            });
                    } else if (_table.hasMajority(other) && !toSend(side).isEmpty())
                        for (Senator target : _table.getForfeitable(other))
                            addCard(choices, side, card, "_send", target.getName() + " goes to their Used Pile, and one of yours to yours.", target, g -> sendBoth(g, side, other, target));
                    break;
                case ACCUSATIONS: {
                    boolean light = id.equals("12_56"), able = false;
                    for (Senator mine : _table.getLoyal(side))
                        able |= light ? _table.politicsOf(mine.getPolitician()) > 0 : PrintedSenateBattleTable.isSenator(mine.getPolitician());
                    for (Senator target : _table.getLoyal(other))
                        if (able && !target.isDiscredited() && (light ? PrintedSenateBattleTable.isSenator(target.getPolitician()) : _table.politicsOf(target.getPolitician()) > 0))
                            addCard(choices, side, card, "", target.getName() + " has politics 0 and no game text this turn.", target, g -> {
                                int politics = _table.politics(target);
                                target.setDiscredited();
                                note(g, "change", side, target.getName() + " has politics 0 and no game text this turn.").with("target", target.getCardId()).with("value", -politics);
                            });
                    break;
                }
                case PAYROLL:
                    for (Senator target : _table.getLoyal(other)) {
                        Senator mine = match(side, target);
                        if (mine != null && _table.politics(target) > 0)
                            addCard(choices, side, card, "", mine.getName() + " gets the politics of " + target.getName() + ", who has 0.", target, g -> {
                                int politics = _table.politics(target);
                                target.setSilenced();
                                mine.addChange(politics);
                                note(g, "change", side, target.getName() + " is on the payroll: politics +" + politics + " for " + mine.getName() + ".").with("actor", mine.getCardId()).with("target", target.getCardId()).with("value", politics);
                            });
                    }
                    break;
                case SECURITY_CONTROL:
                case HOVERCAM:
                    if (side.count(tactic) == 0)
                        addCard(choices, side, card, "", _table.textOf(tactic, id), null, null);
                    break;
                case SUBTRACT:
                case ADD:
                case LEAVING:
                    addCard(choices, side, card, "", _table.textOf(tactic, id), null, null);
                    break;
                case BOARD: {
                    if (!effectsInReserve(game, side, false).isEmpty())
                        addCard(choices, side, card, "", "Take an Effect into hand from your Reserve Deck; reshuffle.", null, g -> fetchOne(g, side, effectsInReserve(g, side, false), "Take an Effect"));
                    break;
                }
                case ALTER:
                    for (EffectOnTable effect : other.getEffects())
                        if (PrintedSenateBattleTable.canBeAltered(effect.getTactic()))
                            addCard(choices, side, card, "", title(effect.getCard()) + " is lost if you draw a destiny of less than " + _table.bestAbility(side) + ".", effect.getCard(), g -> alter(g, side, other, effect));
                    break;
                case GO_BACK:
                    for (Senator senator : side.getFloor())
                        if (!senator.isLeader() && _table.politicsOf(senator.getPolitician()) > 0)
                            addCard(choices, side, card, "", "Take " + senator.getName() + " back into hand.", senator, g -> leaves(g, side, senator, Zone.HAND));
                    break;
                default:
                    break;
            }
        }
    }

    /** One of this side's senators who has an agenda in common with a character of theirs, or null. */
    private Senator match(Delegation side, Senator target) {
        Senator found = null;
        for (Senator senator : _table.getLoyal(side))
            if (!senator.isSilenced() && PrintedSenateBattleTable.isSenator(senator.getPolitician()) && _printed.matches(senator.getPolitician(), target.getPolitician()) && found == null)
                found = senator;
        return found;
    }

    private List<Senator> toSend(Delegation side) {
        List<Senator> senators = _table.getForfeitable(side);
        senators.removeIf(s -> side.getSide() == Side.LIGHT ? _table.politicsOf(s.getPolitician()) == 0 : !PrintedSenateBattleTable.isSenator(s.getPolitician()));
        return senators;
    }

    @Override
    protected void sendBoth(SwccgGame game, Delegation side, Delegation other, Senator target) {
        Choices choices = new Choices();
        for (Senator mine : toSend(side))
            choices.add(new SenateBattleOption("pick", "send", mine.getName(), "Politics " + _table.politics(mine), null, shown(mine.getCard()), 0, mine.getCardId(), _table.politics(mine)), g -> {
                leaves(g, side, mine, Zone.USED_PILE);
                leaves(g, other, target, Zone.USED_PILE);
            });
        if (!choices.isEmpty())
            ask(game, side, "pick", "Which of yours leaves with " + target.getName() + "?", choices);
    }

    private static List<PhysicalCard> toFetch(SwccgGame game, Delegation side) {
        List<PhysicalCard> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(side.getSeat())) {
            Politician politician = politician(card);
            if (politician != null && (PrintedSenateBattleTable.isSenator(politician) || politician.isGuard() || politician == Politician.SEI_TARIA || politician == Politician.MAS_AMEDDA) && seen.add(card.getBlueprintId(true)))
                found.add(card);
        }
        return found;
    }

    private List<PhysicalCard> effectsInReserve(SwccgGame game, Delegation side, boolean political) {
        List<PhysicalCard> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(side.getSeat())) {
            Tactic tactic = tactic(card);
            if (tactic != null && (political ? tactic.getKind() == Tactic.Kind.POLITICAL : _table.stays(tactic)) && seen.add(card.getBlueprintId(true)))
                found.add(card);
        }
        return found;
    }

    /** One of these cards from the Reserve Deck into hand; reshuffle. */
    private void fetchOne(SwccgGame game, Delegation side, List<PhysicalCard> cards, String question) {
        if (cards.isEmpty())
            return;
        // by name, so that nothing is told about the order of the deck
        cards.sort((a, b) -> title(a).compareTo(title(b)));
        Choices choices = new Choices();
        for (PhysicalCard card : cards) {
            Politician politician = politician(card);
            choices.add(new SenateBattleOption("pick", "fetch", politician != null ? politician.getName() : title(card), politician != null ? about(side, politician) : _table.textOf(tactic(card), card.getBlueprintId(true)), null, shown(card), 0, 0,
                    politician != null ? _table.politicsOf(politician) : 0), g -> {
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                side.sees(card);
                reshuffle(g, side);
                note(g, "took", side, side.getName() + " takes a card from the Reserve Deck and reshuffles.").cards(List.of(shown(card))).onlyForSeat();
            });
        }
        ask(game, side, "pick", question, choices);
    }

    @Override
    protected void played(SwccgGame game, PhysicalCard card, Tactic tactic, String action) {
        if (tactic != Tactic.ACCUSATIONS && tactic != Tactic.ALTER && tactic != Tactic.SENSE && !"go_back_destiny".equals(action))
            return;
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.LOST_PILE);
    }

    @Override
    protected boolean isImmuneToSense(String action) {
        return "might_retrieve".equals(action) || "leadership_send".equals(action) || "stay_here".equals(action);
    }

    @Override
    protected boolean canBePlaced(Politician politician) {
        return PrintedSenateBattleTable.isSenator(politician) || politician == Politician.AMIDALA;
    }

    // ---- game texts in a turn

    @Override
    protected void addTurnTexts(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        int force = force(game, side);
        Senator senator = _table.ready(side, Politician.YARUA);
        if (senator != null && force >= 1)
            for (Senator target : _table.getLoyal(other))
                if (PrintedSenateBattleTable.isSenator(target.getPolitician()) && _table.agendasOf(target.getPolitician()).contains(Agenda.WEALTH) && _table.politics(target) > 0)
                    addText(choices, side, senator, target.getName() + " is politics -2 this turn.", 1, target, g -> weaken(g, side, target, 2));
        senator = _table.ready(side, Politician.TENDAU_BENDON);
        if (senator != null && !hand(game, side).isEmpty())
            addText(choices, side, senator, "Place your hand in the Used Pile and draw 4 cards.", 0, null, g -> {
                for (PhysicalCard card : hand(g, side)) {
                    g.getGameState().removeCardsFromZone(List.of(card));
                    put(g, card, Zone.USED_PILE);
                }
                draw(g, side, 4);
            });
        senator = _table.ready(side, Politician.LOTT_DOD);
        if (senator != null && force > 0)
            addText(choices, side, senator, "Take any card of your Force Pile into hand.", 0, null, g -> takeFromForcePile(g, side));
        senator = _table.ready(side, Politician.TIKKES);
        if (senator != null && force > 0)
            addText(choices, side, senator, "Draw the bottom card of your Force Pile into hand.", 0, null, g -> {
                List<PhysicalCard> pile = g.getGameState().getForcePile(side.getSeat());
                PhysicalCard card = pile.get(pile.size() - 1);
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                side.sees(card);
                note(g, "took", side, side.getName() + " draws the bottom card of the Force Pile.").cards(List.of(shown(card))).onlyForSeat();
            });
        senator = _table.ready(side, Politician.YEB_YEB_ADEMTHORN);
        if (senator != null && !game.getGameState().getReserveDeck(other.getSeat()).isEmpty())
            addText(choices, side, senator, "Look at the top card of their Reserve Deck.", 0, null, g -> lookAtTheirs(g, side, other));
        for (Senator guard : _table.getLoyal(side))
            if (guard.getPolitician().isGuard() && !guard.isTextUsed() && !guard.isDiscredited() && force >= 1)
                for (Senator target : _table.getLoyal(side))
                    if (PrintedSenateBattleTable.isSenator(target.getPolitician()) && !target.isSilenced())
                        addText(choices, side, guard, target.getName() + " is politics +2 this turn.", 1, target, g -> {
                            target.addChange(2);
                            note(g, "change", side, target.getName() + " is politics +2.").with("target", target.getCardId()).with("value", 2);
                        });
        Senator valorum = other.find(Politician.VALORUM);
        if (valorum != null && _table.has(other, Politician.VALORUM) && !valorum.isSilenced())
            for (int x = 1; x <= Math.min(force, _table.politics(valorum)); x++) {
                int amount = x;
                choices.add(new SenateBattleOption("text", "valorum", "Weaken Chancellor Valorum by " + amount, "He is politics -" + amount + " this turn.", use(amount), shown(valorum.getCard()), 0, valorum.getCardId(), amount), g -> {
                    payForce(g, side, amount);
                    note(g, "text", side, side.getName() + " plays on Valorum's weakness.").with("target", valorum.getCardId());
                    weaken(g, side, valorum, amount);
                });
            }
        addObjectiveTexts(game, side, other, choices);
        for (EffectOnTable effect : side.getEffects())
            addEffectText(game, side, other, effect, choices);
    }

    @Override
    protected void lookAtTheirs(SwccgGame game, Delegation side, Delegation other) {
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(other.getSeat());
        if (card == null)
            return;
        side.sees(card);
        note(game, "look", side, side.getName() + " looks at the top card of their Reserve Deck.").cards(List.of(shown(card))).onlyForSeat();
        Choices choices = new Choices();
        choices.add(new SenateBattleOption("pick", "lose", "Make it lost", "You lose 1 Force: 1 damage to you.", null, shown(card), 0, 0, Math.round(destinyNumber(card))), g -> {
            lose(g, side, 1);
            g.getGameState().removeCardsFromZone(List.of(card));
            put(g, card, Zone.LOST_PILE);
            note(g, "note", side, title(card) + " is lost.").card(shown(card));
        });
        choices.add(new SenateBattleOption("pass", "leave", "Leave it", null, null, shown(card), 0, 0, Math.round(destinyNumber(card))), g -> {
        });
        ask(game, side, "pick", "Their next card is " + title(card) + ", destiny " + number(destinyNumber(card)), choices);
    }

    private void lose(SwccgGame game, Delegation side, int amount) {
        side.addDamage(amount);
        note(game, "damage", side, side.getName() + " loses " + amount + " Force: " + amount + " damage.").with("amount", amount);
    }

    private void addObjective(Choices choices, Delegation side, String action, String label, String detail, int cost, Step effect) {
        choices.add(new SenateBattleOption("text", "objective_" + action, label, detail, use(cost), objective(side), 0, 0, null), g -> {
            payForce(g, side, cost);
            note(g, "text", side, _printed.getObjectiveTitle(side) + ": " + detail);
            effect.take(g);
        });
    }

    private void addObjectiveTexts(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        if (!_printed.isFlipped(side))
            return;
        int force = force(game, side);
        if (once(side, "random") && force >= 3 && !hand(game, other).isEmpty())
            addObjective(choices, side, "random", "Attack their hand", "Two random cards of their hand go to their Used Pile.", 3, g -> {
                done(side, "random");
                List<ShownCard> gone = new ArrayList<>();
                for (int i = 0; i < 2 && !hand(g, other).isEmpty(); i++) {
                    PhysicalCard card = hand(g, other).get(random(g).nextInt(hand(g, other).size()));
                    g.getGameState().removeCardsFromZone(List.of(card));
                    put(g, card, Zone.USED_PILE);
                    gone.add(shown(card));
                }
                note(g, "took", other, other.getName() + " loses " + gone.size() + " card" + GameUtils.s(gone.size()) + " from hand to the Used Pile.").cards(gone).onlyForSeat();
            });
        if (once(side, "fetch") && !effectsInReserve(game, side, true).isEmpty())
            addObjective(choices, side, "fetch", "Take a Political Effect", "From your Reserve Deck into hand; reshuffle.", 0, g -> {
                done(side, "fetch");
                fetchOne(g, side, effectsInReserve(g, side, true), "Take a Political Effect");
            });
        List<EffectOnTable> used = new ArrayList<>();
        for (EffectOnTable effect : side.getEffects())
            if (effect.getSenator() != null)
                used.add(effect);
        if (!used.isEmpty() && force >= 2)
            addObjective(choices, side, "clear", "Clear your Political Effects", "The senators on them go to your Used Pile, and they can be used again.", 2, g -> {
                for (EffectOnTable effect : used)
                    if (effect.getSenator() != null) {
                        g.getGameState().removeCardsFromZone(List.of(effect.getSenator()));
                        put(g, effect.getSenator(), Zone.USED_PILE);
                        effect.setSenator(null);
                    }
            });
    }

    /** What a Political Effect does once in a turn while the right agenda is on it. */
    private void addEffectText(SwccgGame game, Delegation side, Delegation other, EffectOnTable effect, Choices choices) {
        if (effect.getSenator() == null)
            return;
        Set<Agenda> agendas = _table.agendasOf(politician(effect.getSenator()));
        String id = effect.getCard().getBlueprintId(true);
        if (!once(side, id))
            return;
        if (id.equals("12_40") && agendas.contains(Agenda.ORDER)) {
            for (Delegation whose : List.of(side, other))
                if (game.getGameState().getReserveDeckSize(whose.getSeat()) >= 2)
                    addEffect(choices, side, effect, whose == side ? "_mine" : "_theirs", "Look at the top 2 cards of " + (whose == side ? "your" : "their") + " Reserve Deck; replace in any order.", g -> arrange(g, side, whose));
        } else if (id.equals("12_127") && agendas.contains(Agenda.TAXATION)) {
            if (canDraw(game, side))
                addEffect(choices, side, effect, "", "Activate 1 Force; they must use 1 Force.", g -> {
                    activate(g, side, 1);
                    payForce(g, other, 1);
                });
        } else if (id.equals("12_48") && agendas.contains(Agenda.TAXATION) && !hand(game, side).isEmpty())
            addEffect(choices, side, effect, "", "Place a card from hand on your Used Pile; they must use 1 Force or lose 1 Force.", g -> {
                Choices cards = new Choices();
                for (PhysicalCard card : hand(g, side))
                    cards.add(new SenateBattleOption("pick", "place", title(card), null, null, shown(card), 0, 0, null), h -> {
                        h.getGameState().removeCardsFromZone(List.of(card));
                        put(h, card, Zone.USED_PILE);
                        askToUseOrLose(h, other, 1, title(effect.getCard()), null, null);
                    });
                ask(g, side, "pick", "Which card goes to your Used Pile?", cards);
            });
    }

    private void addEffect(Choices choices, Delegation side, EffectOnTable effect, String use, String detail, Step step) {
        String id = effect.getCard().getBlueprintId(true);
        choices.add(new SenateBattleOption("text", "effect_" + id + use, title(effect.getCard()), detail, null, shown(effect.getCard()), 0, 0, null), g -> {
            done(side, id);
            note(g, "text", side, title(effect.getCard()) + ": " + detail);
            step.take(g);
        });
    }

    private void arrange(SwccgGame game, Delegation side, Delegation whose) {
        List<PhysicalCard> top = new ArrayList<>(game.getGameState().getReserveDeck(whose.getSeat()).subList(0, 2));
        for (PhysicalCard card : top)
            side.sees(card);
        Choices choices = new Choices();
        for (int i = 0; i < 2; i++) {
            PhysicalCard first = top.get(i), second = top.get(1 - i);
            choices.add(new SenateBattleOption("pick", whose == side ? "top_mine" : "top_theirs", title(first) + " first", "Destiny " + number(destinyNumber(first)) + ", then " + number(destinyNumber(second)) + ".", null, shown(first), 0, 0, Math.round(destinyNumber(first))), g -> {
                g.getGameState().removeCardsFromZone(top);
                put(g, second, Zone.RESERVE_DECK);
                put(g, first, Zone.RESERVE_DECK);
            });
        }
        ask(game, side, "pick", "Which of the two comes first?", choices);
    }

    /** They must use Force or lose as much; when a battle destiny is at stake they may also refuse. */
    private void askToUseOrLose(SwccgGame game, Delegation other, int amount, String who, BattleDestiny drawn, Step refuse) {
        Choices choices = new Choices();
        if (force(game, other) >= amount)
            choices.add(new SenateBattleOption("pick", "pay", "Use " + amount + " Force", null, use(amount), drawn == null ? null : shown(drawn.getCard()), 0, 0, drawn == null ? 0 : drawn.getValue()), g -> {
                payForce(g, other, amount);
                note(g, "note", other, other.getName() + " uses " + amount + " Force.");
            });
        choices.add(new SenateBattleOption("pick", "lose_force", "Lose " + amount + " Force", amount + " damage.", null, drawn == null ? null : shown(drawn.getCard()), 0, 0, drawn == null ? 0 : drawn.getValue()), g -> lose(g, other, amount));
        if (refuse != null)
            choices.add(SenateBattleOption.of("pass", "refuse", "Refuse", "Your battle destiny is 0."), refuse);
        ask(game, other, "response", who + ": use or lose " + amount + " Force" + (drawn == null ? "" : ", or your battle destiny of " + drawn.getValue() + " is 0"), choices);
    }

    // ---- the battle

    /** The side that proposes the motion initiates the battle. */
    @Override
    protected void battleBegins(SwccgGame game) {
        Delegation side = _table.getProposer();
        Senator rune = side.find(Politician.RUNE_HAAKO);
        if (rune != null && _table.has(side, Politician.RUNE_HAAKO) && side.getDamage() > 0) {
            note(game, "text", side, "Rune Haako: retrieve 1 Force.").with("actor", rune.getCardId());
            retrieve(game, side, 1);
        }
    }

    @Override
    protected void addBattleCards(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        for (PhysicalCard card : playable(game, side, When.BATTLE)) {
            Tactic tactic = tactic(card);
            if (tactic == Tactic.GO_BACK && !_table.isLimited(side)) {
                for (Senator senator : _table.getLoyal(side))
                    if (_table.politicsOf(senator.getPolitician()) > 0 && !PrintedSenateBattleTable.isLeaderOfWar(senator.getPolitician()))
                        addCard(choices, side, card, "_destiny", senator.getName() + " is politics 0, and you draw one more battle destiny.", senator, g -> {
                            senator.setSilenced();
                            addDestinyDraw(g, side);
                        });
            } else if (tactic == Tactic.STAY_HERE)
                for (Senator senator : _table.getLoyal(side)) {
                    Set<Agenda> agendas = _table.agendasOf(senator.getPolitician());
                    if ((agendas.contains(Agenda.PEACE) || agendas.contains(Agenda.ORDER)) && !senator.isSilenced())
                        addCard(choices, side, card, "", "Draw destiny X: " + senator.getName() + " is politics +X and immune to attrition < X.", senator, g -> {
                            PhysicalCard destiny = drawDestiny(g, side);
                            int x = Math.round(destinyNumber(destiny));
                            senator.addChange(x);
                            senator.setImmunity(x);
                            note(g, "change", side, senator.getName() + " is politics +" + x + " and immune to attrition < " + x + ".").card(shown(destiny)).with("target", senator.getCardId()).with("value", x);
                        });
                }
        }
        Senator rune = _table.ready(side, Politician.RUNE_HAAKO);
        if (rune != null && _table.battleDestinies(other) > 0)
            addText(choices, side, rune, "Choose a number: if their next battle destiny is that number, it is 0.", 0, null, g -> askForNumber(g, side, other));
    }

    @Override
    protected void drawn(BattleDestiny drawn) {
        PhysicalCard card = drawn.getCard();
        Politician politician = card == null ? null : politician(card);
        Delegation side = drawn.getSide();
        if (politician == null || drawn.isCanceled() || !_printed.isFlipped(side))
            return;
        boolean light = side.getSide() == Side.LIGHT, senator = PrintedSenateBattleTable.isSenator(politician);
        boolean more = _table.agendasOf(politician).contains(light ? Agenda.ORDER : Agenda.AMBITION) && (light || senator);
        if (more || senator)
            drawn.change(_printed.getObjectiveTitle(side), more ? 3 : 2);
    }

    @Override
    protected void addOwnDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, Choices choices) {
        Choices more = new Choices();
        addPoliticalEffect(game, side, Tactic.ADD, "Add 3 to your battle destiny.", 0, more, g -> changeDestiny(g, side, drawn, title(side, Tactic.ADD), 3));
        Senator taa = _table.ready(side, Politician.ORN_FREE_TAA);
        if (taa != null)
            addText(more, side, taa, "Take the card into hand. It still counts.", 0, null, g -> {
                g.getGameState().removeCardsFromZone(List.of(drawn.getCard()));
                put(g, drawn.getCard(), Zone.HAND);
                note(g, "took", side, "Orn Free Taa pockets " + title(drawn.getCard()) + ".").cards(List.of(shown(drawn.getCard())));
            });
        for (int i = 0; i < more.options.size(); i++)
            choices.add(more.options.get(i), thenAskAgain(more.steps.get(i)));
    }

    @Override
    protected void addTheirDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, Choices choices) {
        if (drawn.getValue() == 0)
            return;
        Choices more = new Choices();
        addPoliticalEffect(game, side, Tactic.SUBTRACT, "Subtract 3 from their battle destiny.", 0, more, g -> changeDestiny(g, side, drawn, title(side, Tactic.SUBTRACT), -3));
        Senator senator = _table.ready(side, Politician.PALPATINE);
        if (senator != null && force(game, side) >= 1)
            addText(more, side, senator, "Add their " + drawn.getValue() + " to your total.", 1, null, g -> {
                side.addBonus(drawn.getValue());
                note(g, "change", side, side.getName() + " adds " + drawn.getValue() + " to the total.").with("value", drawn.getValue());
            });
        senator = _table.ready(side, Politician.LIANA_MERIAN);
        if (senator != null && _table.getProposer() != side)
            addText(more, side, senator, "They must use or lose 2 Force, or their battle destiny is 0.", 0, null,
                    g -> askToUseOrLose(g, drawn.getSide(), 2, "Liana Merian", drawn, h -> cancelDestiny(h, side, drawn, "Liana Merian")));
        for (int i = 0; i < more.options.size(); i++)
            choices.add(more.options.get(i), thenAskAgain(more.steps.get(i)));
    }

    @Override
    protected void totals(SwccgGame game) {
        super.totals(game);
        for (Delegation side : _table.getDelegations())
            _attrition.put(side.getSeat(), side.getAttrition());
    }

    @Override
    protected boolean paysAttrition(Delegation side, Senator senator) {
        return _printed.immunity(senator) <= _attrition.getOrDefault(side.getSeat(), 0);
    }

    @Override
    protected void addLeaving(SwccgGame game, Delegation side, int damage, Choices choices) {
        EffectOnTable leaving = null;
        for (EffectOnTable effect : side.getEffects())
            if (effect.getTactic() == Tactic.LEAVING)
                leaving = effect;
        if (leaving == null || damage == 0 || _table.getProposer() == side)
            return;
        EffectOnTable effect = leaving;
        choices.add(new SenateBattleOption("card", "leaving", title(effect.getCard()), "Place it out of play: the " + damage + " battle damage that is left is canceled.", null, shown(effect.getCard()), 0, 0, null), g -> {
            side.removeEffect(effect);
            g.getGameState().removeCardsFromZone(List.of(effect.getCard()));
            g.getGameState().addCardToZone(effect.getCard(), Zone.OUT_OF_PLAY, side.getSeat());
            int canceled = side.getBattleDamage();
            side.setBattleDamage(0);
            note(g, "note", side, side.getName() + " leaves: " + canceled + " battle damage is canceled.").with("value", canceled);
        });
    }
}
