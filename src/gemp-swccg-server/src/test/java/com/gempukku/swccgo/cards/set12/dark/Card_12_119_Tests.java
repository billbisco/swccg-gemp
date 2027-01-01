package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                    put("command", "3_57");
                    put("corridor", "3_58");
                }},
                new HashMap<>() {{
                    put("tc14", "12_119");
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
    public void TC14StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tc14").getBlueprint();

        assertEquals("TC-14", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.PROTOCOL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DROID);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** Light Side moves the character from the Echo Corridor to the Command Center; returns the Force used. */
    private int ForceUsedToMove(VirtualTableScenario scn, PhysicalCardImpl character) {
        var command = scn.GetLSCard("command");
        var corridor = scn.GetLSCard("corridor");
        scn.MoveLocationToTable(command);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, character);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(character, "Move");
        scn.LSChooseCard(command);
        scn.PassAllResponses();
        assertAtLocation(command, character);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void TC14OpponentsJediRequireTwoMoreForceToMoveFromHereUsingLandspeed() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var corridor = scn.GetLSCard("corridor");
        var tc14 = scn.GetDSCard("tc14");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, tc14);
        assertEquals(1 + 2, ForceUsedToMove(scn, obi));
    }

    @Test
    public void TC14OpponentsJediMoveForOneForceFromSiteWithoutHer() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var tc14 = scn.GetDSCard("tc14");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tc14);
        assertEquals(1, ForceUsedToMove(scn, obi));
    }

    @Test
    public void TC14DoesNotAffectMovementOfOpponentsCharacterWhoIsNotJedi() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var corridor = scn.GetLSCard("corridor");
        var tc14 = scn.GetDSCard("tc14");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, tc14);
        assertEquals(1, ForceUsedToMove(scn, luke));
    }

    @Test
    public void TC14MayBePlacedOutOfPlayToCancelImmunityAndPowerOfJediPresentForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a Jedi may be targeted
        //test2: out of play; power 0 and no immunity to attrition
        //test3: over next turn
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var tc14 = scn.GetDSCard("tc14");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tc14, obi, luke);
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obi) > 0);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(tc14);
        assertEquals(1, scn.DSGetCardChoiceCount()); //test1
        scn.DSChooseCard(obi);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, tc14); //test2
        assertEquals(0, scn.GetPower(obi));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obi), scn.epsilon);
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(0, scn.GetPower(obi));
        scn.SkipToLSTurn();
        assertEquals(5, scn.GetPower(obi)); //test3
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obi) > 0);
    }

    @Test
    public void TC14MayBeUsedDuringOpponentsControlPhaseButNotInAnotherPhase() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var tc14 = scn.GetDSCard("tc14");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tc14, obi);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(tc14));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(tc14));
    }

    @Test
    public void TC14MayNotTargetJediAtAnotherSite() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var tc14 = scn.GetDSCard("tc14");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tc14);
        scn.MoveCardsToLocation(lsLocation, obi);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(tc14));
    }
}
