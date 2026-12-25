package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("opee", "13_36");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "13_60");
                    put("vader", "1_168");
                    put("seven", "8_120");
                    put("two", "216_1");
                }},
                15, 15,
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
    public void ColoClawFishDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ColoClawFishDarkCancelsOpeeSeaKiller() {
        var scn = GetScenario();
        var opee = scn.GetLSCard("opee");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(opee);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSPlayCard(opee);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, opee);
    }

    @Test
    public void ColoClawFishDarkPlacesOneCardFromHandFaceUpHere() {
        var scn = GetScenario();
        //test1: stacked face up
        //test2: not while a card is here
        var fish = scn.GetDSCard("card");
        var seven = scn.GetDSCard("seven");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(fish);
        scn.MoveCardsToDSHand(seven, scn.GetDSCard("two"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(fish);
        scn.DSChooseCard(seven);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(fish, seven)); //test1
        assertEquals(Zone.STACKED, seven.getZone());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(fish)); //test2
    }

    /** Passes responses until the player may play the card (or use its text). */
    private void PassUntilDSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !(scn.DSGetDecision() instanceof CardActionSelectionDecision && scn.DSCardActionAvailable(card)); ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(card));
    }

    /** Vader (+1 to each battle destiny) draws destiny 2 while a destiny 7 card is on Colo Claw Fish. */
    private void DrawTwoWithSevenHere(VirtualTableScenario scn) {
        var fish = scn.GetDSCard("card");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(fish);
        scn.StackCardsOn(fish, scn.GetDSCard("seven"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("two"));
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        PassUntilDSMayPlay(scn, fish);
    }

    @Test
    public void ColoClawFishDarkExchangesJustDrawnBattleDestinyOnce() {
        var scn = GetScenario();
        //test1: the 7 counts as the draw and the 2 is now here
        //test2: not offered again for the same draw
        var fish = scn.GetDSCard("card");
        DrawTwoWithSevenHere(scn);
        scn.DSUseCardAction(fish);
        for (int i = 0; i < 20 && scn.GetDSTotalDestiny() == 0; ++i) {
            assertFalse(scn.DSGetDecision() instanceof CardActionSelectionDecision && scn.DSCardActionAvailable(fish)); //test2
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(8, scn.GetDSTotalDestiny()); //test1
        assertTrue(scn.IsStackedOn(fish, scn.GetDSCard("two"))); //test1
    }

    @Test
    public void ColoClawFishDarkLeavesDestinyAloneWhenDeclined() {
        var scn = GetScenario();
        DrawTwoWithSevenHere(scn);
        for (int i = 0; i < 20 && scn.GetDSTotalDestiny() == 0; ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(3, scn.GetDSTotalDestiny());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("seven")));
    }
}
