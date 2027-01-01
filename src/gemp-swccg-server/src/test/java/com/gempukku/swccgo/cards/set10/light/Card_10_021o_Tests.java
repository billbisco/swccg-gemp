package com.gempukku.swccgo.cards.set10.light;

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

public class Card_10_021o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "10_21o");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                }},
                new HashMap<>() {{
                    put("ommni", "1_262");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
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
    public void SenseAndRecoilInFearPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals("Sense & Recoil In Fear", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Dark Side plays Ommni Box and Light Side draws this destiny to cancel it with Luke Skywalker, ability 4. */
    private void SenseWithDestiny(VirtualTableScenario scn, int destiny) {
        var combo = scn.GetLSCard("combo");
        var luke = scn.GetLSCard("luke");
        var ommni = scn.GetDSCard("ommni");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(ommni);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(ommni);
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
        assertTrue(Offered(scn, VirtualTableScenario.LS, combo));
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(combo);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
    }

    @Test
    public void SenseAndRecoilInFearPrintedUsedCancelsInterruptWithDestinyLessThanAbility() {
        var scn = GetScenario();
        //test1: destiny 3 against ability 4; both cards leave play
        var combo = scn.GetLSCard("combo");
        var ommni = scn.GetDSCard("ommni");
        SenseWithDestiny(scn, 3);
        assertInZone(Zone.LOST_PILE, ommni); //test1
        assertInZone(Zone.USED_PILE, combo); //test1
    }

    @Test
    public void SenseAndRecoilInFearPrintedUsedDoesNotCancelInterruptWithDestinyEqualToAbility() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var ommni = scn.GetDSCard("ommni");
        SenseWithDestiny(scn, 4);
        assertInZone(Zone.USED_PILE, ommni);
        assertInZone(Zone.USED_PILE, combo);
    }

    /** Light Side uses the LOST function; Dark Side has the given number of cards in hand, Light Side two others. */
    private void Redraw(VirtualTableScenario scn, int darkHand) {
        var combo = scn.GetLSCard("combo");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var rebel3 = scn.GetLSCard("rebel3");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(combo, rebel, rebel2);
        if (darkHand > 0)
            scn.MoveCardsToDSHand(trooper, trooper2);
        scn.MoveCardsToTopOfLSUsedPile(rebel3);
        scn.EnsureLSForcePile(3);
        scn.LSPass();
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(combo);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, combo);
        assertFalse(scn.GetLSUsedPile().contains(rebel3));
        assertEquals(2, scn.GetLSHandCount());
        assertEquals(darkHand, scn.GetDSHandCount());
    }

    @Test
    public void SenseAndRecoilInFearPrintedLostMakesEachPlayerRedrawHandForThreeForce() {
        var scn = GetScenario();
        Redraw(scn, 2);
    }

    @Test
    public void SenseAndRecoilInFearPrintedLostMayBePlayedWhenOpponentHasNoHand() {
        var scn = GetScenario();
        Redraw(scn, 0);
    }

    @Test
    public void SenseAndRecoilInFearPrintedLostMayNotBePlayedWithTwoForce() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(combo));
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(combo));
    }
}
