package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Accepting Trade Federation Control */
public class Card_12_127_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "12_127"); // Accepting Trade Federation Control
                    put("taa", "12_113"); // Orn Free Taa
                    put("dod", "12_110"); // Lott Dod
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AcceptingTradeFederationControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Accepting Trade Federation Control", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Lott Dod is in hand, and Luke draws a battle destiny of 5 against Vader. */
    private void LukeDrawsBattleDestiny(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dod"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
    }

    @Test
    public void AcceptingTradeFederationControlSubtractsThreeFromOpponentsBattleDestinyJustDrawnByPlacingSenatorHereFromHand() {
        var scn = GetScenario();
        scn.StartGame();
        LukeDrawsBattleDestiny(scn);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Subtract 3");
        scn.PassAllResponsesUntil("");
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("dod")));
        assertInHand(scn.GetDSFiller(1));
        assertEquals(5 - 3, scn.GetLSTotalDestiny());
    }

    @Test
    public void AcceptingTradeFederationControlMayNotSubtractFromBattleDestinyWithSenatorAlreadyHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("taa"));
        LukeDrawsBattleDestiny(scn);
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void AcceptingTradeFederationControlActivatesOneForceAndMakesOpponentUseOneForceDuringDrawPhaseWithTaxationAgendaHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("taa"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetDSForcePileCount();
        int opponentsForce = scn.GetLSForcePileCount();
        int opponentsUsed = scn.GetLSUsedPileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertEquals(opponentsForce - 1, scn.GetLSForcePileCount());
        assertEquals(opponentsUsed + 1, scn.GetLSUsedPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void AcceptingTradeFederationControlHasNoDrawPhaseActionWithoutTaxationAgendaHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("dod"));
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
