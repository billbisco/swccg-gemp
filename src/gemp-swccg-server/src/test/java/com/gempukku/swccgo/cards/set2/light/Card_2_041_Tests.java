package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("push", "2_41");
                    put("push2", "2_41");
                    put("control", "4_48");
                    put("bith", "1_115");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ommni", "1_262");
                    put("ommni2", "1_262");
                    put("ommni3", "1_262");
                    put("dscontrol", "4_139");
                    put("rebel", "1_194");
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
    public void WhatreYouTryinToPushOnUsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("push").getBlueprint();

        assertEquals("What're You Tryin' To Push On Us?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Dark Side plays Ommni Box in its control phase. */
    private void PlayOmmniBox(VirtualTableScenario scn, PhysicalCardImpl ommni) {
        scn.DSPlayCard(ommni);
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
    }

    private void Setup(VirtualTableScenario scn) {
        var push = scn.GetLSCard("push");
        var push2 = scn.GetLSCard("push2");
        var ommni = scn.GetDSCard("ommni");
        var ommni2 = scn.GetDSCard("ommni2");
        var ommni3 = scn.GetDSCard("ommni3");
        scn.StartGame();
        scn.MoveCardsToLSHand(push, push2);
        scn.MoveCardsToDSHand(ommni, ommni2, ommni3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(6);
    }

    @Test
    public void WhatreYouTryinToPushOnUsDeploysForThreeForceAndStacksJustPlayedInterrupt() {
        var scn = GetScenario();
        var push = scn.GetLSCard("push");
        var ommni = scn.GetDSCard("ommni");
        Setup(scn);
        int force = scn.GetLSForcePileCount();
        PlayOmmniBox(scn, ommni);
        assertTrue(Offered(scn, VirtualTableScenario.LS, push));
        scn.LSPlayCard(push);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, push);
        assertTrue(scn.IsStackedOn(push, ommni));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void WhatreYouTryinToPushOnUsCannotBeDeployedWithTwoForce() {
        var scn = GetScenario();
        var push = scn.GetLSCard("push");
        var ommni = scn.GetDSCard("ommni");
        Setup(scn);
        scn.DrainLSForcePileTo(2);
        PlayOmmniBox(scn, ommni);
        assertFalse(Offered(scn, VirtualTableScenario.LS, push));
    }

    @Test
    public void WhatreYouTryinToPushOnUsNewInterruptOfSameNameIsStackedAndCostsOneMoreForceForEachInterruptInStack() {
        var scn = GetScenario();
        //test1: second copy: two in stack, 2 Force
        //test2: third copy: three in stack, 3 Force
        var push = scn.GetLSCard("push");
        var ommni = scn.GetDSCard("ommni");
        var ommni2 = scn.GetDSCard("ommni2");
        var ommni3 = scn.GetDSCard("ommni3");
        Setup(scn);
        PlayOmmniBox(scn, ommni);
        assertTrue(Offered(scn, VirtualTableScenario.LS, push));
        scn.LSPlayCard(push);
        scn.PassAllResponses();
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        PlayOmmniBox(scn, ommni2);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(push, ommni2)); //test1
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        PlayOmmniBox(scn, ommni3);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(push, ommni3)); //test2
        assertEquals(force - 2 - 3, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void WhatreYouTryinToPushOnUsNewInterruptOfSameNameMayNotBePlayedWithoutTheForce() {
        var scn = GetScenario();
        var push = scn.GetLSCard("push");
        var ommni = scn.GetDSCard("ommni");
        var ommni2 = scn.GetDSCard("ommni2");
        Setup(scn);
        PlayOmmniBox(scn, ommni);
        assertTrue(Offered(scn, VirtualTableScenario.LS, push));
        scn.LSPlayCard(push);
        scn.PassAllResponses();
        scn.DrainDSForcePileTo(1);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(ommni2));
    }

    @Test
    public void WhatreYouTryinToPushOnUsMayStackYourOwnJustPlayedInterrupt() {
        var scn = GetScenario();
        var push = scn.GetLSCard("push");
        var bith = scn.GetLSCard("bith");
        scn.StartGame();
        scn.MoveCardsToLSHand(push, bith);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSPlayCard(bith);
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        assertTrue(Offered(scn, VirtualTableScenario.LS, push));
        scn.LSPlayCard(push);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(push, bith));
    }

    @Test
    public void WhatreYouTryinToPushOnUsOwnersNewInterruptOfSameNameIsStackedAndCostsMoreToo() {
        var scn = GetScenario();
        //test1: Dark Side cancels a Force drain with Control, which is stacked
        //test2: Light Side's own Control is stacked and costs 2 Force
        var push = scn.GetLSCard("push");
        var control = scn.GetLSCard("control");
        var trooper = scn.GetLSCard("trooper");
        var dscontrol = scn.GetDSCard("dscontrol");
        var rebel = scn.GetDSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rebel);
        scn.MoveCardsToLSHand(push, control);
        scn.MoveCardsToDSHand(dscontrol);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.DS, dscontrol));
        scn.DSPlayCard(dscontrol);
        assertTrue(Offered(scn, VirtualTableScenario.LS, push));
        scn.LSPlayCard(push);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(push, dscontrol)); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.LS, control));
        scn.LSPlayCard(control);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(push, control)); //test2
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void WhatreYouTryinToPushOnUsIsImmuneToControl() {
        var scn = GetScenario();
        var push = scn.GetLSCard("push");
        var dscontrol = scn.GetDSCard("dscontrol");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(push);
        scn.MoveCardsToDSHand(dscontrol);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(dscontrol));
    }
}
