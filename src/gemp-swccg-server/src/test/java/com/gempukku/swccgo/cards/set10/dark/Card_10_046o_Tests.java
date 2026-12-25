package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_046o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bith", "1_115");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("combo", "10_46o");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void SenseAndUncertainIsTheFuturePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Sense & Uncertain Is The Future", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Light Side plays The Bith Shuffle and Dark Side draws this destiny to cancel it with Darth Vader, ability 6. */
    private void SenseWithDestiny(VirtualTableScenario scn, int destiny) {
        var combo = scn.GetDSCard("combo");
        var vader = scn.GetDSCard("vader");
        var bith = scn.GetLSCard("bith");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(bith);
        scn.MoveCardsToDSHand(combo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(bith);
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        assertTrue(Offered(scn, VirtualTableScenario.DS, combo));
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(combo);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
    }

    @Test
    public void SenseAndUncertainIsTheFuturePrintedUsedCancelsInterruptWithDestinyLessThanAbility() {
        var scn = GetScenario();
        //test1: destiny 5 against ability 6; both cards leave play
        var combo = scn.GetDSCard("combo");
        var bith = scn.GetLSCard("bith");
        SenseWithDestiny(scn, 5);
        assertInZone(Zone.LOST_PILE, bith); //test1
        assertInZone(Zone.USED_PILE, combo); //test1
    }

    @Test
    public void SenseAndUncertainIsTheFuturePrintedUsedDoesNotCancelInterruptWithDestinyEqualToAbility() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var bith = scn.GetLSCard("bith");
        SenseWithDestiny(scn, 6);
        assertInZone(Zone.USED_PILE, bith);
        assertInZone(Zone.USED_PILE, combo);
    }

    /** Dark Side uses the LOST function; Light Side has the given number of cards in hand, Dark Side two others. */
    private void Redraw(VirtualTableScenario scn, int darkHand) {
        var combo = scn.GetDSCard("combo");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(combo, trooper, trooper2);
        if (darkHand > 0)
            scn.MoveCardsToLSHand(rebel, rebel2);
        scn.MoveCardsToTopOfDSUsedPile(trooper3);
        scn.EnsureDSForcePile(3);
        scn.DSPass();
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(combo);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, combo);
        assertFalse(scn.GetDSUsedPile().contains(trooper3));
        assertEquals(2, scn.GetDSHandCount());
        assertEquals(darkHand, scn.GetLSHandCount());
    }

    @Test
    public void SenseAndUncertainIsTheFuturePrintedLostMakesEachPlayerRedrawHandForThreeForce() {
        var scn = GetScenario();
        Redraw(scn, 2);
    }

    @Test
    public void SenseAndUncertainIsTheFuturePrintedLostMayBePlayedWhenOpponentHasNoHand() {
        var scn = GetScenario();
        Redraw(scn, 0);
    }

    @Test
    public void SenseAndUncertainIsTheFuturePrintedLostMayNotBePlayedWithTwoForce() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(combo));
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(combo));
    }
}
