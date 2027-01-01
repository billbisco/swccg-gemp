package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.gempukku.swccgo.common.Agenda.AMBITION;
import static com.gempukku.swccgo.common.Agenda.BLOCKADE;
import static com.gempukku.swccgo.common.Agenda.JUSTICE;
import static com.gempukku.swccgo.common.Agenda.ORDER;
import static com.gempukku.swccgo.common.Agenda.PEACE;
import static com.gempukku.swccgo.common.Agenda.TAXATION;
import static com.gempukku.swccgo.common.Agenda.TRADE;
import static com.gempukku.swccgo.common.Agenda.WEALTH;
import static com.gempukku.swccgo.logic.senatebattle.Issue.*;

/**
 * The politicians of the Senate Battle. Deploy cost, ability, forfeit, politics and agendas are the printed ones, except
 * the politics and agenda of Leia Organa and Rune Haako, who have none on their cards. The game texts are close to the
 * printed ones; those marked "majority" work only while the side has a senate majority.
 */
public enum Politician {
    // ---- Light Side
    AMIDALA("12_22", "Queen Amidala", 3, 4, 6, 2, agendas(JUSTICE, PEACE), stands().yes(LABOR).no(DEFENSE),
            true, "Once in your turn, retrieve 2 damage."),
    PALPATINE("12_28", "Senator Palpatine", 3, 4, 5, 4, agendas(AMBITION, PEACE, ORDER), stands().yes(DEFENSE).no(LABOR),
            true, "Once each motion, when they have just drawn battle destiny, use 1 Force to add its number to your total. Always: Amidala is politics +1."),
    VALORUM("12_30", "Chancellor Valorum", 4, 4, 7, 5, agendas(JUSTICE, ORDER), stands().yes(SCIENCE).yes(TRADITION),
            true, "Once each motion, use 2 Force to cancel a battle destiny they have just drawn. Always: in their turn they may use X Force (1 to 3) to make him politics -X."),
    YARUA("12_34", "Yarua", 3, 2, 4, 2, agendas(JUSTICE, TAXATION), stands().yes(CREATURE_RIGHTS).no(SCIENCE),
            false, "Once in your turn, use 1 Force: a senator of theirs with a wealth agenda is politics -2 on this motion."),
    HOROX_RYYDER("12_8", "Horox Ryyder", 2, 2, 4, 2, agendas(ORDER, TAXATION, PEACE), stands().yes(SPORT).no(HEALTH),
            true, "They may not draw more than one battle destiny."),
    MAS_AMEDDA("12_15", "Mas Amedda", 2, 2, 5, 3, agendas(ORDER), stands().yes(PUBLIC_MORALS).no(SPORT),
            false, "Activate 1 more Force each motion, or 2 with Valorum."),
    SEI_TARIA("12_27", "Sei Taria", 3, 2, 5, 3, agendas(PEACE, TAXATION), stands().yes(INFRASTRUCTURE).yes(HEALTH),
            true, "When you win the battle, 1 more damage."),
    TENDAU_BENDON("12_32", "Tendau Bendon", 2, 2, 4, 2, agendas(JUSTICE, PEACE), stands().yes(CREATURE_RIGHTS).no(INFRASTRUCTURE),
            true, "Once in your turn, place your hand in the Used Pile and draw up to 4 cards."),
    LIANA_MERIAN("12_11", "Liana Merian", 2, 3, 5, 2, agendas(PEACE, TRADE), stands().no(CREATURE_RIGHTS).no(INFRASTRUCTURE),
            true, "Once each motion, when they have just drawn battle destiny, they must use 2 Force or it is 0."),
    SIO_BIBBLE("13_42", "Sio Bibble", 2, 2, 5, 1, agendas(ORDER), stands().yes(TRADITION).yes(DEFENSE),
            false, "With Amidala: activate 2 more Force each motion."),
    /** Only in a game by the printed rules. */
    MON_MOTHMA("8_22", "Mon Mothma", 5, 3, 8, 0, EnumSet.noneOf(Agenda.class), stands(), false, ""),
    /** Only in a game by the printed rules. */
    GUARD_LIGHT("12_3", "Coruscant Guard", 2, 1, 4, 0, EnumSet.noneOf(Agenda.class), stands(), false, ""),
    LEIA("1_17", "Leia Organa", 3, 3, 6, 2, agendas(JUSTICE), stands().no(PUBLIC_MORALS).no(TRADITION),
            false, "Cannot be lobbied or bribed, and her politics cannot be lowered."),

