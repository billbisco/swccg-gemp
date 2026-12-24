package com.gempukku.swccgo.cards.set10.dark;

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

public class Card_10_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("sense", "1_109");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("stew", "1_72");
                }},
                new HashMap<>() {{
                    put("card", "10_52");
                    put("controls", "1_210");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("tentacle", "2_127");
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
    public void ThereIsNoTryAndOppressiveEnforcementStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PlayAlterOnBlastDoorControls(VirtualTableScenario scn, int destiny) {
        var alter = scn.GetLSCard("alter");
        var controls = scn.GetDSCard("controls");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"), controls);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(alter);
        if (scn.LSHasCardChoiceAvailable(controls)) {
            scn.LSChooseCard(controls);
        }
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))) {
            scn.LSChooseCard(scn.GetLSCard("luke"));
        }
        scn.PassAllResponses();
    }

    @Test
    public void ThereIsNoTryAndOppressiveEnforcementMakesSuccessfulPlayerLoseTwoForceAndSavesCanceledCardInUsedPile() {
        var scn = GetScenario();
        //test1: Light Side loses 2 Force
        //test2: your canceled Effect goes to Used Pile
        //test3: Alter is a Lost Interrupt
        PlayAlterOnBlastDoorControls(scn, 1);
        assertTrue(scn.AwaitingLSForceLossPayment()); //test1
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("controls"), scn.GetTopOfDSUsedPile()); //test2
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("alter"))); //test3
        assertEquals(0, scn.GetLSUsedPile().stream().filter(x -> x == scn.GetLSCard("alter")).count());
    }

    @Test
    public void ThereIsNoTryAndOppressiveEnforcementCostsNothingWhenDestinyDrawFails() {
        var scn = GetScenario();
        //test1: no Force loss, Effect stays, Alter still goes to Lost Pile
        PlayAlterOnBlastDoorControls(scn, 5);
        assertFalse(scn.AwaitingLSForceLossPayment()); //test1
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("controls"));
        assertEquals(scn.GetLSCard("alter"), scn.GetTopOfLSLostPile());
    }

    /** Passes responses until the player may play the card (or use its text). */
    private void PassUntilDSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40; ++i) {
            if (scn.DSAnyDecisionsAvailable() && scn.DSGetDecision() instanceof CardActionSelectionDecision && scn.DSCardActionAvailable(card)) {
                return;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        fail();
    }

    @Test
    public void ThereIsNoTryAndOppressiveEnforcementLetsYourImmediateEffectsDeployFree() {
        var scn = GetScenario();
        //test1: Tentacle, which uses 1 Force, costs nothing
        var tentacle = scn.GetDSCard("tentacle");
        var stew = scn.GetLSCard("stew");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(tentacle);
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(stew);
        PassUntilDSMayPlay(scn, tentacle);
        int used = scn.GetDSUsedPileCount();
        assertTrue(scn.DSCardPlayAvailable(tentacle, "for 1 Force"));
        scn.DSPlayCard(tentacle, "for free");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(tentacle, stew));
        assertEquals(used, scn.GetDSUsedPileCount()); //test1
    }

    @Test
    public void ThereIsNoTryAndOppressiveEnforcementIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
