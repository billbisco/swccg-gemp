package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("operative", "7_1");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("leave", "9_128");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LeaveThemToMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("leave").getBlueprint();

        assertEquals("Leave Them To Me", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void LeaveThemToMeMayBePlacedOutOfPlayToRetrieveOneForceAtAnyTime() {
        var scn = GetScenario();
        var leave = scn.GetDSCard("leave");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(leave);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetTopOfDSReserveDeck());
        scn.MoveCardsToTopOfDSLostPile(scn.GetTopOfDSReserveDeck());
        scn.DSUseCardAction(leave, "Place out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, leave);
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void LeaveThemToMeDoesNotAffectOperativesWithoutSubjugatedPlanet() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var leave = scn.GetDSCard("leave");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(leave);
        scn.MoveCardsToLocation(dsSite, trooper, operative);
        assertEquals(3, scn.GetForfeit(operative));
    }

    @Test
    public void LeaveThemToMeOccupyingSubjugatedPlanetMakesOperativesForfeitZero() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var luke = scn.GetLSCard("luke");
        var leave = scn.GetDSCard("leave");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: operatives; test2: not other characters
        scn.MoveCardsToDSSideOfTable(leave);
        scn.MoveCardsToLocation(lsSite, operative, luke);
        scn.gameState().setSubjugatedPlanet("Tatooine");
        assertEquals(3, scn.GetForfeit(operative));
        scn.MoveCardsToLocation(dsSite, trooper);
        assertEquals(0, scn.GetForfeit(operative)); //test1
        assertEquals(7, scn.GetForfeit(luke)); //test2
    }
}
