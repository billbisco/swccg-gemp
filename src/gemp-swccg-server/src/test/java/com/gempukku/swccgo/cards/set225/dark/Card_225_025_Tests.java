package com.gempukku.swccgo.cards.set225.dark;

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

/** No Civility, Only Politics */
public class Card_225_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "225_25"); // No Civility, Only Politics
                    put("objective", "12_179"); // My Lord, Is That Legal?
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("coruscant", "12_165"); // Coruscant
                    put("epic", "225_36"); // With Thunderous Applause
                    put("guard", "12_100"); // Coruscant Guard
                    put("e1", "11_68"); // A Million Voices Crying Out
                    put("e2", "11_69"); // Fanfare
                    put("e3", "11_70"); // His Name Is Anakin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DoNothingSetup,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NoCivilityOnlyPoliticsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("No Civility, Only Politics", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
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

    public void NoCivilityOnlyPoliticsStartingDeploysEpicEventAndTwoEffectsAndReturnsToHand() {

        var scn = GetScenario();
        StartGameChoosing(scn, scn.DS, scn.GetDSCard("card"), scn.GetDSCard("e1"), scn.GetDSCard("e2"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("senate"), scn.GetDSCard("epic")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("e1"), scn.GetDSCard("e2"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("e3").getZone());
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void NoCivilityOnlyPoliticsLostTakesCoruscantGuardIntoHandFromReserveDeck() {
        var scn = GetScenario();
        StartGameChoosing(scn, scn.DS);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("e3"), scn.GetDSCard("guard"));
        scn.DSPlayCard(scn.GetDSCard("card"), "Take Coruscant Guard");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("guard"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("guard"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }
}
