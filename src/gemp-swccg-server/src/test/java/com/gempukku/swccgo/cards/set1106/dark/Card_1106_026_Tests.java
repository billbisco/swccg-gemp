package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Battle;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("obi", "1_21");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("day", "1106_26");
                    put("boba", "108_5");
                    put("vader", "1_168");
                    put("vaderSaber", "1_324");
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
    public void ADayLongRememberedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("day").getBlueprint();

        assertEquals("A Day Long Remembered", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ADayLongRememberedDeploysOnTable() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");

        scn.StartGame();
        scn.MoveCardsToDSHand(day);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(day));
        scn.DSPlayCard(day);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, day);
    }

    @Test
    public void ADayLongRememberedStopsYourPermanentWeaponsButNotYourLightsaberCard() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("day"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vaderSaber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("vaderSaber"), "Fire"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("boba"), "Fire"));
    }

    @Test
    public void ADayLongRememberedReducesAllImmunityToAttritionByThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obi")), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("day"));
        assertEquals(2, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obi")), scn.epsilon);
        assertEquals(2, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
    }

    /** You initiate with one character (armed with a lightsaber when it is to hit) against theirs. */
    private VirtualTableScenario Battle(String mine, String[] theirs, String hit) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("day"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(mine));
        for (String card : theirs)
            scn.MoveCardsToLocation(site, scn.GetLSCard(card));
        if (hit != null)
            scn.AttachCardsTo(scn.GetDSCard(mine), scn.GetDSCard("vaderSaber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        if (hit != null) {
            scn.PrepareDSDestiny(6);
            scn.PrepareDSDestiny(6);
            scn.DSUseCardAction(scn.GetDSCard("vaderSaber"), "Fire");
            scn.DSChooseCard(scn.GetLSCard(hit));
            scn.PassAllResponses();
        }
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ADayLongRememberedMakesOpponentLoseOneForceForLosingBattle() {
        var scn = Battle("vader", new String[]{"trooper"}, null);
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void ADayLongRememberedDoesNotMakeAnyoneLoseForceWhenYouLoseBattle() {
        var scn = Battle("stormtrooper", new String[]{"luke"}, null);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        assertEquals(0, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ADayLongRememberedMakesOpponentLoseOneForceForLosingTheirJediEvenWhenTheyWinTheBattle() {
        var scn = Battle("vader", new String[]{"obi", "luke", "han"}, "obi");
        // Your battle damage is paid first, then the hit character is forfeited
        while (scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayBattleDamageFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("obi"));
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    private VirtualTableScenario DrawPhase(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("day"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DRAW);
        return scn;
    }

    @Test
    public void ADayLongRememberedMayBePlacedInUsedPileDuringYourDrawPhase() {
        var scn = DrawPhase(5);
        scn.DSUseCardAction(scn.GetDSCard("day"), "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("day"));
        assertEquals(5, scn.GetDSForcePileCount());
    }

    @Test
    public void ADayLongRememberedStaysWhenYouLoseOneForceAndAsksOnlyOnce() {
        var scn = DrawPhase(0);
        scn.DSUseCardAction(scn.GetDSCard("day"), "Lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("day")));
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("day"));
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ADayLongRememberedAsksAtTheEndOfYourDrawPhaseIfYouDidNothing() {
        var scn = DrawPhase(5);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponsesUntil("Choose effect");
        scn.DSChoose("Dark Side Player loses 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("day"));
    }
}
