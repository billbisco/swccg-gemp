package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Stop Motion */
public class Card_3_135_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tauntaun", "3_70");
                }},
                new HashMap<>() {{
                    put("card", "3_135");
                    put("hoth", "3_143");
                    put("perimeter", "3_144");
                    put("dewback", "7_312");
                    put("sunsdown", "1_230");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StopMotionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Stop Motion", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Stop Motion targets the only creature vehicle, at the 3rd marker, and draws this destiny; says whether it was lost. */
    private boolean IsLost(boolean tauntaun, boolean night, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var vehicle = tauntaun ? scn.GetLSCard("tauntaun") : scn.GetDSCard("dewback");
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        if (night)
            scn.AttachCardsTo(scn.GetDSCard("hoth"), scn.GetDSCard("sunsdown"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), vehicle);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(vehicle);
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
        return scn.GetLostPile(vehicle.getOwner()).contains(vehicle);
    }

    @Test
    public void StopMotionMakesTauntaunLostWhenTotalDestinyExceedsFive() {
        assertTrue(IsLost(true, false, 6));
        assertFalse(IsLost(true, false, 5));
    }

    @Test
    public void StopMotionMakesOtherCreatureVehicleLostWhenTotalDestinyExceedsThree() {
        assertTrue(IsLost(false, false, 4));
        assertFalse(IsLost(false, false, 3));
    }

    @Test
    public void StopMotionAddsTwoToDestinyUnderNighttimeConditions() {
        assertTrue(IsLost(true, true, 4));
        assertFalse(IsLost(true, true, 3));
    }

    @Test
    public void StopMotionMayNotTargetCreatureVehicleAwayFromMarkerSites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dewback"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
