package com.gempukku.swccgo.cards.set102.dark;

import com.gempukku.swccgo.cards.AbstractSwccgCardBlueprint;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;

/**
 * Set: Premium (Jedi Pack)
 * Type: Non-Playable
 * Title: Hyperoute Navigation Chart
 */
public class Card102_009 extends AbstractSwccgCardBlueprint {
    public Card102_009() {
        super(Side.DARK, null, "Hyperoute Navigation Chart", null, ExpansionSet.JEDI_PACK, Rarity.PM);
        setCardCategory(CardCategory.GAME_AID);
        setGameText("0 CORUSCANT 1 CORELLIA, ERIADU 2 ALDERAAN, KIFFEX, BOTHUWUI 3 RALLTIIR, NAL HUTTA, RAITHAL 4 YAVIN*, CHANDRILA 5 HOTH*, ANOAT, DANTOOINE 6 BESPIN, KASHYYYK, MON CALAMARI 7 TATOOINE, SULLUST, ORD MANTELL 8 ENDOR, KESSEL 9 DAGOBAH * Known Rebel bases");
        addIcon(Icon.PREMIUM);
    }
}
