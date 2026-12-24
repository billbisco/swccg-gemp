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

/** Hunchback */
public class Card_2_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hunchback", "2_10");
                    put("luke", "1_19"); // Luke Skywalker
                    put("cantina", "1_128"); // Cantina
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("back", "1_272"); // The Empire's Back
                    put("storm", "1_194"); // Stormtrooper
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
    public void HunchbackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hunchback").getBlueprint();
        
        assertEquals("Hunchback", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1.5, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(1.5, card.getAbility(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Vader Force drains at the site while Hunchback is at the Marketplace. */
    private void DarkSideForceDrains(VirtualTableScenario scn, PhysicalCardImpl site) {
        var hunchback = scn.GetLSCard("hunchback");
        var cantina = scn.GetLSCard("cantina");
        var vader = scn.GetDSCard("vader");
        var back = scn.GetDSCard("back");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dstart, hunchback);
        scn.MoveCardsToLocation(site, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(back, storm);
        scn.DSForceDrainAt(site);
    }

    @Test
    public void HunchbackPlacesACardWithBackInTitleFromOpponentsForcePileOutOfPlayForOneForce() {
        var scn = GetScenario();
        //test1: only the card with 'back' in its title
        var hunchback = scn.GetLSCard("hunchback");
        var cantina = scn.GetLSCard("cantina");
        var back = scn.GetDSCard("back");
        scn.StartGame();
        DarkSideForceDrains(scn, cantina);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardActionAvailable(hunchback)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(hunchback);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(back)); //test1
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(back);
        while (!(scn.AwaitingLSForceLossPayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.OUT_OF_PLAY, back);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void HunchbackMayNotSearchWhenForceDrainIsNotAtAnAdjacentSite() {
        var scn = GetScenario();
        var hunchback = scn.GetLSCard("hunchback");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        DarkSideForceDrains(scn, lstart);
        while (!(scn.AwaitingLSForceLossPayment())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(hunchback));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
