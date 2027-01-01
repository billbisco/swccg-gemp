package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1102_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hallway", "14_51");
                    put("inner", "13_24");
                    put("obisaber", "1_157");
                    put("jedisaber", "1_155");
                    put("trooper", "1_19");
                    put("naboo", "12_83");
                    put("obi", "1_21");
                    put("quigon", "11_10");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("hatred", "13_65");
                    put("starting", "13_69");
                    put("plains", "12_170");
                    put("trooper", "1_194");
                    put("garindan", "1_177");
                    put("droid", "1_186");
                    put("lack", "1102_35");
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
    public void IFindYourLackOfFaithDisturbingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lack").getBlueprint();

        assertEquals("I Find Your Lack Of Faith Disturbing", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IFindYourLackOfFaithDisturbingCapsForceLossFromDrainsAtOpponentsNabooSitesWhenTwoJediAreOnNaboo() {
        var scn = GetScenario();
        var lack = scn.GetDSCard("lack");
        var naboo = scn.GetLSCard("naboo");
        var obi = scn.GetLSCard("obi");
        var quigon = scn.GetLSCard("quigon");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(lack);
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, obi, quigon);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertEquals(2, scn.game().getModifiersQuerying().getForceToLoseFromForceDrainLimit(scn.gameState(), scn.DS, naboo), scn.epsilon);
        assertTrue(scn.LSForceDrainAvailable(naboo));
    }

    @Test
    public void IFindYourLackOfFaithDisturbingPlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var lack = scn.GetDSCard("lack");
        var starting = scn.GetDSCard("starting");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starting);
        scn.StackCardsOn(starting, lack);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(starting, "Defensive Shield");
        scn.DSChooseCard(lack);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, lack);
    }

    /**
     * Obi-Wan (with Obi-Wan's Lightsaber) and Qui-Gon (with a Jedi Lightsaber) drain at a Naboo site for its Dark Side
     * icons, +1 for each lightsaber. Returns the Force that Dark Side lost.
     */
    private int forceLostToDrainWithTwoLightsabers(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl quigonsSite) {
        var obi = scn.GetLSCard("obi");
        var quigon = scn.GetLSCard("quigon");
        var obisaber = scn.GetLSCard("obisaber");
        var jedisaber = scn.GetLSCard("jedisaber");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("lack"));
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, obi, scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(quigonsSite, quigon);
        scn.AttachCardsTo(obi, obisaber);
        scn.AttachCardsTo(scn.GetLSCard("trooper"), jedisaber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPass();
        scn.LSUseCardAction(obisaber, "Add 1 to Force drain");
        passUntilOffered(scn, jedisaber);
        scn.LSUseCardAction(jedisaber, "Add 1 to Force drain");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        return scn.GetDSLostPileCount();
    }

    @Test
    public void IFindYourLackOfFaithDisturbingLosesOnlyTwoForceToADrainAtOpponentsNabooSite() {
        var scn = GetScenario();
        var naboo = scn.GetLSCard("naboo");
        assertEquals(2, forceLostToDrainWithTwoLightsabers(scn, naboo, naboo));
    }

    @Test
    public void IFindYourLackOfFaithDisturbingDoesNotLimitTheDrainWhenOnlyOneJediIsOnNaboo() {
        var scn = GetScenario();
        assertEquals(3, forceLostToDrainWithTwoLightsabers(scn, scn.GetLSCard("naboo"), scn.GetLSStartingLocation()));
    }

    @Test
    public void IFindYourLackOfFaithDisturbingDoesNotLimitADrainAtYourOwnNabooSite() {
        var scn = GetScenario();
        var plains = scn.GetDSCard("plains");
        assertEquals(4, forceLostToDrainWithTwoLightsabers(scn, plains, plains));
    }

    @Test
    public void IFindYourLackOfFaithDisturbingLetsWellHandleThisTargetOnlyDroidsAndSpies() {
        var scn = GetScenario();
        var hallway = scn.GetLSCard("hallway");
        var objective = objectiveOnTable(scn);

        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard("obi"), scn.GetDSCard("trooper"), scn.GetDSCard("garindan"), scn.GetDSCard("droid"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(objective, "Target character");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("garindan"), scn.GetDSCard("droid")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.LSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid"));
    }

    /** We'll Handle This / Duel Of The Fates on the Light Side's side of table, with the shield also on table. */
    private PhysicalCardImpl objectiveOnTable(VirtualTableScenario scn) {
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, "13_46");
        scn.StartGame();
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.LS, true, false, false);
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("lack"));
        return objective;
    }

    /** Obi-Wan, with two combat cards, starts a lightsaber combat with Maul and uses one of them for his first destiny. */
    private void opponentUsesACombatCardForTheirFirstDestiny(VirtualTableScenario scn) {
        var hallway = scn.GetLSCard("hallway");
        var obi = scn.GetLSCard("obi");
        var maul = scn.GetDSCard("maul");
        var inner = scn.GetLSCard("inner");
        var objective = objectiveOnTable(scn);

        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, obi, maul);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLSSideOfTable(inner);
        var first = scn.GetLSCard("filler-01");
        var second = scn.GetLSCard("filler-02");
        scn.MoveCardsToLSHand(first, second);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        scn.LSUseCardAction(inner, "Place combat card under your Jedi");
        scn.LSChooseCard(obi);
        scn.LSChooseCard(first);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(inner, "Place combat card under your Jedi");
        scn.LSChooseCard(obi);
        scn.LSChooseCard(second);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(objective, "Initiate lightsaber combat");
        scn.LSChooseCard(obi);
        scn.LSChooseCard(maul);
        passUntilOffered(scn, inner);
        scn.LSUseCardAction(inner, "Use combat card");
        scn.LSChooseCard(first);
    }

    private static void passUntilOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.LSCardActionAvailable(card));
    }

    @Test
    public void IFindYourLackOfFaithDisturbingLimitsOpponentToOneCombatCardPerTurn() {
        var scn = GetScenario();
        opponentUsesACombatCardForTheirFirstDestiny(scn);
        int reserve = scn.GetLSReserveDeckCount();
        for (int i = 0; i < 40 && scn.GetLSReserveDeckCount() == reserve; i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("inner")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        // the second destiny came from the Reserve Deck
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("obi")).size());
    }

    @Test
    public void IFindYourLackOfFaithDisturbingAllowsASecondCombatCardWhileDeepHatredIsOnTable() {
        var scn = GetScenario();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hatred"));
        opponentUsesACombatCardForTheirFirstDestiny(scn);
        passUntilOffered(scn, scn.GetLSCard("inner"));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("inner"), "Use combat card"));
    }
}
