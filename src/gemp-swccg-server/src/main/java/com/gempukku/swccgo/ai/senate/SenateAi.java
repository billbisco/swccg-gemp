package com.gempukku.swccgo.ai.senate;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.senate.Delegate;
import com.gempukku.swccgo.logic.senate.Delegation;
import com.gempukku.swccgo.logic.senate.HouseRule;
import com.gempukku.swccgo.logic.senate.Law;
import com.gempukku.swccgo.logic.senate.LeaderAbility;
import com.gempukku.swccgo.logic.senate.Motion;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.SenateOption;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senate.Tactic;
import com.gempukku.swccgo.logic.senate.Tactic.When;
import com.gempukku.swccgo.logic.senate.Tone;
import com.gempukku.swccgo.logic.timing.processes.senate.SenateGameProcess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The computer's side of a Senate debate.
 *
 * <p>It knows what a player in its seat could know: the floor, the votes, the rancor, its own hand and deck. For each
 * choice it looks at how likely it is to have the motion go its way afterwards: the votes there are, those both sides can
 * still win, and the room left before an uproar. A destiny it has not seen is as likely as the numbers in its deck.</p>
 */
public class SenateAi implements SwccgAiController {
    /** How often it finds the comeback that fits, out of 100. */
    private static final int WIT = 55;
    /** What a card or a Force kept for later is worth, as a chance to win a motion. */
    private static final double CARD = 0.035;
    private static final double FORCE = 0.02;

    private final Random _random;
    private SwccgGame _game;
    /** The question being answered. */
    private String _question;

    public SenateAi() {
        this(new Random());
    }

