package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_3_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("driver", "3_83");
                    put("blizzard2", "3_155");
                    put("scout", "3_156");
                    put("tie", "1_299");
                    put("tatooine", "1_289");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ATATDriverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("driver").getBlueprint();

        assertEquals("AT-AT Driver", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ATATDriverAddsTwoToPowerOfACombatVehicleOrThreeToAnATAT() {
        var scn = GetScenario();
        var driver = scn.GetDSCard("driver");
        var scout = scn.GetDSCard("scout");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scout);
        scn.BoardAsPilot(scout, driver);
        assertEquals(5, scn.GetPower(scout));
    }

    @Test
    public void ATATDriverAddsThreeToPowerOfAnATAT() {
        var scn = GetScenario();
        var driver = scn.GetDSCard("driver");
        var blizzard2 = scn.GetDSCard("blizzard2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, blizzard2);
        scn.BoardAsPilot(blizzard2, driver);
        assertEquals(9, scn.GetPower(blizzard2));
    }

    @Test
    public void ATATDriverDoesNotAddToPowerOfAStarship() {
        var scn = GetScenario();
        var driver = scn.GetDSCard("driver");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.BoardAsPilot(tie, driver);
        assertEquals(1, scn.GetPower(tie));
    }
}
