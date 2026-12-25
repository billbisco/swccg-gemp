package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "2_53");
                    put("chewie", "2_3");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("board", "2_63");
                }},
                new HashMap<>() {{
                    put("ponda", "1_190");
                    put("vader", "1_168");
                    put("rifle", "1_312");
                }}
        );
    }

    @Test
    public void LetTheWookieeWinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wookiee").getBlueprint();

        assertEquals("Let The Wookiee Win", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DISARMING_CARD);
        }});
    }

    @Test
    public void LetTheWookieeWinDisarmsCharacterPresentWithYourWookieeAfterLosingBattle() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var chewie = scn.GetLSCard("chewie");
        var ponda = scn.GetDSCard("ponda");
        var vader = scn.GetDSCard("vader");
        var rifle = scn.GetDSCard("rifle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only the character of ability < 5
        //test2: stacked on the character, whose weapon is lost
        //test3: power -1
        //test4: may no longer carry weapons
        scn.MoveCardsToLocation(dsSite, ponda, vader, chewie);
        scn.AttachCardsTo(ponda, rifle);
        scn.MoveCardsToLSHand(wookiee);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.LSPlayCard(wookiee);
        assertFalse(scn.LSHasCardChoiceAvailable(vader)); //test1
        scn.LSChooseCard(ponda);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(ponda, wookiee)); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, rifle); //test2
        assertEquals(2 - 1, scn.GetPower(ponda)); //test3
    }

    @Test
    public void LetTheWookieeWinDisarmedCharacterMayNoLongerCarryWeapons() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var chewie = scn.GetLSCard("chewie");
        var ponda = scn.GetDSCard("ponda");
        var vader = scn.GetDSCard("vader");
        var rifle = scn.GetDSCard("rifle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ponda, vader, chewie);
        scn.MoveCardsToLSHand(wookiee);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.LSPlayCard(wookiee);
        scn.LSChooseCard(ponda);
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(rifle);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(rifle);
        assertFalse(scn.DSHasCardChoiceAvailable(ponda));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, rifle));
    }

    @Test
    public void LetTheWookieeWinIsNotPlayableWhenYourWookieeWonTheBattle() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var chewie = scn.GetLSCard("chewie");
        var ponda = scn.GetDSCard("ponda");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ponda, chewie);
        scn.MoveCardsToLSHand(wookiee);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        assertInHand(wookiee);
    }

    @Test
    public void LetTheWookieeWinIsNotPlayableWhenNoWookieeWasInTheLostBattle() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var luke = scn.GetLSCard("luke");
        var ponda = scn.GetDSCard("ponda");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ponda, vader, luke);
        scn.MoveCardsToLSHand(wookiee);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertInHand(wookiee);
    }

    @Test
    public void LetTheWookieeWinAddsOneBattleDestinyAtAHolosite() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var board = scn.GetLSCard("board");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(board);
        scn.MoveCardsToLocation(board, vader, luke, han);
        scn.MoveCardsToLSHand(wookiee);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(board);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSPlayCard(wookiee, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, wookiee);
    }
}
