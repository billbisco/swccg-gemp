package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Admiral Kilian */
public class Card_217_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kilian", "217_26");
                    put("luke", "1_19"); // Luke Skywalker
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                    put("cruiser2", "9_79"); // Mon Calamari Star Cruiser
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer3", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer4", "1_302"); // Imperial-Class Star Destroyer
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("endor", "8_157"); // Endor
                    put("forest", "8_162"); // Endor: Dense Forest
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralKilianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kilian").getBlueprint();

        assertEquals("Admiral Kilian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ADMIRAL);
        }});
    }

    /** Kilian pilots a Star Cruiser with Luke aboard at Tatooine, and it is forfeited; Light may respond. */
    private VirtualTableScenario GetForfeitScenario() {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"), scn.GetLSCard("cruiser"));
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetDSCard("destroyer3"), scn.GetDSCard("destroyer4"), scn.GetLSCard("cruiser2"));
        scn.BoardAsPilot(scn.GetLSCard("cruiser"), scn.GetLSCard("kilian"));
        scn.BoardAsPassenger(scn.GetLSCard("cruiser"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        forfeit(scn, tatooine, "cruiser");
        return scn;
    }

    private void forfeit(VirtualTableScenario scn, PhysicalCardImpl system, String cruiser) {
        scn.DSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard(cruiser));
        scn.LSChooseYes();
    }

    /** Is Kilian's relocation offered now that the Star Cruiser is about to be forfeited? */
    private boolean mayRelocate(VirtualTableScenario scn) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("kilian"), "Relocate characters");
    }

    @Test
    public void AdmiralKilianMayRelocateCharactersAboardToRelatedExteriorSiteOncePerGame() {
        var scn = GetForfeitScenario();
        var kilian = scn.GetLSCard("kilian");
        assertTrue(mayRelocate(scn));
        scn.LSUseCardAction(kilian, "Relocate characters");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("bay")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("forest")));
        scn.LSChooseCard(scn.GetDSCard("bay"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), kilian, scn.GetLSCard("luke"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("cruiser"));

        // a second Star Cruiser is forfeited on the next turn
        scn.BoardAsPilot(scn.GetLSCard("cruiser2"), kilian);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.BATTLE);
        forfeit(scn, scn.GetDSCard("endor"), "cruiser2");
        assertFalse(mayRelocate(scn));
    }

    @Test
    public void AdmiralKilianMayDeclineToRelocate() {
        var scn = GetForfeitScenario();
        assertTrue(mayRelocate(scn));
        scn.LSPass();
        scn.PassAllResponses();
        assertNotAtLocation(scn.GetDSCard("bay"), scn.GetLSCard("kilian"));
    }
}
