package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("deactivate", "8_43");
                    put("bunker", "8_70");
                    put("backDoor", "8_69");
                    put("platform", "8_76");
                    put("charge", "8_90");
                    put("charge2", "8_90");
                    put("leader", "1_19");
                    put("talz", "1_31");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                10,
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
    public void DeactivateTheShieldGeneratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("deactivate").getBlueprint();

        assertEquals("Deactivate The Shield Generator", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EPIC_EVENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DeactivateTheShieldGeneratorBlowsAwayBunkerAndLandingPlatformAboveTwelve() {
        var scn = GetScenario();
        var deactivate = scn.GetLSCard("deactivate");
        var bunker = scn.GetLSCard("bunker");
        var backDoor = scn.GetLSCard("backDoor");
        var platform = scn.GetLSCard("platform");
        var charge = scn.GetLSCard("charge");
        var charge2 = scn.GetLSCard("charge2");
        var leader = scn.GetLSCard("leader");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(backDoor);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLocation(bunker, leader);
        scn.AttachCardsTo(bunker, charge, charge2);
        scn.MoveCardsToLSHand(deactivate);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(deactivate);
        scn.LSChooseCard(bunker);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bunker, deactivate));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(deactivate);
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseCard(charge);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(8, scn.GetDSLostPileCount());
        assertAtLocation(backDoor, leader);
        assertTrue(bunker.isBlownAway());
        assertTrue(platform.isBlownAway());
        assertFalse(backDoor.isBlownAway());
        assertInZone(Zone.LOST_PILE, deactivate);
    }

    @Test
    public void DeactivateTheShieldGeneratorFailsAtExactlyTwelve() {
        var scn = GetScenario();
        var deactivate = scn.GetLSCard("deactivate");
        var bunker = scn.GetLSCard("bunker");
        var charge = scn.GetLSCard("charge");
        var charge2 = scn.GetLSCard("charge2");
        var leader = scn.GetLSCard("leader");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, leader);
        scn.AttachCardsTo(bunker, deactivate, charge, charge2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(deactivate);
        scn.PassAllResponses();
        assertFalse(bunker.isBlownAway());
        assertTrue(scn.IsAttachedTo(bunker, deactivate));
    }

    @Test
    public void DeactivateTheShieldGeneratorNeedsControlOfBunkerWithARebel() {
        var scn = GetScenario();
        var deactivate = scn.GetLSCard("deactivate");
        var bunker = scn.GetLSCard("bunker");
        var leader = scn.GetLSCard("leader");
        var talz = scn.GetLSCard("talz");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, talz);
        scn.AttachCardsTo(bunker, deactivate);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(deactivate));
        scn.MoveCardsToLocation(bunker, leader);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(deactivate));
    }

    @Test
    public void DeactivateTheShieldGeneratorCannotBeAttemptedWhileOpponentOccupiesBunker() {
        var scn = GetScenario();
        var deactivate = scn.GetLSCard("deactivate");
        var bunker = scn.GetLSCard("bunker");
        var leader = scn.GetLSCard("leader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, leader, trooper);
        scn.AttachCardsTo(bunker, deactivate);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(deactivate));
    }
}
