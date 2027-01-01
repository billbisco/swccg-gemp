package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A Senate Battle by the printed rules: the cards do what is printed on them, as far as that means anything at the Galactic
 * Senate, and both sides have their Objective on table. Lobbying is the only rule that is on no card. There is no help for the
 * side behind, no limit of senators or of battle damage, no twist and no conscience; the motion is only what they fight about.
 *
 * <p>A motion is a turn. Both sides deploy and play their cards, then the side that proposes the motion initiates the battle.</p>
 */
public class PrintedSenateBattleTable extends SenateBattleTable {
    /** What each Objective adds to the politics of Rebel and Imperial leaders of ability less than 4; both are on table. */
    public static final int OBJECTIVE_BONUS = 2;
    private static final Set<Politician> LEADERS = EnumSet.of(Politician.LEIA, Politician.MON_MOTHMA, Politician.TARKIN, Politician.MOTTI);
    /** Who has politics but is no senator, and who is no senator at all. */
    private static final Set<Politician> NO_SENATORS = EnumSet.of(Politician.AMIDALA, Politician.VALORUM, Politician.MAS_AMEDDA, Politician.SEI_TARIA, Politician.SIO_BIBBLE,
            Politician.RUNE_HAAKO, Politician.TARKIN, Politician.MOTTI, Politician.GUARD_LIGHT, Politician.GUARD_DARK);
    private static final Set<Politician> MAJORITY = EnumSet.of(Politician.PALPATINE, Politician.TENDAU_BENDON, Politician.LIANA_MERIAN, Politician.LOTT_DOD,
            Politician.ORN_FREE_TAA, Politician.TOONBUCK_TOORA, Politician.EDCEL_BAR_GANE, Politician.YEB_YEB_ADEMTHORN);
    private static final String NOTHING = "Nothing else on this card works at the Senate alone.";

    private final Map<String, Boolean> _flipped = new ConcurrentHashMap<>();

    public PrintedSenateBattleTable(Delegation first, Delegation second, int target, List<Motion> motions, SenateBattleScript script) {
        super(first, second, target, plain(motions), script);
    }

    /** The same motions without their twists. */
    private static List<Motion> plain(List<Motion> motions) {
        List<Motion> plain = new ArrayList<>();
        for (Motion motion : motions)
            plain.add(new Motion(motion.getId(), motion.getBlueprintId(), motion.getTitle(), motion.getIssue(), motion.getResolution(),
                    motion.getAgendas(Position.FOR), motion.getAgendas(Position.AGAINST), Twist.NONE, motion.getPro()));
        return plain;
    }

    @Override
    public boolean isPrinted() {
        return true;
    }

    // ---- the Objectives

    /** "12_88", or "12_88_BACK" when it is flipped. */
    public String getObjective(Delegation side) {
        return (side.getSide() == Side.LIGHT ? "12_88" : "12_179") + (isFlipped(side) ? "_BACK" : "");
    }

    public String getObjectiveTitle(Delegation side) {
        return side.getSide() == Side.LIGHT ? isFlipped(side) ? "Sanity And Compassion" : "Plead My Case To The Senate" : isFlipped(side) ? "I Will Make It Legal" : "My Lord, Is That Legal?";
    }

    /** What the side that is up does here. */
    public String getObjectiveText(Delegation side) {
        boolean light = side.getSide() == Side.LIGHT;
        if (!isFlipped(side))
            return "Rebel and Imperial leaders of ability < 4 are politics +2. You may deploy cards on your Political Effects to table. Flip this card if you have 3 senators (or 2 senators, at least one with a "
                    + (light ? "peace" : "blockade") + " agenda) at the Senate.";
        return "Once in your turn, may use 3 Force to place up to two random cards from their hand into their Used Pile. Once in your turn, may take a Political Effect into hand from Reserve Deck; reshuffle. "
                + "Your senators are destiny +2 (or +3 with " + (light ? "an order" : "an ambition") + " agenda) when drawn for battle destiny. May use 2 Force to place all cards on your Political Effects in Used Pile. "
                + "Flip this card if you have less than two senators at the Senate.";
    }

    public boolean isFlipped(Delegation side) {
        return Boolean.TRUE.equals(_flipped.get(side.getSeat()));
    }

