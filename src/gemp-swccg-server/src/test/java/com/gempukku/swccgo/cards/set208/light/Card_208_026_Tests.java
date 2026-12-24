package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_208_026_Tests {
    /** The Objective and the cards it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "208_26"); // Yavin 4 Base Operations
                put("yavin", "1_135"); // Yavin 4
                put("warRoom", "208_24"); // Yavin 4: Massassi War Room
                put("restore", "208_17"); // Restore Freedom To The Galaxy
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 20 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.LSDecisionAvailable("Restore Freedom")) {
                    scn.LSChooseCard(scn.GetLSCard("restore"));
                } else if (scn.LSDecisionAvailable("On which side")) {
                    scn.LSChoose("Left");
                } else {
                    scn.PassResponses();
                }
            }
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("endor", "8_68"); // Endor
                    put("alderaan", "1_121"); // Alderaan, no battleground
                    put("ruins", "209_28"); // Yavin 4: Massassi Ruins
                    put("red8", "200_66"); // Red 8, a piloted unique snub fighter
                    put("red1", "1_144"); // Red 1, a unique snub fighter without pilot
                    put("xwing", "1_146"); // X-wing, not unique
                    put("leader", "1_29"); // Red Leader
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("trooper", "1_28"); // Rebel Trooper
                    put("fourth", "15_18"); // Young Skywalker
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett
                    put("guard", "15_161"); // Emperor's Royal Guard
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Yavin4BaseOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();
        assertEquals("Yavin 4 Base Operations", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void Yavin4BaseOperationsBackStatsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceFourRebels(scn);
        var card = scn.GetLSCard("objective").getBlueprint();
        assertEquals("The Time To Fight Is Now", card.getTitle());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_8);
        }});
    }

    @Test
    public void Yavin4BaseOperationsDeploysYavinWarRoomAndEpicEvent() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("yavin"), scn.GetLSCard("warRoom"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"), scn.GetLSCard("restore"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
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
    public void Yavin4BaseOperationsDeploysBattlegroundSystemForOneForceOncePerTurn() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var endor = scn.GetLSCard("endor");
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToBottomOfLSReserveDeck(endor, scn.GetLSCard("alderaan"), scn.GetLSCard("ruins"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Deploy battleground system from Reserve Deck");
        scn.PassForceUseResponses();
        assertTrue(LSMayChoose(scn, endor));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("alderaan")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("ruins")));
        scn.LSChooseCard(endor);
        for (int i = 0; i < 3 && scn.LSDecisionAvailable("side"); ++i)
            scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, endor);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    private void PlaceFourRebels(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("wedge"), scn.GetLSCard("solo"), scn.GetLSCard("ben"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void Yavin4BaseOperationsNeedsFourRebelsToFlip() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("wedge"), scn.GetLSCard("solo"), scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("objective").isFlipped());
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void Yavin4BaseOperationsFlipsWhenRebelsControlTwoBattlegroundSystems() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("leader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("objective").isFlipped());
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("objective").isFlipped()); // no Rebel at Endor
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void Yavin4BaseOperationsBackFlipsBackWithoutFourRebelsOrTwoOccupiedBattlegrounds() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceFourRebels(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("red8"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped()); // three Rebels, but two battlegrounds occupied
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    /** Light Side's total power in a battle at this site, with these starships at Yavin 4 and the Objective flipped. */
    private int TotalPowerAt(String site, String... starships) {
        var scn = GetScenario();
        scn.StartGame();
        PlaceFourRebels(scn);
        var ruins = scn.GetLSCard("ruins");
        scn.MoveLocationToTable(ruins, scn.gameState().getLocationPlacement(scn.game(), ruins, "Yavin 4", null).getFirst());
        var location = site.equals("ruins") ? ruins : scn.GetDSStartingLocation();
        for (String starship : starships)
            scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard(starship));
        scn.MoveCardsToLocation(location, scn.GetLSCard("fourth"), scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(location);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn.GetLSTotalPower();
    }

    @Test
    public void Yavin4BaseOperationsBackAddsTwoToTotalPowerForEachPilotedUniqueSnubFighterAtRelatedSystem() {
        assertEquals(3, TotalPowerAt("ruins"));
        // the Yavin 4 system also adds 1 for each of your starships there
        assertEquals(3 + 1, TotalPowerAt("ruins", "xwing"));
        assertEquals(3 + 1 + 2, TotalPowerAt("ruins", "red8"));
        assertEquals(3 + 3 + 2, TotalPowerAt("ruins", "red8", "red1", "xwing"));
        assertEquals(3, TotalPowerAt("market", "red8"));
    }

    @Test
    public void Yavin4BaseOperationsBackRetrievesForceOnceDuringDrawPhaseWithLiberatedSystem() {
        for (boolean liberated : new boolean[] {true, false}) {
            var scn = GetScenario();
            var objective = scn.GetLSCard("objective");
            scn.StartGame();
            PlaceFourRebels(scn);
            if (liberated)
                scn.StackCardsFaceDownOn(scn.GetLSCard("yavin"), scn.GetDSCard("guard"));
            if (liberated)
                scn.GetDSCard("guard").setLiberationCard(true);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("red1"), scn.GetLSCard("xwing"));
            scn.SkipToLSTurn(Phase.MOVE);
            assertFalse(scn.LSCardActionAvailable(objective));
            scn.SkipToPhase(Phase.DRAW);
            assertEquals(liberated, scn.LSCardActionAvailable(objective, "Retrieve 1 Force"));
            if (liberated) {
                int lost = scn.GetLSLostPileCount();
                scn.LSUseCardAction(objective, "Retrieve 1 Force");
                scn.LSChooseCard(scn.GetLSCard("red1"));
                scn.PassAllResponses();
                assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("red1"));
                assertEquals(lost - 2, scn.GetLSLostPileCount());
                scn.DSPass();
                assertFalse(scn.LSCardActionAvailable(objective));
            }
        }
    }
}
