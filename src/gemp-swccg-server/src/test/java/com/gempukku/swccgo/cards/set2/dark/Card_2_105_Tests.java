package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tech Mo'r */
public class Card_2_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("figrin", "1_9"); // Figrin D'an
                    put("doikk", "2_7"); // Doikk Na'ts
                }},
                new HashMap<>() {{
                    put("card", "2_105"); // Tech Mo'r
                    put("box", "1_262"); // Ommni Box
                    put("barquin", "7_166"); // Barquin D'an
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TechMorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tech Mo'r", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.BITH, card.getSpecies());
    }

    /** Dark Side shuffles its Reserve Deck with Ommni Box. */
    private void PlayOmmniBox(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("box"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("box"));
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
    }

    @Test

    public void TechMorPeeksAtOneCardForEachOtherMusicianAtSameSiteAfterUsingOmmniBoxAndMayReshuffle() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("barquin"), scn.GetDSCard("trooper"), scn.GetLSCard("figrin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("doikk"));
        PlayOmmniBox(scn);
        PassUntilActionAvailable(scn, scn.DS, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Peek at top");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetBPChoices().size());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSExpectDecision("re-shuffle");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void TechMorMayNotPeekWithoutOtherMusicianAtSameSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("doikk"));
        PlayOmmniBox(scn);
        while (scn.GetCurrentDecision().getText().contains("Optional responses")) {
            assertFalse(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