    /** Turns the Objective of a side over if it is time for that. */
    public boolean flips(Delegation side) {
        boolean before = isFlipped(side);
        int senators = 0;
        boolean agenda = false;
        for (Senator senator : getSupporters(side))
            if (isSenator(senator.getPolitician())) {
                senators++;
                agenda |= agendasOf(senator.getPolitician()).contains(side.getSide() == Side.LIGHT ? Agenda.PEACE : Agenda.BLOCKADE);
            }
        boolean now = before ? senators >= 2 : senators >= 3 || senators == 2 && agenda;
        _flipped.put(side.getSeat(), now);
        return now != before;
    }

    /** The senators who count for the Objective of a side. */
    public int countSenators(Delegation side) {
        int count = 0;
        for (Senator senator : getSupporters(side))
            count += isSenator(senator.getPolitician()) ? 1 : 0;
        return count;
    }

    public static boolean isSenator(Politician politician) {
        return !NO_SENATORS.contains(politician);
    }

    public static boolean isLeaderOfWar(Politician politician) {
        return LEADERS.contains(politician);
    }

    // ---- the cards as printed

    @Override
    public int politicsOf(Politician politician) {
        if (LEADERS.contains(politician))
            return 2 * OBJECTIVE_BONUS;
        return politician == Politician.RUNE_HAAKO ? 0 : politician.getPolitics();
    }

    @Override
    public Set<Agenda> agendasOf(Politician politician) {
        return LEADERS.contains(politician) || politician == Politician.RUNE_HAAKO ? Set.of() : politician.getAgendas();
    }

    @Override
    public boolean needsMajority(Politician politician) {
        return MAJORITY.contains(politician);
    }

    @Override
    public String textOf(Politician politician) {
        return text(politician);
    }

    public static String text(Politician politician) {
        String majority = MAJORITY.contains(politician) ? "While you have a senate majority: " : "";
        switch (politician) {
            case AMIDALA:
                return "May be placed on your Political Effect instead of a senator. Immune to attrition < 3.";
            case PALPATINE:
                return majority + "once each turn, when they have just drawn battle destiny, use 1 Force to add its number to your total. Always: Amidala is politics +1.";
            case VALORUM:
                return "They may use X Force: Valorum is politics -X for the rest of the turn.";
            case YARUA:
                return "Once each turn, use 1 Force: a senator with a wealth agenda is politics -2 this turn.";
            case MAS_AMEDDA:
            case SEI_TARIA:
                return "With Valorum: your Force generation is +1.";
            case TENDAU_BENDON:
                return majority + "once each turn, place your hand in the Used Pile to draw up to 4 cards.";
            case LIANA_MERIAN:
                return majority + "once in the battle on a motion of theirs, when they have just drawn battle destiny: they must use or lose 2 Force, or it is 0.";
            case SIO_BIBBLE:
                return "With Amidala: your Force generation is +2.";
            case LOTT_DOD:
                return majority + "once each turn, take any card of your Force Pile into hand; reshuffle. Always: your other Neimoidians are forfeit +2.";
            case ORN_FREE_TAA:
                return majority + "once each turn, take a battle destiny you have just drawn into hand.";
            case PASSEL_ARGENTE:
                return "Politics +X. X = their senators at the Senate.";
            case TOONBUCK_TOORA:
                return majority + "once each turn, attrition against them is +1 for each character with an ambition agenda at the Senate, theirs too.";
            case EDCEL_BAR_GANE:
                return majority + "they may not draw more than one battle destiny.";
            case TIKKES:
                return "Once each turn, draw the bottom card of your Force Pile into hand.";
            case YEB_YEB_ADEMTHORN:
                return majority + "once in your turn, look at the top card of their Reserve Deck. Leave it, or lose 1 Force to make it lost.";
            case RUNE_HAAKO:
                return "In battle, name a number: if the next card they draw for destiny is that number, it is 0. When you initiate the battle, retrieve 1 Force.";
            case GUARD_LIGHT:
            case GUARD_DARK:
                return "Once each turn, use 1 Force: a senator of yours is politics +2. Characters without politics are forfeit 0 here, except Coruscant Guards.";
            case LEIA:
            case MON_MOTHMA:
            case TARKIN:
            case MOTTI:
                return "A leader of ability < 4: politics +2 from each Objective. The game text is canceled at the Senate.";
            default:
                return NOTHING;
        }
    }

