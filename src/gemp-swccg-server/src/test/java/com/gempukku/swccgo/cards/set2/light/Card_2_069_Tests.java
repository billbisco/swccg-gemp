package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gold2", "2_69");
                    put("xwing", "1_146");
                    put("trench", "2_62");
                    put("ywing", "1_147");
                    put("pilot", "1_27");
                    put("attackRun", "2_42");
                    put("torpedoes", "1_158");
                    put("luke", "1_19");
                    put("wingman", "1_27");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("advanced1", "1_303");
                    put("advanced2", "1_303");
                    put("advanced3", "1_303");
                    put("cannon", "2_158");
                    put("deathstar", "2_143");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Gold2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gold2").getBlueprint();

        assertEquals("Gold 2", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.Y_WING); }});
        assertEquals(2, card.getPilotOrPassengerCapacity());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    private void HitXwing(VirtualTableScenario scn, PhysicalCardImpl location) {
        var gold2 = scn.GetLSCard("gold2");
        var xwing = scn.GetLSCard("xwing");
        var trench = scn.GetLSCard("trench");
        var pilot = scn.GetLSCard("pilot");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var advanced1 = scn.GetDSCard("advanced1");
        var advanced2 = scn.GetDSCard("advanced2");
        var advanced3 = scn.GetDSCard("advanced3");
        var cannon = scn.GetDSCard("cannon");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(location, gold2, xwing, tie, tie2, advanced1, advanced2, advanced3);
        scn.BoardAsPilot(gold2, pilot);
        scn.AttachCardsTo(tie, cannon);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(location);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(xwing.isHit());
        scn.LSPass();
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void Gold2IsForfeitedInPlaceOfYourStarfighterHitAtDeathStarTrench() {
        var scn = GetScenario();
        //test1: Gold 2 is lost
        //test2: the X-wing is no longer 'hit' and stays
        var gold2 = scn.GetLSCard("gold2");
        var xwing = scn.GetLSCard("xwing");
        var trench = scn.GetLSCard("trench");
        var pilot = scn.GetLSCard("pilot");

        HitXwing(scn, trench);
        scn.LSUseCardAction(gold2, "Forfeit to restore");
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSChooseCard(pilot);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(gold2)); //test1
        assertFalse(xwing.isHit()); //test2
        assertAtLocation(trench, xwing);
    }

    @Test
    public void Gold2MayDeclineToBeForfeitedInPlaceOfAnotherStarfighter() {
        var scn = GetScenario();
        var gold2 = scn.GetLSCard("gold2");
        var xwing = scn.GetLSCard("xwing");
        var trench = scn.GetLSCard("trench");

        HitXwing(scn, trench);
        scn.LSDecline();
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(xwing));
        assertAtLocation(trench, gold2);
    }

    @Test
    public void Gold2IsNotForfeitedInPlaceOfStarfighterElsewhere() {
        var scn = GetScenario();
        var gold2 = scn.GetLSCard("gold2");
        var xwing = scn.GetLSCard("xwing");

        HitXwing(scn, scn.GetDSStartingLocation());
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(xwing));
        assertAtLocation(scn.GetDSStartingLocation(), gold2);
    }

    /** Attack Run with Luke's X-wing in the lead; Dark Side fires at the Y-wing beside Gold 2 (or at Gold 2 itself). */
    private VirtualTableScenario AttackRunWithWingmanHit(String target, boolean gold2InTrench) {
        var scn = GetScenario();
        var gold2 = scn.GetLSCard("gold2");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var trench = scn.GetLSCard("trench");
        var tie = scn.GetDSCard("advanced1");
        var cannon = scn.GetDSCard("cannon");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, scn.GetLSCard("attackRun"));
        scn.MoveCardsToLocation(deathstar, xwing, ywing, gold2);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        scn.BoardAsPilot(ywing, scn.GetLSCard("wingman"));
        scn.BoardAsPilot(gold2, scn.GetLSCard("pilot"));
        scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLocation(trench, tie);
        scn.AttachCardsTo(tie, cannon);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(scn.GetLSCard("attackRun"), "Attempt to 'blow away' Death Star");
        // The X-wing with the torpedoes goes first without a prompt, then Light Side chooses the others
        PassUntilLSIsAsked(scn, "Choose starfighter to move into trench");
        scn.LSChooseCard(ywing);
        if (gold2InTrench) {
            PassUntilLSIsAsked(scn, "Choose starfighter to move into trench");
            scn.LSChooseCard(gold2);
        }
        PassUntilLSIsAsked(scn, "provide cover");
        scn.LSPass();
        scn.DSExpectDecision("provide cover");
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    private void PassUntilLSIsAsked(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 60 && !scn.LSDecisionAvailable(text); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSExpectDecision(text);
    }

    private boolean PassUntilGold2IsOffered(VirtualTableScenario scn) {
        boolean offered = false;
        for (int i = 0; i < 40 && !offered && !scn.LSDecisionAvailable("Lost Pile"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
            offered = scn.LSDecisionAvailable("ptional responses") && scn.LSCardActionAvailable(scn.GetLSCard("gold2"));
        }
        return offered;
    }

    @Test
    public void Gold2IsForfeitedInPlaceOfYourStarfighterHitDuringAttackRun() {
        var scn = AttackRunWithWingmanHit("ywing", true);
        var gold2 = scn.GetLSCard("gold2");
        var ywing = scn.GetLSCard("ywing");
        assertTrue(PassUntilGold2IsOffered(scn));
        scn.LSUseCardAction(gold2, "Forfeit to restore");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        scn.LSExpectDecision("provide cover");
        assertTrue(scn.GetLSLostPile().contains(gold2));
        assertFalse(ywing.isHit());
        assertAtLocation(scn.GetLSCard("trench"), ywing);
        assertTrue(scn.IsAboardAsPilot(ywing, scn.GetLSCard("wingman")));
    }

    @Test
    public void Gold2DeclinedDuringAttackRunLetsHitStarfighterBeLost() {
        var scn = AttackRunWithWingmanHit("ywing", true);
        assertTrue(PassUntilGold2IsOffered(scn));
        scn.LSPass();
        assertFalse(PassUntilGold2IsOffered(scn));
        scn.LSChooseCard(scn.GetLSCard("wingman"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("ywing")));
        assertAtLocation(scn.GetLSCard("trench"), scn.GetLSCard("gold2"));
    }

    @Test
    public void Gold2DuringAttackRunHelpsNeitherItselfNorFromOutsideTheTrench() {
        var itself = AttackRunWithWingmanHit("gold2", true);
        assertFalse(PassUntilGold2IsOffered(itself));
        itself.LSChooseCard(itself.GetLSCard("pilot"));
        itself.PassAllResponses();
        assertTrue(itself.GetLSLostPile().contains(itself.GetLSCard("gold2")));
        var outside = AttackRunWithWingmanHit("ywing", false);
        assertFalse(PassUntilGold2IsOffered(outside));
        outside.LSExpectDecision("Lost Pile");
        assertAtLocation(outside.GetDSCard("deathstar"), outside.GetLSCard("gold2"));
    }
}
