package com.gempukku.swccgo.cards.set201.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "201_5");
                    put("han", "1_11");
                    put("reflection", "4_33");
                    put("trooper", "3_16");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("patrol", "204_44");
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
    public void PrincessLeiaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Princess Leia", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
            add(Keyword.SENATOR);
        }});
    }

    @Test
    public void PrincessLeiaDeployCostMayNotBeModifiedByOpponent() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var patrol = scn.GetDSCard("patrol");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, patrol);
        scn.MoveCardsToLSHand(leia, trooper);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(leia, dsSite);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(trooper, dsSite);
        assertEquals(force - 6, scn.GetLSForcePileCount());
    }

    @Test
    public void PrincessLeiaAddsOneBattleDestinyIfWithHan() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var patrol = scn.GetDSCard("patrol");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, leia, patrol);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToLocation(dsSite, han);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
    }

    @Test
    public void PrincessLeiaDeploysReflectionFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var reflection = scn.GetLSCard("reflection");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, leia);
        scn.MoveCardsToBottomOfLSReserveDeck(reflection);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(leia, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(reflection);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(leia, reflection));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(leia, "Deploy"));
    }

    private boolean MayReactToBattleWith(String opponent) {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mosEisley"));
        scn.MoveCardsToLocation(scn.GetLSCard("mosEisley"), leia);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard(opponent));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.DSPass();
        return scn.LSCardActionAvailable(leia);
    }

    @Test
    public void PrincessLeiaMovesAsReactOnlyToSameSiteAsAnImperial() {
        assertTrue(MayReactToBattleWith("patrol"));
        assertFalse(MayReactToBattleWith("alien"));
    }
}
