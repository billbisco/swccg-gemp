package com.gempukku.swccgo.cards.set1.dark;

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

/** General Tagge */
public class Card_1_178_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_178"); // Tagge
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("deathstartrooper", "1_170"); // Death Star Trooper
                    put("cctrooper", "5_95"); // Cloud City Trooper
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GeneralTaggeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("General Tagge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void GeneralTaggeForfeitPlusOneForEachImperialTrooperPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("tarkin"), scn.GetDSCard("cctrooper"), scn.GetLSCard("trooper"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        assertEquals(4 + 1, scn.GetForfeit(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("deathstartrooper"));
        assertEquals(4 + 2, scn.GetForfeit(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("deathstartrooper"));
        assertEquals(4 + 1, scn.GetForfeit(scn.GetDSCard("card")));
    }
}
