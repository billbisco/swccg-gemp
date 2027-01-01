package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** General Veers */
public class Card_3_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "3_87"); // General Veers
                    put("ozzel", "3_82"); // Admiral Ozzel
                    put("ridge", "3_149"); // Hoth: North Ridge (4th Marker)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GeneralVeersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("General Veers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    /** Veers' power at a Hoth site or at Marketplace, with Admiral Ozzel there or not. */
    private int GetPowerAt(boolean hoth, boolean withOzzel) {
        var scn = GetScenario();
        var site = hoth ? scn.GetDSCard("ridge") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"));
        if (withOzzel)
            scn.MoveCardsToLocation(site, scn.GetDSCard("ozzel"));
        return scn.GetPower(scn.GetDSCard("card"));
    }

    @Test
    public void GeneralVeersPowerPlusOneWithAdmiralOzzelAndPlusOneAsAnImperialAtAHothSite() {
        assertEquals(3, GetPowerAt(false, false));
        assertEquals(3 + 1, GetPowerAt(false, true));
        assertEquals(3 + 1, GetPowerAt(true, false));
        assertEquals(3 + 1 + 1, GetPowerAt(true, true));
    }
}
