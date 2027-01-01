package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shuffle", "1_115");
                    put("shuffle2", "1_115");
                    put("shuffle3", "1_115");
                    put("lscontrol", "4_48");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("hell", "2_128");
                    put("hell2", "2_128");
                    put("control", "4_139");
                    put("omni", "1_262");
                    put("trooper", "1_194");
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
    public void ThereLlBeHellToPayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hell").getBlueprint();

        assertEquals("There'll Be Hell To Pay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
            add(Icon.GRABBER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Light Side plays The Bith Shuffle in its control phase. */
    private void PlayShuffle(VirtualTableScenario scn, PhysicalCardImpl shuffle) {
        scn.LSPlayCard(shuffle);
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
    }

    private void Setup(VirtualTableScenario scn) {
        var hell = scn.GetDSCard("hell");
        var hell2 = scn.GetDSCard("hell2");
        var shuffle = scn.GetLSCard("shuffle");
        var shuffle2 = scn.GetLSCard("shuffle2");
        var shuffle3 = scn.GetLSCard("shuffle3");
        scn.StartGame();
        scn.MoveCardsToDSHand(hell, hell2);
        scn.MoveCardsToLSHand(shuffle, shuffle2, shuffle3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(6);
    }

    @Test
    public void ThereLlBeHellToPayDeploysForThreeForceAndStacksJustPlayedInterrupt() {
        var scn = GetScenario();
        var hell = scn.GetDSCard("hell");
        var shuffle = scn.GetLSCard("shuffle");
        Setup(scn);
        int force = scn.GetDSForcePileCount();
        PlayShuffle(scn, shuffle);
        assertTrue(Offered(scn, VirtualTableScenario.DS, hell));
        scn.DSPlayCard(hell);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, hell);
        assertTrue(scn.IsStackedOn(hell, shuffle));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void ThereLlBeHellToPayCannotBeDeployedWithTwoForce() {
        var scn = GetScenario();
        var hell = scn.GetDSCard("hell");
        var shuffle = scn.GetLSCard("shuffle");
        Setup(scn);
        scn.DrainDSForcePileTo(2);
        PlayShuffle(scn, shuffle);
        assertFalse(Offered(scn, VirtualTableScenario.DS, hell));
    }

    @Test
    public void ThereLlBeHellToPayNewInterruptOfSameNameIsStackedAndCostsOneMoreForceForEachInterruptInStack() {
        var scn = GetScenario();
        //test1: second copy: two in stack, 2 Force
        //test2: third copy: three in stack, 3 Force
        var hell = scn.GetDSCard("hell");
        var shuffle = scn.GetLSCard("shuffle");
        var shuffle2 = scn.GetLSCard("shuffle2");
        var shuffle3 = scn.GetLSCard("shuffle3");
        Setup(scn);
        PlayShuffle(scn, shuffle);
        assertTrue(Offered(scn, VirtualTableScenario.DS, hell));
        scn.DSPlayCard(hell);
        scn.PassAllResponses();
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        PlayShuffle(scn, shuffle2);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(hell, shuffle2)); //test1
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        PlayShuffle(scn, shuffle3);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(hell, shuffle3)); //test2
        assertEquals(force - 2 - 3, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void ThereLlBeHellToPayNewInterruptOfSameNameMayNotBePlayedWithoutTheForce() {
        var scn = GetScenario();
        var hell = scn.GetDSCard("hell");
        var shuffle = scn.GetLSCard("shuffle");
        var shuffle2 = scn.GetLSCard("shuffle2");
        Setup(scn);
        PlayShuffle(scn, shuffle);
        assertTrue(Offered(scn, VirtualTableScenario.DS, hell));
        scn.DSPlayCard(hell);
        scn.PassAllResponses();
        scn.DrainLSForcePileTo(1);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(shuffle2));
    }

    @Test
    public void ThereLlBeHellToPayMayStackYourOwnJustPlayedInterrupt() {
        var scn = GetScenario();
        var hell = scn.GetDSCard("hell");
        var omni = scn.GetDSCard("omni");
        scn.StartGame();
        scn.MoveCardsToDSHand(hell, omni);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(omni);
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
        assertTrue(Offered(scn, VirtualTableScenario.DS, hell));
        scn.DSPlayCard(hell);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(hell, omni));
    }

    @Test
    public void ThereLlBeHellToPayOwnersNewInterruptOfSameNameIsStackedAndCostsMoreToo() {
        var scn = GetScenario();
        //test1: Light Side cancels a Force drain with Control, which is stacked
        //test2: Dark Side's own Control is stacked and costs 2 Force
        var hell = scn.GetDSCard("hell");
        var control = scn.GetDSCard("control");
        var trooper = scn.GetDSCard("trooper");
        var lscontrol = scn.GetLSCard("lscontrol");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rebel);
        scn.MoveCardsToDSHand(hell, control);
        scn.MoveCardsToLSHand(lscontrol);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.LS, lscontrol));
        scn.LSPlayCard(lscontrol);
        assertTrue(Offered(scn, VirtualTableScenario.DS, hell));
        scn.DSPlayCard(hell);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(hell, lscontrol)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.DS, control));
        scn.DSPlayCard(control);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(hell, control)); //test2
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void ThereLlBeHellToPayIsImmuneToControl() {
        var scn = GetScenario();
        var hell = scn.GetDSCard("hell");
        var lscontrol = scn.GetLSCard("lscontrol");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(hell);
        scn.MoveCardsToLSHand(lscontrol);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertFalse(scn.LSCardPlayAvailable(lscontrol));
    }
}
