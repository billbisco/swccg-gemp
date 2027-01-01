package com.gempukku.swccgo.cards.set219.dark;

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
import static org.junit.Assert.assertTrue;

/** History, Philosophy, And Art */
public class Card_219_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("art1", "1_28"); // Rebel Trooper
                    put("art2", "2_58"); // Wookiee Roar
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "219_9"); // History, Philosophy, And Art
                    put("collection", "219_20"); // Thrawn's Art Collection
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("interrupt", "1_262"); // Ommni Box
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, OutsideOfDeck(),
                VirtualTableScenario.Open);
    }

    /** Cards that are outside the deck when the game starts. */
    private static StartingSetup OutsideOfDeck() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "219_1"); // A Great Tactician Creates Plans
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void HistoryPhilosophyAndArtStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("History, Philosophy, And Art", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A battle at the Dark Side starting location with two artwork cards on table. */
    private VirtualTableScenario GetToTable() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("collection"));
        scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSCard("art1"), scn.GetLSCard("art2"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSCard("interrupt"));
        scn.EnsureDSForcePile(3);
        return scn;
    }

    @Test
    public void HistoryPhilosophyAndArtUsedAddsOneToYourTotalBattleDestinyForEachArtworkCard() {
        var scn = GetToTable();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 2, scn.GetDSTotalDestiny());
    }

    @Test
    public void HistoryPhilosophyAndArtLostTakesInterruptIntoHandFromLostPileWhenObjectiveStudiesInterrupt() {
        var scn = GetToTable();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("objective"));
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("objective"), true);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntilActionAvailable(scn, scn.DS, scn.GetDSCard("objective"));
        scn.DSUseCardAction(scn.GetDSCard("objective"));
        scn.DSChooseCard(scn.GetLSCard("art2"));
        PassUntilActionAvailable(scn, scn.DS, scn.GetDSCard("card"));
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("interrupt"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("interrupt"));
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
