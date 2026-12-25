package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("orrimaarko", "8_23");
                    put("forest", "8_74");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("alien", "6_126");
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
    public void OrrimaarkoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("orrimaarko").getBlueprint();

        assertEquals("Orrimaarko", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
        }});
    }

    private int LossAfterWinningAgainst(String opponent) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("orrimaarko"), scn.GetLSCard("luke"), scn.GetDSCard(opponent));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment();
        scn.PassAllResponses();
        assertTrue(scn.LSWonBattle());
        int lost = scn.GetDSLostPileCount();
        while (!scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void OrrimaarkoMakesOpponentLoseTwoForceAfterWinningABattleAgainstAnImperial() {
        assertEquals(2, LossAfterWinningAgainst("trooper"));
        assertEquals(0, LossAfterWinningAgainst("alien"));
    }

    @Test
    public void OrrimaarkoIsImmuneToAttritionLessThanThreeOrLessThanFourAtAForest() {
        var scn = GetScenario();
        var orrimaarko = scn.GetLSCard("orrimaarko");
        var forest = scn.GetLSCard("forest");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(dsSite, orrimaarko);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), orrimaarko), scn.epsilon);
        scn.MoveCardsToLocation(forest, orrimaarko);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), orrimaarko), scn.epsilon);
    }
}
