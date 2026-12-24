package com.gempukku.swccgo.cards.set1106.light;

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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_1106_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("down", "1106_9");
                    put("leia", "108_2");
                    put("luke", "1_19");
                    put("lukeSaber", "9_90");
                    put("trooper", "1_28");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("motti", "1_165");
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
    public void DownWithTheEmperorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("down").getBlueprint();

        assertEquals("Down With The Emperor!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void DownWithTheEmperorDeploysOnTable() {
        var scn = GetScenario();
        var down = scn.GetLSCard("down");

        scn.StartGame();
        scn.MoveCardsToLSHand(down);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(down));
        scn.LSPlayCard(down);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, down);
    }

    @Test
    public void DownWithTheEmperorStopsYourPermanentWeaponsButNotYourLightsaberCard() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lukeSaber"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("lukeSaber"), "Fire"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "Fire"));
    }

    @Test
    public void DownWithTheEmperorReducesAllImmunityToAttritionByThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        assertEquals(2, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
        assertEquals(2, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obi")), scn.epsilon);
    }

    /** You initiate with one character (armed with a lightsaber when it is to hit) against theirs. */
    private VirtualTableScenario Battle(String mine, String[] theirs, String hit) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(mine));
        for (String card : theirs)
            scn.MoveCardsToLocation(site, scn.GetDSCard(card));
        if (hit != null)
            scn.AttachCardsTo(scn.GetLSCard(mine), scn.GetLSCard("lukeSaber"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        if (hit != null) {
            scn.PrepareLSDestiny(6);
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(scn.GetLSCard("lukeSaber"), "Fire");
            scn.LSChooseCard(scn.GetDSCard(hit));
            scn.PassAllResponses();
        }
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DownWithTheEmperorMakesOpponentLoseOneForceForLosingBattle() {
        var scn = Battle("obi", new String[]{"stormtrooper"}, null);
        assertTrue(scn.AwaitingDSForceLossPayment());
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }

    @Test
    public void DownWithTheEmperorDoesNotMakeAnyoneLoseForceWhenYouLoseBattle() {
        var scn = Battle("trooper", new String[]{"vader"}, null);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertEquals(0, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void DownWithTheEmperorMakesOpponentLoseOneForceForLosingTheirJediEvenWhenTheyWinTheBattle() {
        var scn = Battle("luke", new String[]{"vader", "tarkin", "motti"}, "vader");
        // Your battle damage is paid first, then the hit character is forfeited
        while (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayBattleDamageFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    private VirtualTableScenario DrawPhase(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DRAW);
        return scn;
    }

    @Test
    public void DownWithTheEmperorMayBePlacedInUsedPileDuringYourDrawPhase() {
        var scn = DrawPhase(5);
        scn.LSUseCardAction(scn.GetLSCard("down"), "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("down"));
        assertEquals(5, scn.GetLSForcePileCount());
    }

    @Test
    public void DownWithTheEmperorStaysWhenYouUseThreeForceAndAsksOnlyOnce() {
        var scn = DrawPhase(5);
        scn.LSUseCardAction(scn.GetLSCard("down"), "Use 3 Force");
        scn.PassAllResponses();
        assertEquals(5 - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("down")));
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("down"));
        assertEquals(scn.DS, scn.GetCurrentPlayer());
    }

    @Test
    public void DownWithTheEmperorAsksAtTheEndOfYourDrawPhaseIfYouDidNothing() {
        var scn = DrawPhase(5);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Choose effect");
        scn.LSChoose("Use 3 Force");
        scn.PassAllResponses();
        assertEquals(5 - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("down"));
    }

    @Test
    public void DownWithTheEmperorIsPlacedInUsedPileWhenYouCannotUseThreeForce() {
        var scn = DrawPhase(2);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("down"), "Use 3 Force"));
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("down").getZone());
        assertEquals(scn.DS, scn.GetCurrentPlayer());
    }
}
