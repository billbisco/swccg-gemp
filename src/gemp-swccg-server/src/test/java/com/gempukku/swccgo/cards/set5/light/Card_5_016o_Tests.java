package com.gempukku.swccgo.cards.set5.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_016o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("advantage", "5_16o");
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("threepio", "1_5");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("thrawn", "10_40");
                    put("tarkin", "1_179");
                }},
                20,
                20,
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
    public void AdvantagePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("advantage").getBlueprint();

        assertEquals("Advantage", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle("Control"));
    }

    private VirtualTableScenario OpponentLosesCharacterInBattle(String character) {
        var scn = GetScenario();
        var advantage = scn.GetLSCard("advantage");
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var threepio = scn.GetLSCard("threepio");
        var rebel = scn.GetLSCard("rebel");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();
        var lost = scn.GetDSCard(character);
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, chewie, threepio, lost);
        scn.MoveCardsToLocation(dsSite, rebel);
        scn.MoveCardsToLSHand(advantage);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(lost);
        return scn;
    }

    @Test
    public void AdvantagePrintedDeploysOnYourWarriorInvolvedAndTakesTwoForceForDarkJedi() {
        //test1: only your warriors in that battle; test2: power +2; test3: 2 Force at each of opponent's move phases
        var scn = OpponentLosesCharacterInBattle("vader");
        var advantage = scn.GetLSCard("advantage");
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var rebel = scn.GetLSCard("rebel");
        scn.LSPlayCard(advantage);
        assertFalse(scn.LSHasCardChoiceAvailable(threepio)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(rebel)); //test1
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(luke, advantage.getAttachedTo());
        assertEquals(5, scn.GetPower(luke)); //test2
        scn.SkipToDSTurn(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        scn.LSUseCardAction(advantage, "lose 2 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test3
    }

    @Test
    public void AdvantagePrintedTakesOneForceForCharacterWhoIsNotDarkJediEvenIfNotUsed() {
        var scn = OpponentLosesCharacterInBattle("thrawn");
        var advantage = scn.GetLSCard("advantage");
        var chewie = scn.GetLSCard("chewie");
        scn.LSPlayCard(advantage);
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToDSTurn(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void AdvantagePrintedMayNotDeployForCharacterOfAbilityThree() {
        var scn = OpponentLosesCharacterInBattle("tarkin");
        var advantage = scn.GetLSCard("advantage");
        var tarkin = scn.GetDSCard("tarkin");
        assertTrue(scn.GetDSLostPile().contains(tarkin));
        scn.LSExpectDecision("ptional responses");
        assertFalse(scn.LSCardPlayAvailable(advantage));
    }
}