    // ---- Dark Side
    LOTT_DOD("12_110", "Lott Dod", 2, 3, 5, 4, agendas(AMBITION, BLOCKADE, TRADE), stands().yes(DEFENSE).no(LABOR),
            true, "Once in your turn, take any card of your Force Pile into hand. Always: Rune Haako is forfeit +2."),
    ORN_FREE_TAA("12_113", "Orn Free Taa", 1, 3, 4, 2, agendas(TAXATION, WEALTH), stands().no(CREATURE_RIGHTS).no(PUBLIC_MORALS),
            true, "Once each motion, take a battle destiny you have just drawn into hand. It still counts."),
    AKS_MOE("12_97", "Aks Moe", 2, 3, 5, 3, agendas(AMBITION, BLOCKADE), stands().yes(TRADITION).no(SPORT),
            true, "When you win the battle, 1 more damage."),
    PASSEL_ARGENTE("12_116", "Passel Argente", 3, 2, 3, 2, agendas(AMBITION, TAXATION), stands().yes(INFRASTRUCTURE).yes(SCIENCE),
            false, "Politics +1 for each of their politicians at the Senate, 2 at most."),
    TOONBUCK_TOORA("12_123", "Toonbuck Toora", 2, 3, 3, 2, agendas(AMBITION, TAXATION, WEALTH), stands().yes(CREATURE_RIGHTS).no(TRADITION),
            true, "Attrition against them is 1 higher for each of your politicians with an ambition agenda."),
    BASKOL_YEESRIM("12_98", "Baskol Yeesrim", 3, 3, 5, 2, agendas(BLOCKADE), stands().yes(HEALTH).no(INFRASTRUCTURE),
            true, "Once in your turn, 1 damage to them."),
    EDCEL_BAR_GANE("12_105", "Edcel Bar Gane", 3, 2, 5, 2, agendas(AMBITION), stands().yes(PUBLIC_MORALS).no(SCIENCE),
            true, "They may not draw more than one battle destiny."),
    TIKKES("12_122", "Tikkes", 3, 3, 6, 2, agendas(WEALTH), stands().yes(SPORT),
            true, "Activate 2 more Force each motion."),
    YEB_YEB_ADEMTHORN("12_126", "Yeb Yeb Adem'thorn", 2, 2, 4, 2, agendas(TRADE, WEALTH), stands().yes(LABOR).no(DEFENSE),
            true, "Once in your turn, look at the top card of their Reserve Deck. Leave it, or use 1 Force to put it in their Lost Pile."),
    RUNE_HAAKO("12_117", "Rune Haako", 3, 3, 6, 2, agendas(TRADE), stands().yes(SCIENCE).no(HEALTH),
            false, "Once each battle, before they draw battle destiny, choose a number: if their next battle destiny is that number, it is 0."),
    /** Only in a game by the printed rules. */
    TARKIN("1_179", "Grand Moff Tarkin", 4, 3, 6, 0, EnumSet.noneOf(Agenda.class), stands(), false, ""),
    /** Only in a game by the printed rules. */
    MOTTI("1_164", "Admiral Motti", 3, 3, 5, 0, EnumSet.noneOf(Agenda.class), stands(), false, ""),
    /** Only in a game by the printed rules. */
    GUARD_DARK("12_100", "Coruscant Guard", 2, 1, 4, 0, EnumSet.noneOf(Agenda.class), stands(), false, "");

    private static final Map<String, Politician> BY_BLUEPRINT = new HashMap<>();

    static {
        for (Politician politician : values())
            BY_BLUEPRINT.put(politician._blueprintId, politician);
    }

    /** Collects the stances of one politician. */
    private static final class Stances {
        final Map<Issue, Position> all = new EnumMap<>(Issue.class);

        Stances yes(Issue issue) {
            all.put(issue, Position.FOR);
            return this;
        }

        Stances no(Issue issue) {
            all.put(issue, Position.AGAINST);
            return this;
        }
    }

    private final String _blueprintId;
    private final String _name;
    private final int _deploy;
    private final int _ability;
    private final int _forfeit;
    private final int _politics;
    private final Set<Agenda> _agendas;
    private final Map<Issue, Position> _conscience;
    private final boolean _majority;
    private final String _text;

    Politician(String blueprintId, String name, int deploy, int ability, int forfeit, int politics, Set<Agenda> agendas, Stances stances, boolean majority, String text) {
        _blueprintId = blueprintId;
        _name = name;
        _deploy = deploy;
        _ability = ability;
        _forfeit = forfeit;
        _politics = politics;
        _agendas = Collections.unmodifiableSet(agendas);
        _conscience = Collections.unmodifiableMap(stances.all);
        _majority = majority;
        _text = text;
    }

    private static Set<Agenda> agendas(Agenda first, Agenda... more) {
        return EnumSet.of(first, more);
    }

    private static Stances stands() {
        return new Stances();
    }

    /** The politician with this blueprint id, or null. */
    public static Politician forBlueprint(String blueprintId) {
        return BY_BLUEPRINT.get(blueprintId);
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    /** "Queen Amidala" */
    public String getName() {
        return _name;
    }

    public Side getSide() {
        return ordinal() <= LEIA.ordinal() ? Side.LIGHT : Side.DARK;
    }

    /** Whether this one is only in games by the printed rules. */
    public boolean isPrintedOnly() {
        return _text.isEmpty();
    }

    public boolean isGuard() {
        return this == GUARD_LIGHT || this == GUARD_DARK;
    }

    /** The Force it takes to deploy. */
    public int getDeploy() {
        return _deploy;
    }

    public int getAbility() {
        return _ability;
    }

    public int getForfeit() {
        return _forfeit;
    }

    public int getPolitics() {
        return _politics;
    }

    public Set<Agenda> getAgendas() {
        return _agendas;
    }

    /** Where this politician stands on some issues, whatever the side says. */
    public Map<Issue, Position> getConscience() {
        return _conscience;
    }

    /** Whether the game text (but for what follows "Always:") works only while the side has a senate majority. */
    public boolean needsMajority() {
        return _majority;
    }

    /** What the game text does here. */
    public String getText() {
        return (_majority ? "While you have a senate majority: " : "") + _text;
    }
}
