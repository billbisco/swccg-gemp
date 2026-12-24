package com.gempukku.swccgo.cards.set11.light;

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

/** Jedi Escape */
public class Card_11_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_36"); // Jedi Escape
                    put("mace", "12_13"); // Mace Windu
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("maul", "11_55"); // Darth Maul
                    put("dining", "5_168"); // Cloud City: Dining Room
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JediEscapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jedi Escape", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Maul has just initiated a duel against Mace Windu, who is with Leia and Luke next to the Dining Room; Light has the given amount of Force. */
    private VirtualTableScenario GetDuelInitiated(int force) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("mace"), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("maul"), "Duel");
        scn.DSChooseCard(scn.GetLSCard("mace"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        return scn;
    }

    /** You cancel the duel and are asked whether to relocate characters. */
    private VirtualTableScenario GetDuelCanceled() {
        var scn = GetDuelInitiated(1);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSExpectDecision("relocate characters");
        assertEquals(0, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void JediEscapeCancelsDuelForOneForceAndRelocatesAnyNumberOfYourCharactersToAdjacentSite() {
        var scn = GetDuelCanceled();
        scn.LSChooseYes();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("mace"), scn.GetLSCard("leia"), scn.GetLSCard("luke")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("maul")));
        scn.LSChooseCards(scn.GetLSCard("mace"), scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dining"), scn.GetLSCard("mace"), scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("maul"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void JediEscapeMayCancelDuelWithoutRelocatingAnybody() {
        var scn = GetDuelCanceled();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mace"), scn.GetLSCard("leia"), scn.GetDSCard("maul"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void JediEscapeRequiresOneForce() {
        var scn = GetDuelInitiated(0);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
