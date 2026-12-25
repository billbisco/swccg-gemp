package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Endor: Bunker */
public class Card_8_160_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("door", "8_69"); // Endor: Back Door
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("shield", "9_124"); // Endor Shield
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "8_160"); // Endor: Bunker
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorBunkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Endor: Bunker", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario Table() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("door"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        return scn;
    }

    @Test
    public void EndorBunkerDeploysEndorShieldFromReserveDeckOncePerGame() {
        var scn = Table();
        var shield = scn.GetDSCard("shield");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(shield);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Endor Shield");
        scn.PassAllResponses();
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), shield));
        scn.MoveCardsToTopOfDSReserveDeck(shield);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void EndorBunkerLightSideMayMoveHereOnlyFromBackDoor() {
        var scn = Table();
        var bunker = scn.GetDSCard("card");
        var door = scn.GetLSCard("door");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        assertTrue(scn.IsAdjacentTo(bunker, scn.GetDSCard("forest")));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), luke);
        scn.MoveCardsToLocation(door, han);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(door, "Move from here to Bunker");
        scn.LSChooseCard(door);
        scn.LSChooseCard(bunker);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertAtLocation(bunker, han);
        scn.DSPass();
        // Luke at the forest next to it has Back Door as his only choice
        scn.LSUseCardAction(luke, "landspeed");
        assertTrue(scn.LSHasCardChoiceAvailable(door));
        assertFalse(scn.LSHasCardChoiceAvailable(bunker));
    }

    @Test
    public void EndorBunkerSuspendsEndorShieldWhileLightSideControls() {
        var scn = Table();
        var shield = scn.GetDSCard("shield");
        scn.AttachCardsTo(scn.GetDSCard("card"), shield);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(shield.isSuspended());
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(shield.isSuspended());
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(shield.isSuspended());
    }
}
