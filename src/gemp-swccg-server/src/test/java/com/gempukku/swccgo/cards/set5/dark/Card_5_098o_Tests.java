package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Imperial Trooper Guard Dainsom (printed) */
public class Card_5_098o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "1_123"); // Death Star: Detention Block Control Room
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "5_98o"); // ?
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialTrooperGuardDainsomPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Trooper Guard Dainsom", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.CLOUD_CITY);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.IMPERIAL_TROOPER_GUARD);
        }});
    }

    @Test
    public void ImperialTrooperGuardDainsomPrintedDeploysOnlyOnDeathStarSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("control")));
        scn.DSChooseCard(scn.GetDSCard("corridor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("corridor"), scn.GetDSCard("card"));
    }

    @Test
    public void ImperialTrooperGuardDainsomPrintedCannotMove() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ImperialTrooperGuardDainsomPrintedMayCancelForceDrainAtAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("control"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(scn.GetLSCard("control"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetDSLostPileCount());
    }
}
