package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_101_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("day", "200_101");
                    put("vader", "1_168");
                    put("fett", "108_5");
                    put("stormtrooper", "1_194");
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
    public void ADayLongRememberedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("day").getBlueprint();

        assertEquals("A Day Long Remembered", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ADayLongRememberedReducesAllImmunityToAttritionByThree() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var vader = scn.GetDSCard("vader");
        var obi = scn.GetLSCard("obi");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, obi);
        var query = scn.game().getModifiersQuerying();
        float vaders = query.getImmunityToAttritionLessThan(scn.gameState(), vader);
        float obis = query.getImmunityToAttritionLessThan(scn.gameState(), obi);
        scn.MoveCardsToDSSideOfTable(day);
        assertEquals(vaders - 3, query.getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
        assertEquals(obis - 3, query.getImmunityToAttritionLessThan(scn.gameState(), obi), scn.epsilon);
    }

    private boolean FettMayFire(boolean dayOnTable) {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var fett = scn.GetDSCard("fett");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (dayOnTable) scn.MoveCardsToDSSideOfTable(day);
        scn.MoveCardsToLocation(site, fett, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.DSCardActionAvailable(fett, "Fire");
    }

    @Test
    public void ADayLongRememberedStopsOwnerFromFiringPermanentWeapons() {
        assertTrue(FettMayFire(false));
        assertFalse(FettMayFire(true));
    }

    @Test
    public void ADayLongRememberedMakesOpponentLoseOneForceForLosingBattle() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(day);
        scn.MoveCardsToLocation(site, vader, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void ADayLongRememberedLosesOneForceOrIsPlacedInUsedPileDuringOwnDrawPhase() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(day);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.DSCardActionAvailable(day, "Lose 1 Force"));
        scn.DSUseCardAction(day, "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, day);
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ADayLongRememberedStaysOnTableWhenOneForceLostDuringDrawPhase() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(day);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(day, "Lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, day);
        assertEquals(1, scn.GetDSLostPileCount());
    }
}