    @Override
    public String textOf(Tactic tactic, String blueprintId) {
        return text(tactic, blueprintId);
    }

    public static String text(Tactic tactic, String blueprintId) {
        switch (tactic) {
            case VOTE_NOW:
                return "In your turn, draw destiny. If destiny > 2, draw up to X cards, 4 at most. X = your politics minus theirs.";
            case MIGHT:
                return "Once per game, retrieve 1 Force for each of your senators at the Senate. (Immune to Sense.) OR take a senator" + (blueprintId.equals("12_61") ? " (or Coruscant Guard, Sei Taria or Mas Amedda)" : " (or Coruscant Guard)") + " into hand from Reserve Deck; reshuffle.";
            case LEADERSHIP:
                return "If you have a senate majority, activate 1 Force. OR if they have one, place a " + (blueprintId.equals("12_64") ? "character with politics" : "senator") + " of yours in Used Pile to place a character of theirs in theirs. (Immune to Sense.)";
            case ACCUSATIONS:
                return "LOST. In your turn, a " + (blueprintId.equals("12_56") ? "senator" : "character with politics") + " of theirs has no game text and politics 0 this turn.";
            case PAYROLL:
                return "A character of theirs with an agenda that a senator of yours has: your senator gets its politics this turn, and it has 0.";
            case SECURITY_CONTROL:
                return "Your unique Republic characters of ability < 4 are forfeit +2. (Immune to Alter.)";
            case HOVERCAM:
                return (blueprintId.equals("14_35") ? "Amidala is politics +1. " : "") + "While you have a senate majority, your Force generation is +3.";
            case BOARD:
                return "Use 3 Force to take one Effect of any kind into hand from Reserve Deck; reshuffle.";
            case ALTER:
                return "LOST. Draw destiny. If destiny < ability of a character of yours, an Effect of theirs is canceled.";
            case SENSE:
                return "LOST. If they just played an Interrupt, draw destiny. If destiny < ability of a character of yours, it is canceled.";
            case SUBTRACT:
                return "If no senator here, you may place a senator here from hand to subtract 3 from a battle destiny just drawn. " + (blueprintId.equals("12_40")
                        ? "If an order agenda here, once in your turn look at the top 2 cards of a Reserve Deck; replace in any order."
                        : "If a taxation agenda here, once in your turn activate 1 Force; they must use 1 Force.");
            case ADD:
                return "If no senator here, you may place a senator here from hand to add 3 to a battle destiny just drawn." + (blueprintId.equals("12_48")
                        ? " If a taxation agenda here, once in your turn place a card from hand on Used Pile; they must use 1 Force or lose 1 Force." : "");
            case GO_BACK:
                return "USED: In your turn, take a character of yours with politics into hand. LOST: In the battle, add one battle destiny; a Republic character of yours has politics 0.";
            case STAY_HERE:
                return "A character of yours with a peace or order agenda. Draw destiny: politics +X and immune to attrition < X this turn. X = that destiny. (Immune to Sense.)";
            case LEAVING:
                return "Use 3 Force to deploy on table. In a battle they initiated, when you have nobody left to forfeit, place this out of play to cancel all remaining battle damage. (Immune to Alter.)";
            default:
                return tactic.getText();
        }
    }

    @Override
    public int forceFor(Tactic tactic) {
        return tactic == Tactic.BOARD || tactic == Tactic.LEAVING ? 3 : 0;
    }

    @Override
    public boolean stays(Tactic tactic) {
        return tactic == Tactic.LEAVING || tactic.stays();
    }

    @Override
    public boolean isFor(Tactic tactic, Tactic.When when) {
        if (tactic == Tactic.LEAVING || tactic == Tactic.ACCUSATIONS)
            return when == Tactic.When.TURN;
        return tactic.isFor(when);
    }

    @Override
    public String whenFor(Tactic tactic) {
        return tactic == Tactic.LEAVING || tactic == Tactic.ACCUSATIONS ? Tactic.When.TURN.getText() : tactic.getWhen();
    }

