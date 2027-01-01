package com.gempukku.swccgo.cards.set220.light;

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

public class Card_220_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "220_10");
                    put("a", "1_19");
                    put("b", "1_11");
                    put("c", "1_17");
                }},
                new HashMap<>() {{
                    put("monnok", "2_135");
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
    public void ThrownBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Thrown Back", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void ThrownBackMayShuffleAllButNineOfOpponentsCardsIntoUsedPileAtEndOfTurn() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToDSHand(scn.GetDSFillerRange(15).toArray(new PhysicalCardImpl[0]));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        scn.LSUseCardAction(shield, "Remove cards from opponent's hand");
        scn.PassAllResponses();
        assertEquals(9, scn.GetDSHandCount());
        assertEquals(6, scn.GetDSUsedPileCount());
    }

    @Test
    public void ThrownBackLeavesAHandOfFourteenAlone() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToDSHand(scn.GetDSFillerRange(14).toArray(new PhysicalCardImpl[0]));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(shield));
        assertEquals(14, scn.GetDSHandCount());
    }

    @Test
    public void ThrownBackProtectsThreeCardsFromMonnok() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var c = scn.GetLSCard("c");
        var monnok = scn.GetDSCard("monnok");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLSHand(a, b, c);
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(10));
        scn.MoveCardsToDSHand(monnok);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(monnok);
        scn.PassResponses("Playing");
        scn.LSUseCardAction(shield, "Protect three cards in hand");
        scn.LSChooseCard(a);
        scn.PassResponses("STACKED_FROM_HAND");
        scn.LSChooseCard(b);
        scn.PassResponses("STACKED_FROM_HAND");
        scn.LSChooseCard(c);
        scn.PassAllResponses();
        scn.LSChooseCard(a);
        scn.PassAllResponses();
        scn.LSChooseCard(b);
        scn.PassAllResponses();
        assertInHand(a, b, c);
        assertEquals(8, scn.GetLSHandCount());
    }
}
