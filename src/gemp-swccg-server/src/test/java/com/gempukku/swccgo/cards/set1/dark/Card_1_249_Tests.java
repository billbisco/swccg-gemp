package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_249_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("bantha", "2_76");
                }},
                new HashMap<>() {{
                    put("card", "1_249");
                    put("tk", "1_194");
                    put("eisley", "1_295");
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
    public void ImperialBarrierStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Barrier", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side deploys Luke next to a Stormtrooper; Dark Side plays Imperial Barrier on him if asked. */
    private VirtualTableScenario Deploy(boolean barrier) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(8);
        scn.EnsureDSForcePile(1);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PassForceUseResponses();
        while (!scn.DSAnyDecisionsAvailable() || !scn.DSAnyActionsAvailable())
            scn.PlayerPass(scn.GetDecidingPlayer());
        if (barrier) {
            scn.DSPlayCard(scn.GetDSCard("card"));
            scn.PassAllResponses();
            assertEquals(force - 1, scn.GetDSForcePileCount());
            assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        }
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ImperialBarrierPreventsCharacterJustDeployedFromBattling() {
        for (boolean barrier : new boolean[]{true, false}) {
            var scn = Deploy(barrier);
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(!barrier, scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
        }
    }

    @Test
    public void ImperialBarrierPreventsCharacterJustDeployedFromMovingThisTurnOnly() {
        for (boolean barrier : new boolean[]{true, false}) {
            var scn = Deploy(barrier);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(!barrier, scn.LSMoveAvailable(scn.GetLSCard("luke")));
            scn.SkipToLSTurn(Phase.MOVE);
            assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke")));
        }
    }

    @Test
    public void ImperialBarrierMayNotBePlayedOnVehicles() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bantha"));
        scn.EnsureLSForcePile(8);
        scn.EnsureDSForcePile(1);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("bantha"), scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bantha"));
        assertInHand(scn.GetDSCard("card"));
    }
}