    /** Whether Alter can cancel this Effect. */
    public static boolean canBeAltered(Tactic tactic) {
        return tactic != Tactic.SECURITY_CONTROL && tactic != Tactic.LEAVING;
    }

    // ---- the senators

    @Override
    public int seats() {
        return 99;
    }

    @Override
    public Standing standing(Delegation side, Politician politician) {
        return Standing.PLAIN;
    }

    @Override
    public boolean canBeLobbied(Senator target) {
        return !target.isLeader() && !target.hasCrossed() && politicsOf(target.getPolitician()) > 0;
    }

    @Override
    public int politics(Senator senator) {
        Delegation home = homeOf(senator);
        if (home == null || senator.isSilenced())
            return 0;
        int politics = politicsOf(senator.getPolitician()) + senator.getChange();
        if (!senator.hasCrossed()) {
            if (senator.is(Politician.AMIDALA))
                politics += (has(home, Politician.PALPATINE) ? 1 : 0) + (home.count(Tactic.HOVERCAM) > 0 ? 1 : 0);
            if (senator.is(Politician.PASSEL_ARGENTE))
                politics += countSenators(getOther(home));
        }
        return Math.max(0, politics);
    }

    @Override
    public int forfeit(Senator senator) {
        Delegation home = homeOf(senator);
        Politician politician = senator.getPolitician();
        if (home == null)
            return politician.getForfeit();
        if (politician == Politician.RUNE_HAAKO)
            for (Delegation side : getDelegations())
                for (Senator each : side.getFloor())
                    if (each.getPolitician().isGuard() && !each.isDiscredited())
                        return 0;
        int forfeit = politician.getForfeit();
        if (politician == Politician.RUNE_HAAKO && has(home, Politician.LOTT_DOD))
            forfeit += 2;
        if (home.count(Tactic.SECURITY_CONTROL) > 0 && politician.getAbility() < 4 && !LEADERS.contains(politician) && !politician.isGuard())
            forfeit += 2;
        return forfeit;
    }

    /** Immune to attrition of less than this. */
    public int immunity(Senator senator) {
        return Math.max(senator.getImmunity(), senator.is(Politician.AMIDALA) && !senator.isDiscredited() ? 3 : 0);
    }

    // ---- Force, and the battle

    @Override
    public boolean isBehind(Delegation side) {
        return false;
    }

    @Override
    public int activation(Delegation side) {
        int force = FORCE_EACH_MOTION;
        if (has(side, Politician.VALORUM))
            force += (has(side, Politician.MAS_AMEDDA) ? 1 : 0) + (has(side, Politician.SEI_TARIA) ? 1 : 0);
        if (has(side, Politician.SIO_BIBBLE) && has(side, Politician.AMIDALA))
            force += 2;
        if (hasMajority(side) && side.count(Tactic.HOVERCAM) > 0)
            force += 3;
        return force;
    }

    @Override
    public int mostDifference() {
        return Integer.MAX_VALUE;
    }

    @Override
    public int battleDestinies(Delegation side) {
        int draws = (ability(side) >= ABILITY_FOR_DESTINY ? 1 : 0) + side.getAddedDestinies();
        return isLimited(side) ? Math.min(1, draws) : draws;
    }

    @Override
    public boolean isLimited(Delegation side) {
        return isActive(getOther(side), Politician.EDCEL_BAR_GANE);
    }

    @Override
    public int attritionAgainst(Delegation side) {
        Delegation other = getOther(side);
        int attrition = other.getDestiny();
        if (isActive(other, Politician.TOONBUCK_TOORA))
            for (Delegation each : getDelegations())
                for (Senator senator : each.getFloor())
                    attrition += agendasOf(senator.getPolitician()).contains(Agenda.AMBITION) ? 1 : 0;
        return attrition;
    }

    @Override
    public Map<String, Integer> damageBonus(Delegation side) {
        return new LinkedHashMap<>();
    }

    /** Whether two of them have an agenda in common. */
    public boolean matches(Politician one, Politician two) {
        Collection<Agenda> agendas = agendasOf(two);
        return agendasOf(one).stream().anyMatch(agendas::contains);
    }
}
