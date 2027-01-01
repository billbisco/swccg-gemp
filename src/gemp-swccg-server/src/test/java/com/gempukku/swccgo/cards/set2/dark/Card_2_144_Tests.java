package com.gempukku.swccgo.cards.set2.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Death Star: Conference Room */
public class Card_2_144_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("room", "2_144"); // Death Star: Conference Room
                    put("deathstar", "2_143"); // Death Star
                    put("laser", "2_161"); // Superlaser
                    put("ignition", "2_130"); // Commence Primary Ignition
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                    put("core", "1_283"); // Death Star: Central Core
                    put("tatooine", "1_289"); // Tatooine
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarConferenceRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("room").getBlueprint();

        assertEquals("Death Star: Conference Room", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarConferenceRoomAddsOneToLightSideForceDrainIfLightSideControls() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("room"));
        scn.MoveCardsToLocation(scn.GetDSCard("room"), scn.GetLSCard("trooper"));
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("room"), scn.LS), scn.epsilon);
    }

    /** The superlaser fires at Tatooine (one site) with total 7 + two or three Death Star sites - 1. */
    private VirtualTableScenario GetIgnition(String occupant) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : new String[] {"tatooine", "deathstar", "room", "corridor"}) scn.MoveLocationToTable(scn.GetDSCard(name));
        if (occupant.equals("trooper")) {
            scn.MoveLocationToTable(scn.GetDSCard("core"));
            scn.MoveLocationToTable(scn.GetDSCard("bay"));
            scn.MoveCardsToLocation(scn.GetDSCard("room"), scn.GetLSCard("trooper"));
        }
        else scn.MoveCardsToLocation(scn.GetDSCard("room"), scn.GetDSCard(occupant));
        scn.AttachCardsTo(scn.GetDSCard("deathstar"), scn.GetDSCard("laser"));
        scn.GetDSCard("deathstar").setSystemOrbited("Tatooine");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        return scn;
    }

    private boolean PassUntilOffered(VirtualTableScenario scn, String player) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.DecisionAvailable(player, "esponses") && scn.ActionAvailable(player, scn.GetDSCard("room"), "Commence Primary Ignition total")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void DeathStarConferenceRoomDoesNotLetDarkSideAddOneWithoutLeaderHere() {
        var scn = GetIgnition("stormtrooper");
        assertFalse(PassUntilOffered(scn, scn.DS));
        assertFalse(scn.GetDSCard("tatooine").isBlownAway());
    }
    @Test
    public void DeathStarConferenceRoomLetsLightSideSubtractOneIfLightSideControls() {
        var scn = GetIgnition("trooper");
        assertTrue(PassUntilOffered(scn, scn.LS));
        scn.LSUseCardAction(scn.GetDSCard("room"), "Subtract 1");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("tatooine").isBlownAway());
    }

    @Test
    public void DeathStarConferenceRoomMayBeDeclinedByLightSide() {
        var scn = GetIgnition("trooper");
        assertTrue(PassUntilOffered(scn, scn.LS));
        scn.PassAllResponses();
        scn.LSChoose("X: 1");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tatooine").isBlownAway());
    }

    @Test
    public void DeathStarConferenceRoomLetsDarkSideAddOneToCommencePrimaryIgnitionWithLeaderHere() {
        var scn = GetIgnition("tarkin");
        assertTrue(PassUntilOffered(scn, scn.DS));
        scn.DSUseCardAction(scn.GetDSCard("room"), "Add 1");
        scn.PassAllResponsesUntil("Choose value for Z");
        scn.LSChoose("X: 1");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tatooine").isBlownAway());
    }
}
