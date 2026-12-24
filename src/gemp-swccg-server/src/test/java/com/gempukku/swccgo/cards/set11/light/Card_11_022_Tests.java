package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** The Shield Is Down! */
public class Card_11_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("theShieldIsDown", "11_22");
                    put("door", "8_69"); // Back Door
                    put("bunker", "8_70"); // Bunker
                    put("shield", "8_43"); // Deactivate The Shield Generator
                    put("luke", "1_19"); // Luke Skywalker
                    put("landing", "8_77"); // Rebel Landing Site
                    put("a", "1_28"); // Rebel Trooper
                    put("b", "1_28"); // Rebel Trooper
                    put("c", "1_28"); // Rebel Trooper
                    put("d", "1_28"); // Rebel Trooper
                    put("e", "1_28"); // Rebel Trooper
                    put("f", "1_28"); // Rebel Trooper
                    put("g", "1_28"); // Rebel Trooper
                    put("h", "1_28"); // Rebel Trooper
                    put("i", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("x", "1_194"); // Stormtrooper
                    put("y", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() { public HashMap<String, String> Cards() { return new HashMap<>() {{ put("team", "8_78"); }}; } public void Setup(VirtualTableScenario scn) { } },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TheShieldIsDownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("theShieldIsDown").getBlueprint();
        
        assertEquals("The Shield Is Down!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float GetForceGenerationAt(VirtualTableScenario scn, PhysicalCardImpl site, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), site, player);
    }

    @Test
    public void TheShieldIsDownAddsOneToYourForceGenerationAtEndorSitesOnlyWithRebelStrikeTeamOnTable() {
        var scn = GetScenario();
        //test1: without Rebel Strike Team
        //test2: with it, at each Endor site
        //test3: not at other sites, not for opponent
        var theShieldIsDown = scn.GetLSCard("theShieldIsDown");
        var bunker = scn.GetLSCard("bunker");
        var landing = scn.GetLSCard("landing");
        var team = scn.GetLSCard("team");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveLocationToTable(bunker);
        float atLanding = GetForceGenerationAt(scn, landing, scn.LS);
        float atBunker = GetForceGenerationAt(scn, bunker, scn.LS);
        float elsewhere = GetForceGenerationAt(scn, lstart, scn.LS);
        float opponents = GetForceGenerationAt(scn, landing, scn.DS);
        scn.MoveCardsToLSSideOfTable(theShieldIsDown);
        assertEquals(atLanding, GetForceGenerationAt(scn, landing, scn.LS), scn.epsilon); //test1
        scn.MoveCardsToLSSideOfTable(team);
        assertEquals(atLanding + 1, GetForceGenerationAt(scn, landing, scn.LS), scn.epsilon); //test2
        assertEquals(atBunker + 1, GetForceGenerationAt(scn, bunker, scn.LS), scn.epsilon);
        assertEquals(elsewhere, GetForceGenerationAt(scn, lstart, scn.LS), scn.epsilon); //test3
        assertEquals(opponents, GetForceGenerationAt(scn, landing, scn.DS), scn.epsilon);
    }

    @Test
    public void TheShieldIsDownDeploysBackDoorFromReserveDeckOnlyWithRebelStrikeTeamOnTable() {
        var scn = GetScenario();
        var theShieldIsDown = scn.GetLSCard("theShieldIsDown");
        var door = scn.GetLSCard("door");
        var landing = scn.GetLSCard("landing");
        var team = scn.GetLSCard("team");
        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToLSSideOfTable(theShieldIsDown);
        scn.MoveCardsToTopOfLSReserveDeck(door);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(door);
        scn.MoveCardsToLSSideOfTable(team);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(theShieldIsDown, "Back Door");
        scn.PassAllResponses();
        scn.LSChooseCard(door);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, door);
    }

    @Test
    public void TheShieldIsDownDoesNotDeployBackDoorWithoutRebelStrikeTeam() {
        var scn = GetScenario();
        var theShieldIsDown = scn.GetLSCard("theShieldIsDown");
        var door = scn.GetLSCard("door");
        var landing = scn.GetLSCard("landing");
        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToLSSideOfTable(theShieldIsDown);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(door);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(theShieldIsDown));
    }

    @Test
    public void TheShieldIsDownWhenBunkerIsBlownAwayRetrievesEightForceAndOpponentPlacesHandInUsedPile() {
        var scn = GetScenario();
        var theShieldIsDown = scn.GetLSCard("theShieldIsDown");
        var bunker = scn.GetLSCard("bunker");
        var shield = scn.GetLSCard("shield");
        var luke = scn.GetLSCard("luke");
        var landing = scn.GetLSCard("landing");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var c = scn.GetLSCard("c");
        var d = scn.GetLSCard("d");
        var e = scn.GetLSCard("e");
        var f = scn.GetLSCard("f");
        var g = scn.GetLSCard("g");
        var h = scn.GetLSCard("h");
        var i = scn.GetLSCard("i");
        var x = scn.GetDSCard("x");
        var y = scn.GetDSCard("y");
        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLSSideOfTable(theShieldIsDown);
        scn.AttachCardsTo(bunker, shield);
        scn.MoveCardsToLocation(bunker, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(a, b, c, d, e, f, g, h, i);
        scn.MoveCardsToDSHand(x, y);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(shield);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to put on Used Pile");
        scn.DSChooseCard(x);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, x, y);
        assertEquals(0, scn.GetDSHandCount());
        assertEquals(9 + 2 - 8, scn.GetLSLostPileCount()); // nine cards, then Luke and the Epic Event lost with Bunker
    }
}
