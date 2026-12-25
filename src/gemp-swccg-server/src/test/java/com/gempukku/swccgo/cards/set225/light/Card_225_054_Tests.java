package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** New Leadership Is Needed */
public class Card_225_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "225_54"); // New Leadership Is Needed
                    put("objective", "12_88"); // Plead My Case To The Senate
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("coruscant", "12_73"); // Coruscant
                    put("epic", "225_47"); // How Liberty Dies
                    put("guard", "12_3"); // Coruscant Guard
                    put("e1", "11_17"); // Don't Do That Again
                    put("e2", "11_18"); // Great Shot, Kid!
                    put("e3", "11_21"); // The Camp
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DoNothingSetup, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NewLeadershipIsNeededStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("New Leadership Is Needed", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game; the player makes each starting choice in the given order and both decline everything else. */
    private void StartGameChoosing(VirtualTableScenario scn, String player, PhysicalCardImpl... choices) {
        scn.StartGame();
        for (var card : choices) {
            while (!(scn.GetDecidingPlayer().equals(player) && scn.HasCardChoiceAvailable(player, card)))
                scn.PlayerPass(scn.GetDecidingPlayer());
            scn.ChooseCardBPFromSelection(player, card);
        }
        while (!scn.GetCurrentDecision().getText().contains("Activate"))
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test

    public void NewLeadershipIsNeededStartingDeploysEpicEventAndTwoEffectsAndReturnsToHand() {

        var scn = GetScenario();
        StartGameChoosing(scn, scn.LS, scn.GetLSCard("card"), scn.GetLSCard("e1"), scn.GetLSCard("e2"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("senate"), scn.GetLSCard("epic")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("e1"), scn.GetLSCard("e2"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("e3").getZone());
        assertInHand(scn.GetLSCard("card"));
    }

    @Test
    public void NewLeadershipIsNeededLostTakesCoruscantGuardIntoHandFromReserveDeck() {
        var scn = GetScenario();
        StartGameChoosing(scn, scn.LS);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("e3"), scn.GetLSCard("guard"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Take Coruscant Guard");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("guard"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("guard"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }
}
