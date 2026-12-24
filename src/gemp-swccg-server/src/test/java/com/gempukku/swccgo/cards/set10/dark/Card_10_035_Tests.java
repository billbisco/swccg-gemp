package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                    put("corvette", "1_140");
                    put("roche", "7_124");
                }},
                new HashMap<>() {{
                    put("maneuvers", "10_35");
                    put("tie", "1_304");
                    put("advanced", "1_303");
                    put("destroyer", "1_302");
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
    public void DarkManeuversAndTallonRollStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maneuvers").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        private void SetUpSystem(VirtualTableScenario scn, PhysicalCardImpl... ships) {
            scn.MoveCardsToDSHand(scn.GetDSCard("maneuvers"));
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), ships);
        }

        /** TIE Fighter (power 1, maneuver 3) against X-wing (power 3). */
        private void TallonRoll(VirtualTableScenario scn, int darkDestiny, int lightDestiny) {
            SetUpSystem(scn, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(darkDestiny);
            scn.PrepareLSDestiny(lightDestiny);
            scn.DSPlayCard(scn.GetDSCard("maneuvers"), "Target two starfighters");
            scn.DSChooseCard(scn.GetDSCard("tie"));
            scn.DSChooseCard(scn.GetLSCard("xwing"));
            scn.PassAllResponses();
            assertTrue(scn.AwaitingLSControlPhaseActions());
        }

    @Test
    public void DarkManeuversAndTallonRollAddsTwoToManeuverAndOneToPowerUntilEndOfTurn() {
        var scn = GetScenario();
        var maneuvers = scn.GetDSCard("maneuvers");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        SetUpSystem(scn, tie);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetManeuver(tie));
        assertEquals(1, scn.GetPower(tie));

        scn.DSPlayCard(maneuvers, "Add 2 to maneuver");
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(5, scn.GetManeuver(tie));
        assertEquals(2, scn.GetPower(tie));
        assertInZone(Zone.TOP_OF_USED_PILE, maneuvers);

        scn.SkipToPhase(Phase.DRAW);
        assertEquals(5, scn.GetManeuver(tie));
        scn.SkipToLSTurn();
        assertEquals(3, scn.GetManeuver(tie));
        assertEquals(1, scn.GetPower(tie));
    }

    @Test
    public void DarkManeuversAndTallonRollManeuverBonusRequiresATIE() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var maneuvers = scn.GetDSCard("maneuvers");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        SetUpSystem(scn, destroyer, xwing);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(maneuvers));
    }

        /** Proton Torpedoes target the TIE (maneuver 3) and Dark Side answers the destiny draw with +2 maneuver. */
        private void TorpedoesDrawAgainstBoostedTie(VirtualTableScenario scn, int destiny) {
            var torpedoes = scn.GetLSCard("torpedoes");
            var maneuvers = scn.GetDSCard("maneuvers");
            SetUpSystem(scn, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
            scn.AttachCardsTo(scn.GetLSCard("xwing"), torpedoes);
            scn.LSActivateForceCheat(2);
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(torpedoes);
            scn.LSChooseCard(scn.GetDSCard("tie"));
            scn.PassForceUseResponses();
            scn.PassResponses("Fire ");
            for (int i = 0; i < 6 && !(scn.DSDecisionAvailable("DESTINY_DRAWN") || scn.DSDecisionAvailable("Just drew")); ++i)
                scn.PassResponses("optional");
            scn.DSPlayCard(maneuvers, "Add 2 to maneuver");
            scn.DSChooseCard(scn.GetDSCard("tie"));
            scn.PassAllResponses();
            assertTrue(scn.AwaitingDSWeaponsSegmentActions());
            assertEquals(5, scn.GetManeuver(scn.GetDSCard("tie")));
        }

    @Test
    public void DarkManeuversAndTallonRollManeuverBonusAffectsDestinyJustDrawnTargetingManeuver() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TorpedoesDrawAgainstBoostedTie(scn, 5);
        assertFalse(tie.isHit());
    }

    @Test
    public void DarkManeuversAndTallonRollManeuverBonusDoesNotSaveTheTIEFromHigherDestiny() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TorpedoesDrawAgainstBoostedTie(scn, 6);
        assertTrue(tie.isHit());
    }

    @Test
    public void DarkManeuversAndTallonRollTallonRollLosesOpponentsStarfighterWithLowestTotal() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TallonRoll(scn, 1, 1);
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing);
        assertAtLocation(scn.GetDSCard("dantooine"), tie);
    }

    @Test
    public void DarkManeuversAndTallonRollTallonRollLosesNeitherStarfighterWhenTied() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TallonRoll(scn, 1, 2);
        assertAtLocation(scn.GetDSCard("dantooine"), tie, xwing);
    }

    @Test
    public void DarkManeuversAndTallonRollTallonRollLosesYourTIEWithLowestTotal() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TallonRoll(scn, 1, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
        assertAtLocation(scn.GetDSCard("dantooine"), xwing);
    }

    @Test
    public void DarkManeuversAndTallonRollTallonRollRequiresYourTIElnPresentWithRebelStarfighter() {
        var scn = GetScenario();
        //test1: a TIE Advanced x1 is not a TIE/ln
        //test2: a capital starship is not a starfighter
        //test3: a starfighter at another system is not present
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var roche = scn.GetLSCard("roche");
        var maneuvers = scn.GetDSCard("maneuvers");
        var tie = scn.GetDSCard("tie");
        var advanced = scn.GetDSCard("advanced");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        SetUpSystem(scn, advanced, xwing);
        scn.MoveLocationToTable(roche);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(maneuvers, "Add 2 to maneuver"));
        assertFalse(scn.DSCardPlayAvailable(maneuvers, "Target two starfighters")); //test1

        scn.MoveCardsToLocation(roche, xwing);
        scn.MoveCardsToLocation(dantooine, tie, corvette);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(maneuvers, "Add 2 to maneuver"));
        assertFalse(scn.DSCardPlayAvailable(maneuvers, "Target two starfighters")); //test2 //test3

        scn.MoveCardsToLocation(dantooine, xwing);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardPlayAvailable(maneuvers, "Target two starfighters"));
    }
}
