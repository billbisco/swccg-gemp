package com.gempukku.swccgo.logic.senate;

import com.gempukku.swccgo.common.Agenda;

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
 * The characters who speak in a debate. Politics and agendas are the printed ones, except for Leia Organa and Rune Haako,
 * who have none on their cards; the Force it takes to join is close to the printed deploy cost.
 */
public enum Politician {
    // ---- Light Side
    AMIDALA("12_22", "Queen Amidala", 2, 3, Perk.UNDERDOG, JUSTICE, PEACE),
    PALPATINE("12_28", "Senator Palpatine", 4, 3, Perk.MENTOR, AMBITION, PEACE, ORDER),
    VALORUM("12_30", "Chancellor Valorum", 5, 4, Perk.MIRED, JUSTICE, ORDER),
    YARUA("12_34", "Yarua", 2, 2, Perk.ROARS, JUSTICE, TAXATION),
    HOROX_RYYDER("12_8", "Horox Ryyder", 2, 2, Perk.CALMING, ORDER, TAXATION, PEACE),
    MAS_AMEDDA("12_15", "Mas Amedda", 3, 2, Perk.GAVEL, ORDER),
    SEI_TARIA("12_27", "Sei Taria", 3, 3, Perk.CLERK, PEACE, TAXATION),
    TENDAU_BENDON("12_32", "Tendau Bendon", 2, 2, Perk.TWO_MOUTHS, JUSTICE, PEACE),
    LIANA_MERIAN("12_11", "Liana Merian", 2, 2, Perk.WHIP, PEACE, TRADE),
    SIO_BIBBLE("13_42", "Sio Bibble", 1, 1, Perk.ADVISER_OF_AMIDALA, ORDER),
    LEIA("1_17", "Leia Organa", 2, 2, Perk.IMMUNE, JUSTICE),

    // ---- Dark Side
    LOTT_DOD("12_110", "Lott Dod", 4, 3, Perk.NONE, AMBITION, BLOCKADE, TRADE),
    ORN_FREE_TAA("12_113", "Orn Free Taa", 2, 1, Perk.NONE, TAXATION, WEALTH),
    AKS_MOE("12_97", "Aks Moe", 3, 2, Perk.COMMISSION, AMBITION, BLOCKADE),
    PASSEL_ARGENTE("12_116", "Passel Argente", 2, 2, Perk.CROWD, AMBITION, TAXATION),
    TOONBUCK_TOORA("12_123", "Toonbuck Toora", 2, 2, Perk.AMBITIOUS, AMBITION, TAXATION, WEALTH),
    BASKOL_YEESRIM("12_98", "Baskol Yeesrim", 2, 2, Perk.SECONDS_AKS_MOE, BLOCKADE),
    EDCEL_BAR_GANE("12_105", "Edcel Bar Gane", 2, 2, Perk.SUSPICIOUS, AMBITION),
    TIKKES("12_122", "Tikkes", 2, 2, Perk.EARNER, WEALTH),
    YEB_YEB_ADEMTHORN("12_126", "Yeb Yeb Adem'thorn", 2, 2, Perk.CLERK, TRADE, WEALTH),
    RUNE_HAAKO("12_117", "Rune Haako", 2, 2, Perk.IMMUNE, TRADE);

    private static final Map<String, Politician> BY_BLUEPRINT = new HashMap<>();

    static {
        for (Politician politician : values())
            BY_BLUEPRINT.put(politician._blueprintId, politician);
    }

    private final String _blueprintId;
    private final String _name;
    private final int _politics;
    private final int _cost;
    private final Perk _perk;
    private final Set<Agenda> _agendas;

    Politician(String blueprintId, String name, int politics, int cost, Perk perk, Agenda first, Agenda... more) {
        _blueprintId = blueprintId;
        _name = name;
        _politics = politics;
        _cost = cost;
        _perk = perk;
        _agendas = EnumSet.of(first, more);
    }

    /** The politician with this blueprint id, or null. */
    public static Politician forBlueprint(String blueprintId) {
        return BY_BLUEPRINT.get(blueprintId);
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    /** The name in a debate: "Queen Amidala". */
    public String getName() {
        return _name;
    }

    public int getPolitics() {
        return _politics;
    }

    /** The Force it takes to join the floor. */
    public int getCost() {
        return _cost;
    }

    public Perk getPerk() {
        return _perk;
    }

    public Set<Agenda> getAgendas() {
        return _agendas;
    }
}
