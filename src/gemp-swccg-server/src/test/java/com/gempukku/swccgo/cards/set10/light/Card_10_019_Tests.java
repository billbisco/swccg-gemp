package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Path Of Least Resistance & Revealed */
public class Card_10_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "10_19"); // Path Of Least Resistance & Revealed
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("core", "1_123"); // Death Star: Detention Block Control Room
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan
                    put("labria", "1_184"); // Labria
                    put("warRoom", "1_287"); // Death Star: War Room
                    put("corridor", "1_286"); // Death Star: Level 4 Military Corridor
                    put("cloud", "5_167"); // Cloud City: Chasm Walkway
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PathOfLeastResistanceRevealedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals("Path Of Least Resistance & Revealed", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PathOfLeastResistanceAndRevealedPlacesOnlyUndercoverSpyInUsedPile() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var garindan = scn.GetDSCard("garindan");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), garindan, scn.GetDSCard("labria"));
        scn.MakeCardGoUndercover(garindan);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(combo, "Place undercover spy");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("labria")));
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, garindan);
        assertInZone(Zone.TOP_OF_LOST_PILE, combo);
    }

    /** Dark deploys the card to Cloud City: Upper Plaza Corridor, which has no Dark Side icon. */
    private VirtualTableScenario GetDeployScenario(boolean presence, boolean noIcons) {
        var scn = GetScenario();
        var site = noIcons ? scn.GetLSCard("plaza") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        if (presence)
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("garindan"), scn.GetDSCard("labria"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("garindan"));
        scn.DSChooseCard(site);
        boolean offered = false;
        for (int i = 0; i < 6 && !offered && !scn.AwaitingLSDeployPhaseActions(); ++i) {
            offered = scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("combo"));
            if (!offered)
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void PathOfLeastResistanceAndRevealedReturnsSpyToHandWithForceUsedAndMayNotDeployThisTurn() {
        var scn = GetDeployScenario(false, true);
        var garindan = scn.GetDSCard("garindan");
        int force = scn.GetDSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("combo"), "Return Garindan to hand");
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertInHand(garindan);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSDeployAvailable(garindan));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("labria")));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(garindan));
    }

    @Test
    public void PathOfLeastResistanceAndRevealedDoesNotReturnSpyFromSiteWithPresenceOrForceIcons() {
        for (boolean noIcons : new boolean[]{false, true}) {
            var scn = GetDeployScenario(noIcons, noIcons);
            assertTrue(scn.AwaitingLSDeployPhaseActions());
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("combo")));
            assertAtLocation(noIcons ? scn.GetLSCard("plaza") : scn.GetDSStartingLocation(), scn.GetDSCard("garindan"));
        }
    }

    @Test
    public void PathOfLeastResistanceAndRevealedRelocatesCharacterToRelatedInteriorMobileSite() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var luke = scn.GetLSCard("luke");
        var warRoom = scn.GetDSCard("warRoom");
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(scn.GetLSCard("core"));
        scn.MoveLocationToTable(scn.GetDSCard("cloud"));
        scn.MoveCardsToLocation(warRoom, luke, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("cloud"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.DrainLSForcePileTo(0);
        scn.LSPlayCard(combo, "Relocate");
        // Leia has no related interior mobile site
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.LSChooseCard(luke);
        assertTrue(scn.LSHasCardChoicesAvailable(corridor, scn.GetLSCard("core")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("cloud")));
        scn.LSChooseCard(corridor);
        scn.PassAllResponses();
        assertAtLocation(corridor, luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, combo);
    }

    @Test
    public void PathOfLeastResistanceAndRevealedDoesNotRelocateFromExteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("combo")));
    }
}
