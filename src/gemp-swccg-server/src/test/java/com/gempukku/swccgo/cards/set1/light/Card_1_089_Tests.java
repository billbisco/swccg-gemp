package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("compactor", "1_125");
                    put("control", "1_123");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("card", "1_89");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void IntoTheGarbageChuteFlyboyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Into The Garbage Chute, Flyboy", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
    }


    private void battleAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
    }

    @Test
    public void IntoTheGarbageChuteFlyboyMovesAllYourCharactersToTrashCompactorForFreeAndCancelsTheBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        battleAt(scn, scn.GetLSCard("control"));
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("compactor"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSCard("control"), scn.GetDSCard("vader"));
        assertFalse(scn.IsActiveBattle());
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void IntoTheGarbageChuteFlyboyNeedsTrashCompactorOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        battleAt(scn, scn.GetLSCard("control"));
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("card")));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void IntoTheGarbageChuteFlyboyDoesNotPlayForBattleOutsideTheDeathStar() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        battleAt(scn, scn.GetDSStartingLocation());
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("card")));
    }

    @Test
    public void IntoTheGarbageChuteFlyboyDoesNotPlayForBattleAtTrashCompactorItself() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        battleAt(scn, scn.GetLSCard("compactor"));
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("card")));
    }
    /** Passes responses until the player is offered an action of the card, and returns if that happened. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, null)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
