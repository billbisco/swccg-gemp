package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;

import java.util.Collections;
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

/**
 * The politicians of the Senate Battle, with what is printed on their cards: deploy cost, ability, forfeit, politics and
 * agendas. What their game texts do at the Senate is in {@link SenateBattleTable#text}.
 */
public enum Politician {
    // ---- Light Side
    AMIDALA("12_22", "Queen Amidala", 3, 4, 6, 2, agendas(JUSTICE, PEACE)),
    PALPATINE("12_28", "Senator Palpatine", 3, 4, 5, 4, agendas(AMBITION, PEACE, ORDER)),
    VALORUM("12_30", "Chancellor Valorum", 4, 4, 7, 5, agendas(JUSTICE, ORDER)),
    YARUA("12_34", "Yarua", 3, 2, 4, 2, agendas(JUSTICE, TAXATION)),
    HOROX_RYYDER("12_8", "Horox Ryyder", 2, 2, 4, 2, agendas(ORDER, TAXATION, PEACE)),
    MAS_AMEDDA("12_15", "Mas Amedda", 2, 2, 5, 3, agendas(ORDER)),
    SEI_TARIA("12_27", "Sei Taria", 3, 2, 5, 3, agendas(PEACE, TAXATION)),
    TENDAU_BENDON("12_32", "Tendau Bendon", 2, 2, 4, 2, agendas(JUSTICE, PEACE)),
    LIANA_MERIAN("12_11", "Liana Merian", 2, 3, 5, 2, agendas(PEACE, TRADE)),
    SIO_BIBBLE("13_42", "Sio Bibble", 2, 2, 5, 1, agendas(ORDER)),
    MON_MOTHMA("8_22", "Mon Mothma", 5, 3, 8, 0, agendas()),
    GUARD_LIGHT("12_3", "Coruscant Guard", 2, 1, 4, 0, agendas()),
    LEIA("1_17", "Leia Organa", 3, 3, 6, 0, agendas()),

    // ---- Dark Side
    LOTT_DOD("12_110", "Lott Dod", 2, 3, 5, 4, agendas(AMBITION, BLOCKADE, TRADE)),
    ORN_FREE_TAA("12_113", "Orn Free Taa", 1, 3, 4, 2, agendas(TAXATION, WEALTH)),
    AKS_MOE("12_97", "Aks Moe", 2, 3, 5, 3, agendas(AMBITION, BLOCKADE)),
    PASSEL_ARGENTE("12_116", "Passel Argente", 3, 2, 3, 2, agendas(AMBITION, TAXATION)),
    TOONBUCK_TOORA("12_123", "Toonbuck Toora", 2, 3, 3, 2, agendas(AMBITION, TAXATION, WEALTH)),
    BASKOL_YEESRIM("12_98", "Baskol Yeesrim", 3, 3, 5, 2, agendas(BLOCKADE)),
    EDCEL_BAR_GANE("12_105", "Edcel Bar Gane", 3, 2, 5, 2, agendas(AMBITION)),
    TIKKES("12_122", "Tikkes", 3, 3, 6, 2, agendas(WEALTH)),
    YEB_YEB_ADEMTHORN("12_126", "Yeb Yeb Adem'thorn", 2, 2, 4, 2, agendas(TRADE, WEALTH)),
    RUNE_HAAKO("12_117", "Rune Haako", 3, 3, 6, 0, agendas()),
    TARKIN("1_179", "Grand Moff Tarkin", 4, 3, 6, 0, agendas()),
    MOTTI("1_164", "Admiral Motti", 3, 3, 5, 0, agendas()),
    GUARD_DARK("12_100", "Coruscant Guard", 2, 1, 4, 0, agendas());

    private static final Map<String, Politician> BY_BLUEPRINT = new HashMap<>();

    static {
        for (Politician politician : values())
            BY_BLUEPRINT.put(politician._blueprintId, politician);
    }

    private final String _blueprintId;
    private final String _name;
    private final int _deploy;
    private final int _ability;
    private final int _forfeit;
    private final int _politics;
    private final Set<Agenda> _agendas;

    Politician(String blueprintId, String name, int deploy, int ability, int forfeit, int politics, Set<Agenda> agendas) {
        _blueprintId = blueprintId;
        _name = name;
        _deploy = deploy;
        _ability = ability;
        _forfeit = forfeit;
        _politics = politics;
        _agendas = Collections.unmodifiableSet(agendas);
    }

    private static Set<Agenda> agendas(Agenda... agendas) {
        Set<Agenda> set = EnumSet.noneOf(Agenda.class);
        Collections.addAll(set, agendas);
        return set;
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
}
