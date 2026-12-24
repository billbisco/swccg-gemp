package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_112_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skiff", "112_6");
                    put("rebelpilot", "1_27");
                    put("luke", "1_19");
                    put("corellian", "2_6");
                    put("bay", "1_132");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void RacingSkiffStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("skiff").getBlueprint();

        assertEquals("Racing Skiff", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SKIFF);
        }});
    }

    /** Dark Side battles Luke at Marketplace; the skiff and the character are in Light Side's hand. */
    private boolean MayDeployAsReact(VirtualTableScenario scn, PhysicalCardImpl driver) {
        var skiff = scn.GetLSCard("skiff");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, stormtrooper);
        scn.MoveCardsToLSHand(skiff, driver);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        return Offered(scn, VirtualTableScenario.LS, skiff);
    }

    @Test
    public void RacingSkiffMayDeployWithNonUniqueAlienDriverAsReact() {
        var scn = GetScenario();
        var skiff = scn.GetLSCard("skiff");
        var corellian = scn.GetLSCard("corellian");
        //test1: with a Corellian
        assertTrue(MayDeployAsReact(scn, corellian));
        scn.LSUseCardAction(skiff);
        scn.LSChooseCard(corellian);
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(skiff));
        assertTrue(scn.IsAboardAsPilot(skiff, corellian));
    }

    @Test
    public void RacingSkiffMayNotDeployAsReactWithNonUniqueRebelDriver() {
        var scn = GetScenario();
        assertFalse(MayDeployAsReact(scn, scn.GetLSCard("rebelpilot")));
    }

    @Test
    public void RacingSkiffMayAddOneDriverAndThreePassengers() {
        var scn = GetScenario();
        var skiff = scn.GetLSCard("skiff");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), skiff);
        assertEquals(3, scn.GetPassengerCapacity(skiff));
        assertEquals(1, skiff.getBlueprint().getPilotCapacity());
    }

    @Test
    public void RacingSkiffMayMoveAsReact() {
        var scn = GetScenario();
        var skiff = scn.GetLSCard("skiff");
        var luke = scn.GetLSCard("luke");
        var corellian = scn.GetLSCard("corellian");
        var bay = scn.GetLSCard("bay");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, stormtrooper);
        scn.MoveCardsToLocation(bay, skiff);
        scn.BoardAsPilot(skiff, corellian);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        assertTrue(Offered(scn, VirtualTableScenario.LS, skiff));
        scn.LSUseCardAction(skiff);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(skiff, corellian));
    }

    @Test
    public void RacingSkiffCharactersAboardMayJumpOffWhenItIsLost() {
        var scn = GetScenario();
        var skiff = scn.GetLSCard("skiff");
        var luke = scn.GetLSCard("luke");
        var corellian = scn.GetLSCard("corellian");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), skiff, vader);
        scn.BoardAsPilot(skiff, corellian);
        scn.BoardAsPassenger(skiff, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(skiff);
        assertTrue(scn.LSCardActionAvailable(luke, "Jump off"));
        assertTrue(scn.LSCardActionAvailable(corellian, "Jump off"));
        scn.LSUseCardAction(luke, "Jump off");
        scn.PassAllResponses();
        scn.LSChooseCard(corellian);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, skiff);
        assertInZone(Zone.LOST_PILE, corellian);
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
