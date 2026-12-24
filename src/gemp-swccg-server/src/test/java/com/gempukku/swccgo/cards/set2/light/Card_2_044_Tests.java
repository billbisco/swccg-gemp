package com.gempukku.swccgo.cards.set2.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Alternatives To Fighting */
public class Card_2_044_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alternatives", "2_44"); // Alternatives To Fighting
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("bay327", "1_124"); // Death Star: Docking Bay 327
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("besieged", "2_117"); // Besieged
                    put("deathStar", "2_143"); // Death Star
                    put("beam", "2_115"); // Tractor Beam
                    put("beam327", "2_111"); // Death Star Tractor Beam
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AlternativesToFightingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("alternatives").getBlueprint();

        assertEquals("Alternatives To Fighting", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark initiates a battle at the system, or at a site. */
    private VirtualTableScenario GetBattleScenario(boolean system, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("alternatives"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(force);
        scn.DSInitiateBattle(system ? scn.GetDSCard("tatooine") : scn.GetDSStartingLocation());
        return scn;
    }

    /** The Falcon, with Luke and Leia aboard, is held at Docking Bay 327 or by a Star Destroyer. */
    private VirtualTableScenario GetCapturedScenario(boolean at327) {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.MoveLocationToTable(scn.GetLSCard("bay327"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("luke"));
        scn.BoardAsPassenger(falcon, scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("beam"));
        scn.AttachCardsTo(scn.GetLSCard("bay327"), scn.GetDSCard("beam327"));
        scn.gameState().captureStarship(scn.game(), falcon, at327 ? scn.GetLSCard("bay327") : scn.GetDSCard("destroyer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alternatives"));
        return scn;
    }

    @Test
    public void AlternativesToFightingCancelsBattleJustInitiatedAtSystemForThreeForce() {
        var scn = GetBattleScenario(true, 3);
        assertTrue(scn.IsActiveBattle());
        scn.LSPlayCard(scn.GetLSCard("alternatives"), "Cancel battle");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(0, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("alternatives"));
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
    }

    @Test
    public void AlternativesToFightingDoesNotCancelBattleAtSiteOrWithTwoForce() {
        for (boolean system : new boolean[]{false, true}) {
            var scn = GetBattleScenario(system, system ? 2 : 3);
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("alternatives")));
        }
    }

    @Test
    public void AlternativesToFightingCancelsBesieged() {
        var scn = GetCapturedScenario(false);
        var besieged = scn.GetDSCard("besieged");
        scn.AttachCardsTo(scn.GetLSCard("falcon"), besieged);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("alternatives"), "Cancel");
        scn.LSChooseCard(besieged);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, besieged);
    }

    @Test
    public void AlternativesToFightingCancelsBesiegedBeingPlayed() {
        var scn = GetCapturedScenario(false);
        var besieged = scn.GetDSCard("besieged");
        scn.MoveCardsToDSHand(besieged);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(besieged);
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.LSPlayCard(scn.GetLSCard("alternatives"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, besieged);
    }

    @Test
    public void AlternativesToFightingReleasesAllCharactersFromCapturedStarshipToDockingBay() {
        for (boolean at327 : new boolean[]{false, true}) {
            for (String bay : new String[]{"bay", "bay327"}) {
                var scn = GetCapturedScenario(at327);
                scn.SkipToPhase(Phase.CONTROL);
                scn.DSPass();
                scn.DrainLSForcePileTo(0);
                var site = bay.equals("bay") ? scn.GetDSCard("bay") : scn.GetLSCard("bay327");
                scn.LSPlayCard(scn.GetLSCard("alternatives"), "Relocate");
                scn.LSChooseCard(scn.GetLSCard("falcon"));
                assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("bay"), scn.GetLSCard("bay327")));
                scn.LSChooseCard(site);
                scn.PassAllResponses();
                assertAtLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"));
                assertFalse(scn.IsAboard(scn.GetLSCard("falcon"), scn.GetLSCard("luke")));
                assertTrue(scn.IsCardActive(scn.GetLSCard("luke")));
                // with no characters aboard, Dark steals the starship
                assertEquals(scn.DS, scn.GetLSCard("falcon").getZoneOwner());
            }
        }
    }

    @Test
    public void AlternativesToFightingDoesNotRelocateFromStarshipThatIsNotCaptured() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alternatives"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alternatives")));
    }
}
