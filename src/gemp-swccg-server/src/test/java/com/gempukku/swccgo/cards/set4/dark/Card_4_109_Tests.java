package com.gempukku.swccgo.cards.set4.dark;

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

/** Dragonsnake */
public class Card_4_109_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("swamp", "12_80"); // Naboo: Swamp
                    put("droid", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("ruins", "2_68"); // Yavin 4: Massassi Ruins
                }},
                new HashMap<>() {{
                    put("wet", "8_164"); // Endor: Forest Clearing
                    put("dry", "8_162"); // Endor: Dense Forest
                    put("waters", "2_119"); // Dark Waters
                    put("jungle", "1_298"); // Yavin 4: Jungle
                    put("card", "4_109"); // Dragonsnake
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DragonsnakeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dragonsnake", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The Dragonsnake at the Yavin 4: Jungle defeats R2-D2; the given sites are next to the jungle. */
    private VirtualTableScenario Defeat(String... neighbours) {
        var scn = GetScenario();
        scn.StartGame();
        var jungle = scn.GetDSCard("jungle");
        // The jungle stands second, so that it is next to the other sites
        scn.MoveLocationToTable(scn.GetLSCard(neighbours[0]));
        scn.MoveLocationToTable(jungle);
        if (neighbours.length > 1)
            scn.MoveLocationToTable(scn.GetLSCard(neighbours[1]));
        for (String name : neighbours)
            assertTrue(name, scn.IsAdjacentTo(jungle, scn.GetLSCard(name)));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(jungle, scn.GetDSCard("card"), scn.GetLSCard("droid"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("card"), "attack");
        scn.PassAllResponses();
        // Nobody uses a weapon
        while (scn.GetCurrentDecision().getText().contains("weapons segment"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void DragonsnakeRelocatesADefeatedDroidToAnAdjacentExteriorSite() {
        // The interior war room is no choice, so that only the ruins remain
        var scn = Defeat("ruins", "warroom");
        while (scn.GetCurrentDecision().getText().contains("Optional responses"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertFalse(scn.DecisionAvailable(scn.DS, "Choose site"));
        assertAtLocation(scn.GetLSCard("ruins"), scn.GetLSCard("droid"));
    }

    /** "If there are no adjacent sites to relocate to, droid is lost" (Decipher Glossary Supplement, January 2002). */
    @Test
    public void DragonsnakeDroidIsLostWithoutAnAdjacentExteriorSite() {
        var scn = Defeat("warroom");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("droid").getZone().isInPlay());
    }

    /** "Habitat: swamps, jungles and Dark Waters." */
    @Test
    public void DragonsnakeDeploysToSwampsJunglesAndDarkWaters() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : new String[] {"jungle", "wet", "dry"})
            scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.AttachCardsTo(scn.GetDSCard("wet"), scn.GetDSCard("waters"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("jungle"), scn.GetDSCard("wet"), scn.GetLSCard("swamp")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dry")));
        scn.DSChooseCard(scn.GetDSCard("wet"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("wet"), scn.GetDSCard("card"));
    }
}