    public SenateAi(Random random) {
        _random = random;
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        SenateTable table = _game != null ? _game.getSenateTable() : null;
        List<SenateOption> options = table != null ? table.getOptions(playerId) : null;
        Delegation me = table != null ? table.getDelegation(playerId) : null;
        if (options == null || options.isEmpty() || me == null)
            return "0";
        String ask = table.getAsk(playerId);
        _question = decision.getText();
        boolean witty = _random.nextInt(100) < WIT;
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            double worth = "comeback".equals(ask) ? comeback(table, me, options.get(i), witty) : worth(table, me, table.getOther(me), options.get(i), ask);
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    private double comeback(SenateTable table, Delegation me, SenateOption option, boolean witty) {
        if ("card".equals(option.kind()))
            return 2; // whoever has it uses it
        return (witty ? option.value() : 1 - option.value()) + _random.nextDouble() / 10;
    }

    private double worth(SenateTable table, Delegation me, Delegation other, SenateOption option, String ask) {
        String action = option.action();
        switch (ask) {
            case "propose":
                return motion(me, Motion.values()[option.value()]);
            case "speech":
                return answer(table, me, other, option);
            case "drawn":
                return drawn(table, me, option);
            case "cancel":
                return "sense".equals(action) ? 1 : 0;
            case "pick":
                return pick(table, me, other, option);
            default:
                break;
        }
        double now = chance(table, me, other, 0, 0, 0, 0);
        switch (action) {
            case "yield":
                // whoever leads will gladly yield too
                return table.getYields() == 1 || me.getVotes() < other.getVotes() ? rollCall(table, me, other, 0) : now - 0.01;
            case "case": {
                Delegate speaker = me.getDelegate(option.actor());
                return chance(table, me, other, option.value(), table.caseRancor(me, speaker), option.value(), 0);
            }
            case "thunder":
                return thunder(table, me, other, option);
            case "accuse":
                return accuse(table, me, other, option);
            case "join":
                return now + join(table, me, option);
            case "draw":
                return now + (hand(me).size() < 5 && force(me) >= 2 ? 0.015 : -0.05);
            case "stir":
                return chance(table, me, other, 0, 2, 0, 0) - 0.02;
            case "soothe":
                return chance(table, me, other, 0, -2, 0, 0) - 0.02;
            case "buy1":
            case "buy2":
            case "buy3": {
                int force = action.charAt(3) - '0';
                return chance(table, me, other, 2 * force, 0, 0, 0) - force * 1.6 * FORCE;
            }
            default:
                break;
        }
        Tactic tactic = option.card() != null ? Tactic.forBlueprint(option.card().blueprintId()) : null;
        return tactic == null ? now - 1 : inTurn(table, me, other, tactic, now) - CARD - tactic.getForce() * FORCE;
    }

    // ---- what a motion will come to

    /**
     * The chance that the motion goes my way.
     * @param votes  votes I get now
     * @param rancor what the rancor rises by now
     * @param spent  what my side can't say any more afterwards
     * @param lost   what the other side can't say any more afterwards
     */
    private double chance(SenateTable table, Delegation me, Delegation other, double votes, int rancor, double spent, double lost) {
        int room = table.getPatience() - Math.max(0, table.getRancor() + rancor);
        double mine = Math.max(0, potential(table, me, room) - spent), theirs = Math.max(0, potential(table, other, room) - lost);
        double lead = me.getVotes() + votes - other.getVotes() + 0.8 * (mine - theirs) + table.rollCallBonus(me) - table.rollCallBonus(other);
        // the one who has to catch up in a boiling chamber is in trouble
        if (room <= 4)
            lead += Math.signum(me.getVotes() + votes - other.getVotes()) * (5 - room) * 0.5;
        return 1 / (1 + Math.exp(-lead / 3.2));
    }

    /** What the delegates who have not spoken can still win. */
    private double potential(SenateTable table, Delegation side, int room) {
        List<Integer> values = new ArrayList<>();
        for (Delegate delegate : side.getFloor())
            if (delegate.canSpeak())
                values.add(table.speechValue(side, delegate, Tone.CASE));
        values.sort(Collections.reverseOrder());
        double sum = 0;
        for (int i = 0; i < values.size() && i < room - 1; i++)
            sum += values.get(i);
        return sum;
    }

    /** The vote is called now. */
    private double rollCall(SenateTable table, Delegation me, Delegation other, int votes) {
        double lead = me.getVotes() + votes - other.getVotes() + table.rollCallBonus(me) - table.rollCallBonus(other);
        boolean tie = table.getProposer().has(LeaderAbility.CHAIR) ? table.getProposer() == me : table.getProposer() != me;
        double win = 0;
        double[] mine = destinies(me, 0), theirs = destinies(other, 0);
        for (int i = 0; i < mine.length; i++)
            for (int j = 0; j < theirs.length; j++) {
                double difference = lead + i - j;
                win += mine[i] * theirs[j] * (difference > 0 || (difference == 0 && tie) ? 1 : 0);
            }
        return win;
    }

    private double thunder(SenateTable table, Delegation me, Delegation other, SenateOption option) {
        Delegate speaker = me.getDelegate(option.actor());
        double spent = table.speechValue(me, speaker, Tone.CASE), sum = 0;
        double[] destinies = destinies(me, 0);
        double saved = canSave(me) ? 0.55 : me.has(LeaderAbility.DEFLECT) && !me.hasDeflected() ? 0.3 : 0;
        for (int destiny = 0; destiny < destinies.length; destiny++) {
            int rancor = destiny + me.getNextRancor();
            boolean uproar = table.getRancor() + rancor >= table.getPatience();
            sum += destinies[destiny] * (uproar ? saved : chance(table, me, other, option.value() + destiny, rancor, spent, 0));
        }
        return sum;
    }

    private boolean canSave(Delegation me) {
        for (PhysicalCard card : hand(me)) {
            Tactic tactic = Tactic.forBlueprint(card.getBlueprintId(true));
            if (tactic != null && tactic.isFor(When.DRAWN) && tactic.getForce() <= force(me))
                return true;
        }
        return me.count(Law.APPEAL) > 0 && !me.isAppealUsed();
    }

    private double accuse(SenateTable table, Delegation me, Delegation other, SenateOption option) {
        Delegate speaker = me.getDelegate(option.actor()), accused = other.getDelegate(option.target());
        double spent = table.speechValue(me, speaker, Tone.CASE);
        double lost = accused.canSpeak() ? table.speechValue(other, accused, Tone.CASE) : 0;
        int shame = Math.min(SenateTable.SHAME, other.getVotes());
        int rancor = SenateTable.ACCUSATION_RANCOR + me.getNextRancor();
        double[] destinies = destinies(me, 0);
        double sum = 0;
        for (boolean good : new boolean[]{true, false})
            for (int destiny = 0; destiny < destinies.length; destiny++) {
                boolean shamed = destiny > option.value() + (good ? SenateTable.COMEBACK : 0);
                sum += 0.5 * destinies[destiny] * (shamed ? chance(table, me, other, shame + SenateTable.SHAME, rancor, spent, lost) : chance(table, me, other, good ? -SenateTable.LAUGHS : 0, rancor, spent, 0));
            }
        return sum;
    }

    /** A delegate on the floor speaks on this motion and on all that follow; seats are few. */
    private double join(SenateTable table, Delegation me, SenateOption option) {
        Politician politician = Politician.forBlueprint(option.card().blueprintId());
        double value = politician.getPolitics() + (table.getMotion() != null && politician.getAgendas().contains(table.getMotion().getAgenda()) ? SenateTable.AGENDA_BONUS : 0);
        return 0.12 + 0.03 * value - 0.6 * FORCE * table.costToJoin(me, politician);
    }

    // ---- cards

    private double inTurn(SenateTable table, Delegation me, Delegation other, Tactic tactic, double now) {
        int room = table.getPatience() - table.getRancor();
        boolean ahead = me.getVotes() >= other.getVotes();
        int unspoken = 0;
        for (Delegate delegate : me.getFloor())
            if (delegate.canSpeak())
                unspoken++;
        switch (tactic) {
            case STAY_HERE_WHERE_ITS_SAFE:
                // kept for an uproar, unless there is no room to speak
                return !ahead && room <= 3 && unspoken > 0 ? now + 0.25 : now - 0.05;
            case CONTROL_LIGHT:
            case CONTROL_DARK:
                return chance(table, me, other, 0, -2, 0, 0) + (!ahead && room <= 4 ? 0.12 : 0);
            case KI_ADI_MUNDI:
                return chance(table, me, other, 0, -Math.min(4, table.getRancor()), 0, 0) + (!ahead && room <= 4 && table.getRancor() >= 4 ? 0.2 : 0);
            case CORUSCANT_GUARD_LIGHT:
            case CORUSCANT_GUARD_DARK:
                return support(table, me, other, 2, now);
            case SPEAK_WITH_THE_JEDI_COUNCIL:
                return support(table, me, other, 3, now);
            case WIPE_THEM_OUT:
                return support(table, me, other, 4, now) - 0.02;
            case NO_CIVILITY_ONLY_POLITICS:
                return table.getRancor() >= 6 ? support(table, me, other, table.getRancor() / 3, now) : now;
            case IVE_DECIDED_TO_GO_BACK:
            case SQUABBLING_DELEGATES: {
                double most = 0;
                for (Delegate delegate : me.getFloor())
                    if (!delegate.canSpeak())
                        most = Math.max(most, table.speechValue(me, delegate, Tone.CASE));
                return room > 2 ? chance(table, me, other, 0, 0, -most, 0) - (unspoken > 1 ? 0.1 : 0) : now;
            }
            case MIGHT_OF_THE_REPUBLIC:
            case NEIMOIDIAN_ADVISOR:
                return now + (me.getFloor().size() < SenateTable.SEATS && force(me) >= 2 && !holdsPolitician(me) ? 0.12 : -0.05);
            case NEW_LEADERSHIP_IS_NEEDED:
            case THE_POINT_IS_CONCEDED: {
                double mine = 99, theirs = 0;
                for (Delegate delegate : me.getFloor())
                    if (!delegate.isLeader())
                        mine = Math.min(mine, delegate.canSpeak() ? table.speechValue(me, delegate, Tone.CASE) : 0.5);
                for (Delegate delegate : other.getFloor())
                    if (!delegate.isLeader())
                        theirs = Math.max(theirs, delegate.canSpeak() ? table.speechValue(other, delegate, Tone.CASE) : 0.5);
                return chance(table, me, other, 0, 0, mine, theirs);
            }
            case VOTE_NOW_LIGHT:
            case VOTE_NOW_DARK:
                return rollCall(table, me, other, 0) + (rollCall(table, me, other, 0) > 0.75 ? 0.08 : -0.1);
            case ALTER_LIGHT:
            case ALTER_DARK:
                return now + 0.1;
            case WE_WISH_TO_BOARD_AT_ONCE:
            case WE_MUST_ACCELERATE_OUR_PLANS:
                return now + (hand(me).size() <= 5 ? 0.075 : 0);
            case SENATE_HOVERCAM_LIGHT:
            case SENATE_HOVERCAM_DARK:
                return chance(table, me, other, 0.8 * unspoken, 0, 0, 0);
            case A_TRAGEDY_HAS_OCCURRED:
                return chance(table, me, other, 3, 2, 0, 0);
            case MACE_WINDU:
                return now + (room > 6 ? 0.1 : 0) + (other.has(LeaderAbility.CHAIR) ? -0.1 : 0);
            case THE_PHANTOM_MENACE:
                return chance(table, me, other, 0, 3, 0, 0);
            case NUTE_GUNRAY:
                return now + (room <= 7 && ahead ? 0.13 : 0.02);
            case DARTH_SIDIOUS:
                return chance(table, me, other, table.getRancor() / 2, 0, 0, 0) - (table.getRancor() < 7 ? 0.1 : 0);
            case ON_THE_PAYROLL: {
                double most = 0, theirs = 0;
                for (Delegate delegate : other.getFloor())
                    if (!delegate.isLeader() && delegate.canSpeak() && table.politics(other, delegate) >= most) {
                        most = table.politics(other, delegate);
                        theirs = table.speechValue(other, delegate, Tone.CASE);
                    }
                return chance(table, me, other, most, 0, 0, theirs);
            }
            case KEDER_THE_BLACK: {
                double least = 9;
                for (Delegate delegate : other.getFloor())
                    if (!delegate.isLeader())
                        least = Math.min(least, table.politics(other, delegate));
                double hits = 0;
                double[] destinies = destinies(me, 0);
                for (int i = 0; i < destinies.length; i++)
                    hits += i > least ? destinies[i] : 0;
                return now + 0.25 * hits;
            }
            default:
                return now;
        }
    }

    /** Something added to the next speech: best when that speech comes now. */
    private double support(SenateTable table, Delegation me, Delegation other, int bonus, double now) {
        for (Delegate delegate : me.getFloor())
            if (delegate.canSpeak() && table.caseRancor(me, delegate) < table.getPatience() - table.getRancor())
                return me.getNextBonus() > 2 ? now : chance(table, me, other, bonus, 0, 0, 0);
        return now;
    }

    private double answer(SenateTable table, Delegation me, Delegation other, SenateOption option) {
        Delegate speaker = null;
        for (Delegate delegate : other.getFloor())
            if (delegate.hasSpoken() && !delegate.isShamed())
                speaker = delegate;
        int politics = speaker == null ? 3 : table.politics(other, speaker) + (table.isOnTopic(speaker) ? SenateTable.AGENDA_BONUS : 0);
        int room = table.getPatience() - table.getRancor();
        switch (option.action()) {
            case "object":
                return 0.5;
            case "baseless_accusations":
            case "little_real_power":
                return politics >= 4 ? 0.4 : -0.1;
            case "are_you_brain_dead":
            case "kill_them_immediately":
                return room > 5 || me.getVotes() > other.getVotes() ? 0.2 : -0.1;
            default:
                return 0;
        }
    }

    private double drawn(SenateTable table, Delegation me, SenateOption option) {
        // "You draw 5: an uproar!"
        boolean uproar = _question.endsWith("!");
        int destiny = Integer.parseInt(_question.replaceAll("\\D", ""));
        switch (option.action()) {
            case "drop":
                return uproar ? 3 : table.getRancor() + destiny >= table.getPatience() - 3 && destiny >= 4 ? 0.1 : -0.1;
            case "stay_here_where_its_safe":
                return uproar ? 2 : -1;
            case "appeal":
                return uproar ? 2.5 : destiny <= 2 ? 0.1 : -0.1;
            case "mindful_of_the_future":
            case "masterful_move":
                return uproar ? 1.5 : -0.1;
            default:
                return 0;
        }
    }

    private double pick(SenateTable table, Delegation me, Delegation other, SenateOption option) {
        double value = option.value() != null ? option.value() : 0;
        switch (option.action()) {
            case "pay":
                return 0.5;
            case "fetch": {
                Politician politician = Politician.forBlueprint(option.card().blueprintId());
                return value + (table.getMotion() != null && politician.getAgendas().contains(table.getMotion().getAgenda()) ? 2 : 0) - (politician.getCost() > force(me) ? 3 : 0);
            }
            case "pick":
                break;
            default:
                return 0;
        }
        Delegate mine = me.getDelegate(option.target()), theirs = other.getDelegate(option.target());
        if (mine != null)
            return mine.canSpeak() ? -value - 5 : SenateGameProcess.SPEAKS_AGAIN.equals(_question) ? value : -value;
        if (theirs != null)
            return value + (theirs.canSpeak() ? 3 : 0);
        // one of two destinies: the higher one there is room for
        int room = table.getPatience() - table.getRancor() - me.getNextRancor();
        return value >= room ? -value : value > room - 2 && me.getVotes() + value < other.getVotes() ? value / 2 : value;
    }

    private double motion(Delegation me, Motion motion) {
        double worth = 0;
        Agenda agenda = motion.getAgenda();
        for (Delegate delegate : me.getFloor())
            worth += delegate.getPolitician().getAgendas().contains(agenda) ? 2 : 0;
        for (PhysicalCard card : hand(me)) {
            Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
            worth += politician != null && politician.getAgendas().contains(agenda) ? 0.8 : 0;
        }
        worth += motion.getLaw() == Law.FUNDS || motion.getLaw() == Law.TAX || motion.getLaw() == Law.STAFF ? 0.8 : motion.getLaw() == Law.MORALE || motion.getLaw() == Law.WHIPS ? 0.6 : 0.2;
        if (motion.getRule() == HouseRule.LULLED && me.has(LeaderAbility.CHAIR))
            worth += 0.5;
        return worth + _random.nextDouble();
    }

    // ---- what it knows

    /** How likely each destiny is for the card this deep in a Reserve Deck: certain when it is known to this player. */
    private double[] destinies(Delegation side, int deep) {
        List<PhysicalCard> reserve = _game.getGameState().getReserveDeck(side.getSeat());
        double[] chances = new double[9];
        if (deep >= reserve.size()) {
            chances[4] = 1;
            return chances;
        }
        boolean mine = _game.getSenateTable().getOptions(side.getSeat()) != null;
        PhysicalCard next = reserve.get(deep);
        if (mine && side.knows(next)) {
            chances[clamp(next)] = 1;
            return chances;
        }
        List<PhysicalCard> cards = new ArrayList<>(reserve);
        cards.addAll(_game.getGameState().getForcePile(side.getSeat()));
        if (mine)
            cards.removeIf(side::knows);
        for (PhysicalCard card : cards)
            chances[clamp(card)] += 1.0 / cards.size();
        return chances;
    }

    private static int clamp(PhysicalCard card) {
        return Math.max(0, Math.min(8, Math.round(SenateGameProcess.destinyNumber(card))));
    }

    private boolean holdsPolitician(Delegation me) {
        for (PhysicalCard card : hand(me))
            if (Politician.forBlueprint(card.getBlueprintId(true)) != null)
                return true;
        return false;
    }

    private List<PhysicalCard> hand(Delegation side) {
        return _game.getGameState().getHand(side.getSeat());
    }

    private int force(Delegation side) {
        return _game.getGameState().getForcePile(side.getSeat()).size();
    }
}
