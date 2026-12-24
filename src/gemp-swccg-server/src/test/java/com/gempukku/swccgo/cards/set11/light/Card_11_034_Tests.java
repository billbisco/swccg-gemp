package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Entering The Arena */
public class Card_11_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("enteringTheArena", "11_34");
                    put("bay", "11_45"); // Podracer Bay
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                }},
                20, 20,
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
    public void EnteringTheArenaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("enteringTheArena").getBlueprint();
        
        assertEquals("Entering The Arena", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EnteringTheArenaTakesPodracerBayIntoHandOncePerGame() {
        var scn = GetScenario();
        var enteringTheArena = scn.GetLSCard("enteringTheArena");
        var bay = scn.GetLSCard("bay");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(enteringTheArena);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(bay, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(enteringTheArena);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(bay));
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertInHand(bay);
        assertInZone(Zone.USED_PILE, enteringTheArena);
        scn.MoveCardsToLSHand(enteringTheArena);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardPlayAvailable(enteringTheArena));
    }

    @Test
    public void EnteringTheArenaAddsOneBattleDestinyDuringABattleAtPodracerBay() {
        var scn = GetScenario();
        var enteringTheArena = scn.GetLSCard("enteringTheArena");
        var bay = scn.GetLSCard("bay");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSHand(enteringTheArena);
        scn.MoveCardsToLocation(bay, luke, storm);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(bay);
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int draws = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(enteringTheArena, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, enteringTheArena);
    }

    @Test
    public void EnteringTheArenaMayNotAddBattleDestinyElsewhere() {
        var scn = GetScenario();
        var enteringTheArena = scn.GetLSCard("enteringTheArena");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(enteringTheArena);
        scn.MoveCardsToLocation(dstart, luke, storm);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(scn.LSCardPlayAvailable(enteringTheArena, "Add one battle destiny"));
    }
}
