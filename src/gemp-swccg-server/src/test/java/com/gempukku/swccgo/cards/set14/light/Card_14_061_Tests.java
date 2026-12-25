package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardSubtype;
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

/** Kaadu */
public class Card_14_061_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_61"); // Kaadu
                    put("gungan", "12_7"); // Gungan Warrior
                    put("trooper", "1_28"); // Rebel Trooper
                    put("swamp", "12_80"); // Naboo: Swamp
                    put("plains", "12_79"); // Naboo: Battle Plains
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KaaduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kaadu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.KAADU);
        }});
        assertEquals(1, card.getPassengerCapacity());
    }

    @Test
    public void KaaduHasAbilityOneHalfAndMovesForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("card"));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        assertEquals(0.5, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("card"), scn.GetLSCard("plains"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"));
        assertEquals(force, scn.GetLSForcePileCount());
    }
    @Test
    public void KaaduAddsOneToYourForceDrainsAtSwamp() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("trooper"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("swamp"), scn.LS);
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("card"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("swamp"), scn.LS), scn.epsilon);
    }

    /** Dark Side initiates battle at Battle Plains, next to the swamp where the Kaadu is with the given rider. */
    private VirtualTableScenario IsReactOffered(String rider) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("card"));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard(rider));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetDSCard("motti"), scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("plains"), "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean PassUntilReactOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card"), "react")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void KaaduMayMoveAsReactOnlyWhileRiddenByGungan() {
        var scn = IsReactOffered("gungan");
        assertTrue(PassUntilReactOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("plains"))) scn.LSChooseCard(scn.GetLSCard("plains"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"));
        assertFalse(PassUntilReactOffered(IsReactOffered("trooper")));
    }
}
