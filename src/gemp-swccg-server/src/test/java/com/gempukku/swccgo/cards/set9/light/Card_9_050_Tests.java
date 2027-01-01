package com.gempukku.swccgo.cards.set9.light;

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

/** Head Back To The Surface */
public class Card_9_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("head", "9_50"); // Head Back To The Surface
                    put("gold1", "1_141"); // Gold 1
                    put("dutch", "1_8"); // Dutch
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("xwing3", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                    put("field", "4_81"); // Asteroid Field
                    put("bespin", "5_76"); // Bespin
                    put("clouds", "5_85"); // Clouds
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("black2", "1_299"); // Black 2
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("cannon", "1_323"); // Turbolaser Battery
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HeadBackToTheSurfaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("head").getBlueprint();

        assertEquals("Head Back To The Surface", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Gold 1 (piloted by Dutch unless stated) and a TIE Fighter at a sector, on Light's turn in the move phase. */
    private VirtualTableScenario GetSectorScenario(boolean asteroids, String own, String opponents) {
        var scn = GetScenario();
        var sector = scn.GetLSCard(asteroids ? "field" : "clouds");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(asteroids ? "tatooine" : "bespin"));
        scn.MoveLocationToTable(sector);
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(sector, scn.GetLSCard(own), scn.GetDSCard(opponents));
        if (own.equals("gold1"))
            scn.BoardAsPilot(scn.GetLSCard("gold1"), scn.GetLSCard("dutch"));
        scn.MoveCardsToLSHand(scn.GetLSCard("head"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void HeadBackToTheSurfaceRelocatesBothStarfightersToRelatedSystemForFree() {
        var scn = GetSectorScenario(true, "gold1", "tie");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("head"), "Relocate");
        scn.LSChooseCard(scn.GetLSCard("gold1"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("gold1"), scn.GetDSCard("tie"));
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("head"));
    }

    @Test
    public void HeadBackToTheSurfaceRelocatesOnlyUniqueAndPilotedStarfightersAtNonCloudSectors() {
        //test1: a cloud sector
        //test2: your starfighter is not unique
        //test3: the opponent's starfighter is not piloted
        //test4: the opponent's starship is a capital starship
        for (int test = 1; test <= 4; ++test) {
            var scn = GetSectorScenario(test != 1, test == 2 ? "xwing" : "gold1", test == 3 ? "black2" : test == 4 ? "destroyer" : "tie");
            assertTrue(scn.AwaitingLSMovePhaseActions());
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("head")));
        }
    }

    @Test
    public void HeadBackToTheSurfaceRelocatesOnlyInYourMovePhase() {
        var scn = GetSectorScenario(true, "gold1", "tie");
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("head")));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("head")));
    }

    @Test
    public void HeadBackToTheSurfaceLetsWeaponsTargetOnlyTheChosenStarfighterForRestOfBattle() {
        //test1: without the Interrupt, Dark may choose among the starfighters
        //test2: with it, only the chosen one is a target
        for (boolean played : new boolean[]{false, true}) {
            var scn = GetScenario();
            var tatooine = scn.GetLSCard("tatooine");
            var xwing = scn.GetLSCard("xwing");
            var destroyer = scn.GetDSCard("destroyer");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, xwing, scn.GetLSCard("xwing2"), scn.GetLSCard("xwing3"), destroyer);
            scn.AttachCardsTo(destroyer, scn.GetDSCard("cannon"));
            scn.MoveCardsToLSHand(scn.GetLSCard("head"));
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(tatooine);
            scn.PassAllResponses();
            if (!played) {
                scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
                assertTrue(scn.DSHasCardChoicesAvailable(xwing, scn.GetLSCard("xwing2"), scn.GetLSCard("xwing3")));
            }
            else {
                scn.DSPass();
                scn.LSPlayCard(scn.GetLSCard("head"), "Prevent");
                scn.LSChooseCard(xwing);
                scn.PassAllResponses();
                scn.PrepareDSDestiny(7);
                scn.PrepareDSDestiny(7);
                scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
                assertEquals(1, scn.DSGetCardChoiceCount());
                scn.DSChooseCard(xwing);
                scn.PassAllResponses();
                assertTrue(xwing.isHit());
                assertFalse(scn.GetLSCard("xwing2").isHit());
                assertFalse(scn.GetLSCard("xwing3").isHit());
            }
        }
    }
}
