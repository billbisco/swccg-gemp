package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("what", "11_23");
                    put("quigon", "11_11");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("control", "12_146");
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
    public void WhatWasItStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("what").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Maul starts a duel with Qui-Gon where they both are; stops when Light Side may respond to it. */
    private void MaulDuelsQuiGon(VirtualTableScenario scn) {
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");
        scn.DSUseCardAction(maul);
        scn.DSChooseCard(quigon);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassForceDrainPendingResponses();
    }

    /** Maul duels Qui-Gon at the Marketplace, next to the Cantina, and Light Side deploys the card on Qui-Gon. */
    private void LSDeploysWhatWasIt(VirtualTableScenario scn) {
        var what = scn.GetLSCard("what");
        var quigon = scn.GetLSCard("quigon");
        var cantina = scn.GetLSCard("cantina");
        var maul = scn.GetDSCard("maul");
        var control = scn.GetDSCard("control");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, maul, quigon);
        scn.MoveCardsToLSHand(what);
        scn.MoveCardsToDSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        MaulDuelsQuiGon(scn);
        scn.LSDeployCard(what);
        scn.LSChooseCard(quigon);
    }

    @Test
    public void WhatWasItCancelsDuelAndRelocatesJediToAdjacentSite() {
        var scn = GetScenario();
        //test1: neither side loses the duel
        //test2: deployed for free
        var what = scn.GetLSCard("what");
        var quigon = scn.GetLSCard("quigon");
        var cantina = scn.GetLSCard("cantina");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        LSDeploysWhatWasIt(scn);
        scn.PassAllResponses();
        assertAtLocation(cantina, quigon);
        assertTrue(scn.IsAttachedTo(quigon, what));
        assertAtLocation(site, maul); //test1
        assertFalse(scn.gameState().isDuringDuel());
        assertEquals(force, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void WhatWasItIsImmuneToControl() {
        var scn = GetScenario();
        //test1: Dark Side may not respond with Control when it deploys
        //test2: nor later with it on table
        //test3: Control itself works, on a Force drain
        var cantina = scn.GetLSCard("cantina");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        LSDeploysWhatWasIt(scn);
        scn.DSExpectDecision("Deploying");
        assertFalse(scn.DSCardPlayAvailable(control)); //test1
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardPlayAvailable(control)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        assertTrue(scn.DSCardPlayAvailable(control)); //test3
    }

    @Test
    public void WhatWasItAddsOneToEachOfYourDuelDestinyDraws() {
        var scn = GetScenario();
        //test1: Qui-Gon has 6 + 1 with Maul and draws 0 + 1 and 0 + 1; Maul has 7 and draws 1 and 0
        var quigon = scn.GetLSCard("quigon");
        var cantina = scn.GetLSCard("cantina");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        LSDeploysWhatWasIt(scn);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(cantina, maul);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(maul);
        scn.DSChooseCard(quigon);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        scn.PassAllResponsesUntil("Choose Control action");
        assertInZone(Zone.LOST_PILE, maul); //test1
        assertAtLocation(cantina, quigon);
    }

    @Test
    public void WhatWasItDeclinedLetsDuelGoOn() {
        var scn = GetScenario();
        var what = scn.GetLSCard("what");
        var quigon = scn.GetLSCard("quigon");
        var cantina = scn.GetLSCard("cantina");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, maul, quigon);
        scn.MoveCardsToLSHand(what);
        scn.SkipToPhase(Phase.CONTROL);
        MaulDuelsQuiGon(scn);
        scn.LSPass();
        assertTrue(scn.gameState().isDuringDuel());
        assertAtLocation(site, quigon);
    }
}
