package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Deactivated Hyperdrive */
public class Card_221_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DefaultLSSpaceSystem);
    }

    protected VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "13_21"); // Han, Chewie, And The Falcon
                    put("other", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "221_18"); // Deactivated Hyperdrive
                }},
                20, 20,
                lightSideStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DeactivatedHyperdriveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Deactivated Hyperdrive", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side starts with Hidden Base, whose other side is Systems Will Slip Through Your Fingers. */
    private static final StartingSetup HIDDEN_BASE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                    put("objective", "7_136o"); // Hidden Base
                    put("rendezvous", "7_123"); // Rendezvous Point
                    put("indicator", "1_122"); // Dantooine
                }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    @Test
    public void DeactivatedHyperdriveCancelsImmunityOfReflectionsThreeFalconOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon")), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon")), scn.epsilon);
    }

    @Test
    public void DeactivatedHyperdriveDoesNotCancelImmunityOfAnotherFalcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("other"));
        scn.BoardAsPilot(scn.GetLSCard("other"), scn.GetLSCard("han"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("other")), scn.epsilon);
    }
    private VirtualTableScenario OpponentsDrawPhase(boolean opponentOccupies, boolean systemsWillSlip) {
        var scn = systemsWillSlip ? GetScenario(HIDDEN_BASE) : GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        if (opponentOccupies) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        if (systemsWillSlip) scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        return scn;
    }
    @Test
    public void DeactivatedHyperdriveMayBePlacedInUsedPileWithoutForceLoss() {
        var scn = OpponentsDrawPhase(false, false);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
        assertEquals(life, scn.GetLSLifeForceRemaining());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }
    @Test
    public void DeactivatedHyperdriveMakesOpponentLoseThreeForceIfSystemsWillSlipThroughYourFingersOnTable() {
        var scn = OpponentsDrawPhase(false, true);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
        assertEquals(life - 3, scn.GetLSLifeForceRemaining());
    }
    @Test
    public void DeactivatedHyperdriveMayNotBePlacedInUsedPileIfOpponentOccupiesBattlegroundSite() {
        var scn = OpponentsDrawPhase(true, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
