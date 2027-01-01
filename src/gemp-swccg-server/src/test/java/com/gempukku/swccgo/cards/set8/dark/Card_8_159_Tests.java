package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Endor: Back Door (Dark) */
public class Card_8_159_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("bunker", "8_160"); // Endor: Bunker
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_159"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorBackDoorDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starting-location").getBlueprint();

        assertEquals("Endor: Back Door", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EndorBackDoorDarkHasTheseForceIcons() {
        var scn = GetScenario();
        var location = scn.GetDSCard("starting-location");
        scn.StartGame();
        assertEquals(2, scn.GetLSIconsOnLocation(location));
        assertEquals(2, scn.GetDSIconsOnLocation(location));
    }

    private VirtualTableScenario GetStartedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        return scn;
    }

    @Test
    public void BackDoorDarkSideMayMoveToAndFromBunkerDuringOwnMovePhase() {
        var scn = GetStartedScenario();
        var door = scn.GetDSStartingLocation();
        var bunker = scn.GetDSCard("bunker");
        var vader = scn.GetDSCard("vader");
        var motti = scn.GetDSCard("motti");
        scn.MoveCardsToLocation(door, vader, scn.GetLSCard("han")); // Dark Side need not control
        scn.MoveCardsToLocation(bunker, motti);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(door));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(door, "Move from here to Bunker");
        scn.DSChooseCard(door);
        scn.DSChooseCard(bunker);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(bunker, vader);
        scn.LSPass();
        scn.DSUseCardAction(door, "Move from Bunker to here");
        scn.DSChooseCard(bunker);
        scn.DSChooseCard(door);
        scn.DSChooseCard(motti);
        scn.PassAllResponses();
        assertAtLocation(door, motti);
    }

    private boolean LightMayMove(boolean controlled, String action) {
        var scn = GetStartedScenario();
        var door = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(door, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("leia"));
        if (!controlled)
            scn.MoveCardsToLocation(door, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(4);
        return scn.LSCardActionAvailable(door, action);
    }

    @Test
    public void BackDoorLightSideMayMoveToAndFromBunkerOnlyWhileControllingBackDoor() {
        assertTrue(LightMayMove(true, "Move from here to Bunker"));
        assertTrue(LightMayMove(true, "Move from Bunker to here"));
        assertFalse(LightMayMove(false, "Move from here to Bunker"));
        assertFalse(LightMayMove(false, "Move from Bunker to here"));
    }

    @Test
    public void BackDoorLightSideMovesItsCharacter() {
        var scn = GetStartedScenario();
        var door = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(door, scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(4);
        scn.LSUseCardAction(door, "Move from here to Bunker");
        scn.LSChooseCard(door);
        scn.LSChooseCard(scn.GetDSCard("bunker"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bunker"), scn.GetLSCard("han"));
    }
}
