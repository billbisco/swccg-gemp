package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_170_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("scythe", "9_170");
                    put("hebsly", "9_112");
                    put("pilot", "2_103");
                    put("pilot2", "2_103");
                    put("cannon", "2_158");
                    put("cannon2", "2_158");
                    put("dantooine", "1_282");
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
    public void Scythe3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scythe").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.SCYTHE_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_LN);
        }});
    }

    @Test
    public void Scythe3HebslyDeploysForTwoLessAboard() {
        var scn = GetScenario();
        //test1: Hebsly (deploy 2) costs nothing aboard
        var scythe = scn.GetDSCard("scythe");
        var hebsly = scn.GetDSCard("hebsly");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, scythe);
        scn.MoveCardsToDSHand(hebsly);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(hebsly, scythe);
        assertTrue(scn.IsAboardAsPilot(scythe, hebsly));
        assertEquals(force, scn.GetDSForcePileCount()); //test1
    }

    @Test
    public void Scythe3OtherPilotsDeployAboardForFullCost() {
        var scn = GetScenario();
        var scythe = scn.GetDSCard("scythe");
        var pilot = scn.GetDSCard("pilot");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, scythe);
        scn.MoveCardsToDSHand(pilot);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(pilot, scythe);
        assertTrue(scn.IsAboardAsPilot(scythe, pilot));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void Scythe3MayAddOnlyOnePilot() {
        var scn = GetScenario();
        var scythe = scn.GetDSCard("scythe");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, scythe);
        scn.BoardAsPilot(scythe, pilot);
        scn.MoveCardsToDSHand(pilot2);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot2);
        assertTrue(scn.DSHasCardChoiceAvailable(site));
        assertFalse(scn.DSHasCardChoiceAvailable(scythe));
    }

    @Test
    public void Scythe3IsImmuneToAttritionLessThanFourOnlyWhenHebslyPiloting() {
        var scn = GetScenario();
        var scythe = scn.GetDSCard("scythe");
        var hebsly = scn.GetDSCard("hebsly");
        var pilot = scn.GetDSCard("pilot");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, scythe);
        scn.BoardAsPilot(scythe, pilot);
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), scythe), scn.epsilon);
        scn.MoveCardsToLocation(site, pilot);
        scn.BoardAsPilot(scythe, hebsly);
        assertEquals(4, q.getImmunityToAttritionLessThan(scn.gameState(), scythe), scn.epsilon);
    }

    /** Scythe 3 with two weapons aboard, an X-wing (maneuver 4) and a corvette at Yavin 4. */
    private void ScytheInYourMovePhase(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var corvette = scn.GetLSCard("corvette");
        var scythe = scn.GetDSCard("scythe");
        var pilot = scn.GetDSCard("pilot");
        var cannon = scn.GetDSCard("cannon");
        var cannon2 = scn.GetDSCard("cannon2");
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scythe, xwing, corvette);
        scn.BoardAsPilot(scythe, pilot);
        scn.AttachCardsTo(scythe, cannon2, cannon);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
    }

    @Test
    public void Scythe3FiresOneStarshipWeaponAboardInYourMovePhaseAndHitTargetIsLost() {
        var scn = GetScenario();
        //test1: either weapon may be chosen
        //test2: once per phase
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var corvette = scn.GetLSCard("corvette");
        var scythe = scn.GetDSCard("scythe");
        var cannon = scn.GetDSCard("cannon");
        var cannon2 = scn.GetDSCard("cannon2");

        scn.StartGame();
        ScytheInYourMovePhase(scn);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scythe, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(cannon2, cannon)); //test1
        scn.DSChooseCard(cannon2);
        scn.PassAllResponsesUntil("");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, xwing);
        assertAtLocation(yavin, corvette);
        scn.LSPass();
        scn.DSExpectDecision("Choose Move action");
        assertFalse(scn.DSCardActionAvailable(scythe, "Fire")); //test2
    }

    @Test
    public void Scythe3DoesNotFireInOtherPhasesOrOpponentsMovePhase() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var scythe = scn.GetDSCard("scythe");
        var pilot = scn.GetDSCard("pilot");
        var cannon2 = scn.GetDSCard("cannon2");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scythe, xwing);
        scn.BoardAsPilot(scythe, pilot);
        scn.AttachCardsTo(scythe, cannon2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scythe, "Fire"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        scn.DSExpectDecision("Choose Move action");
        assertFalse(scn.DSCardActionAvailable(scythe, "Fire"));
    }
}
