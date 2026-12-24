package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_015_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilotEffect", "218_15"); // Best Starpilot In The Galaxy
                    put("family", "217_50"); // The Force Is Strong In My Family, a [Skywalker] Epic Event
                    put("polis", "218_28"); // Polis Massa
                    put("tatooine", "1_127"); // Tatooine
                    put("red5", "2_71"); // Red 5
                    put("luke", "1_19"); // Luke Skywalker, matching pilot of Red 5
                    put("falcon", "1_143"); // Millennium Falcon
                    put("chewie", "13_9"); // Chewie, Enraged, [Maintenance]
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>(),
                25, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** The Effect and Tatooine on table in Light Side's deploy phase with 8 Force. */
    private void Prepare(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("pilotEffect"));
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    private void EnterDeployPhase(VirtualTableScenario scn) {
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void BestStarpilotInTheGalaxyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pilotEffect").getBlueprint();
        assertEquals("Best Starpilot In The Galaxy", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SKYWALKER);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BestStarpilotInTheGalaxyDeploysOnTableOnlyWithYourSkywalkerEpicEvent() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("pilotEffect");
        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(effect));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(effect);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, effect);
    }

    @Test
    public void BestStarpilotInTheGalaxyDeploysPolisMassaFromReserveDeck() {
        var scn = GetScenario();
        var polis = scn.GetLSCard("polis");
        Prepare(scn);
        scn.MoveCardsToBottomOfLSReserveDeck(polis);
        EnterDeployPhase(scn);
        scn.LSUseCardAction(scn.GetLSCard("pilotEffect"), "Deploy Polis Massa");
        scn.LSChooseCard(polis);
        if (scn.LSDecisionAvailable("side"))
            scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, polis);
    }

    @Test
    public void BestStarpilotInTheGalaxyDeploysStarfighterAndMatchingPilotFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        //test1: only Azure Angel, Falcon or Red 5 with a matching pilot who has no [Maintenance] icon
        //test2: both deploy together, paying both costs
        //test3: once per game
        var effect = scn.GetLSCard("pilotEffect");
        var red5 = scn.GetLSCard("red5");
        var luke = scn.GetLSCard("luke");
        Prepare(scn);
        scn.MoveCardsToBottomOfLSReserveDeck(red5, luke, scn.GetLSCard("falcon"), scn.GetLSCard("chewie"), scn.GetLSCard("xwing"));
        EnterDeployPhase(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(effect, "Deploy starship and pilot");
        assertTrue(scn.LSHasCardChoiceAvailable(red5)); //test1
        assertTrue(LSMayChoose(scn, red5)); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("falcon"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("xwing"))); //test1
        scn.LSChooseCard(red5);
        scn.LSChooseCards(red5, luke);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("tatooine")))
            scn.LSChooseCard(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), red5); //test2
        assertTrue(scn.IsAboardAsPilot(red5, luke)); //test2
        assertEquals(force - 6, scn.GetLSForcePileCount()); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(effect, "Deploy starship and pilot")); //test3
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void BestStarpilotInTheGalaxyDeploysStarfighterAndPilotFromHand() {
        var scn = GetScenario();
        var red5 = scn.GetLSCard("red5");
        var luke = scn.GetLSCard("luke");
        Prepare(scn);
        scn.MoveCardsToLSHand(red5, luke);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("falcon"));
        EnterDeployPhase(scn);
        scn.LSUseCardAction(scn.GetLSCard("pilotEffect"), "Deploy starship and pilot");
        scn.LSExpectDecision("Do you want to search Reserve Deck as well?");
        scn.LSChooseNo();
        for (var card : new PhysicalCardImpl[] {red5, luke}) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(card))
                scn.LSChooseCard(card);
        }
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("tatooine")))
            scn.LSChooseCard(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), red5);
        assertTrue(scn.IsAboardAsPilot(red5, luke));
    }

    @Test
    public void BestStarpilotInTheGalaxyDoesNotCountMaintenancePilotInHand() {
        var scn = GetScenario();
        Prepare(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("falcon"), scn.GetLSCard("chewie"));
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("pilotEffect"), "Deploy starship and pilot");
        assertFalse(scn.LSDecisionAvailable("You have valid starship and pilot combinations"));
    }
}
