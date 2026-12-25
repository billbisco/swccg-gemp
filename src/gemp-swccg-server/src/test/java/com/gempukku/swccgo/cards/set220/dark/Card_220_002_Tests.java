package com.gempukku.swccgo.cards.set220.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_220_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grimtaash", "2_49");
                }},
                new HashMap<>() {{
                    put("shield", "220_2");
                    put("a", "1_168");
                    put("b", "1_179");
                    put("c", "4_92");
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
    public void DropStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Drop!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_20, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DropMayShuffleAllButNineOfOpponentsCardsIntoUsedPileAtEndOfTurn() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(15));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        scn.DSUseCardAction(shield, "Remove cards from opponent's hand");
        scn.PassAllResponses();
        assertEquals(9, scn.GetLSHandCount());
        assertEquals(6, scn.GetLSUsedPileCount());
    }

    @Test
    public void DropLeavesAHandOfFourteenAlone() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(14));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(shield));
        assertEquals(14, scn.GetLSHandCount());
    }

    @Test
    public void DropProtectsThreeCardsFromGrimtaash() {
        var scn = GetScenario();
        var grimtaash = scn.GetLSCard("grimtaash");
        var shield = scn.GetDSCard("shield");
        var a = scn.GetDSCard("a");
        var b = scn.GetDSCard("b");
        var c = scn.GetDSCard("c");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToDSHand(a, b, c);
        scn.MoveCardsToDSHand(scn.GetDSFillerRange(10).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToLSHand(grimtaash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(grimtaash);
        scn.PassResponses("Playing");
        scn.DSUseCardAction(shield, "Protect three cards in hand");
        scn.DSChooseCard(a);
        scn.PassResponses("STACKED_FROM_HAND");
        scn.DSChooseCard(b);
        scn.PassResponses("STACKED_FROM_HAND");
        scn.DSChooseCard(c);
        scn.PassAllResponses();
        scn.DSChooseCard(a);
        scn.PassAllResponses();
        scn.DSChooseCard(b);
        scn.PassAllResponses();
        assertInHand(a, b, c);
        assertEquals(8, scn.GetDSHandCount());
    }
}
