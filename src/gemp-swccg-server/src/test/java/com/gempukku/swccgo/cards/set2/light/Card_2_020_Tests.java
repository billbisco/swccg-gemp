package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saurin", "2_20");
                    put("droid", "1_6");
                    put("saitorr", "1_64");
                }},
                new HashMap<>() {{
                    put("bolt", "1_205");
                }},
                20,
                20,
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
    public void SaurinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("saurin").getBlueprint();

        assertEquals("Saurin", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.SAURIN, card.getSpecies());
    }

    @Test
    public void SaurinRemovesRestrainingBoltAtSameSiteDuringOpponentsTurn() {
        var scn = GetScenario();
        var saurin = scn.GetLSCard("saurin");
        var droid = scn.GetLSCard("droid");
        var bolt = scn.GetDSCard("bolt");
        var dsSite = scn.GetDSStartingLocation();

        //test1: during opponent's turn; test2: uses 1 Force
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, saurin, droid);
        scn.AttachCardsTo(droid, bolt);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(saurin);
        scn.LSChooseCard(bolt);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, bolt); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void SaurinDoesNotRemoveRestrainingBoltAtAnotherSite() {
        var scn = GetScenario();
        var saurin = scn.GetLSCard("saurin");
        var droid = scn.GetLSCard("droid");
        var bolt = scn.GetDSCard("bolt");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, saurin);
        scn.MoveCardsToLocation(lsSite, droid);
        scn.AttachCardsTo(droid, bolt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("ontrol");
        assertFalse(scn.LSCardActionAvailable(saurin));
    }

    @Test
    public void SaurinHasExtraPowerWhenProtectedBySaitorrKalFas() {
        var scn = GetScenario();
        var saurin = scn.GetLSCard("saurin");
        var saitorr = scn.GetLSCard("saitorr");
        var dsSite = scn.GetDSStartingLocation();

        //test1: Saurin alone; test2: +1 from the Effect and +1 of Saurin's own
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, saurin);
        assertEquals(2, scn.GetPower(saurin)); //test1
        scn.MoveCardsToLSHand(saitorr);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(saitorr);
        scn.LSChooseCard(saurin);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(saurin, saitorr));
        assertEquals(2 + 1 + 1, scn.GetPower(saurin)); //test2
    }
}
