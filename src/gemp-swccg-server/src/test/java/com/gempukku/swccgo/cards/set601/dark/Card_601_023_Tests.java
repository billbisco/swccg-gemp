package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo (a smuggler)
                    put("chewie", "216_23"); // Chewbacca, Defender Of Kashyyyk (a Wookiee, not a smuggler)
                    put("luke", "1_19");
                    put("leia", "1_17"); // Leia Organa (a spy)
                }},
                new HashMap<>() {{
                    put("probot", "601_23");
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ProbotStatsAreCorrect() {
        /**
         * Title: Probot
         * Side: Dark
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 3
         * Armor: 3
         * Forfeit: 5
         * Icons: Droid, Hoth, Presence, Legacy Block 6
         * Keywords: Spy
         * Set: Virtual Block 6
         * Lore: Spy.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("probot").getBlueprint();

        assertEquals("Probot", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Spy.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
            add(Icon.PRESENCE);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(boolean probot) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        if (probot) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probot"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void ProbotDrawsOneBattleDestinyIfNotAbleToOtherwise() {
        assertEquals(1, Battle(true).GetDSBattleDestinyCount());
        assertEquals(0, Battle(false).GetDSBattleDestinyCount());
    }

    @Test
    public void ProbotIsPowerPlusTwoWithOpponentsSmugglerOrWookiee() {
        for (String card : new String[]{"han", "chewie", "luke"}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probot"));
            assertEquals(3, scn.GetPower(scn.GetDSCard("probot")));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(card));
            assertEquals(card.equals("luke") ? 3 : 5, scn.GetPower(scn.GetDSCard("probot")));
        }
    }

    private VirtualTableScenario MovePhase(boolean here, int force) {
        var scn = Start();
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("probot"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("probot"), "'Break cover'"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void ProbotUsesOneForceDuringYourMovePhaseToBreakCoverOfOpponentsUndercoverSpyAtSameSite() {
        var scn = MovePhase(true, 1);
        assertTrue(scn.GetLSCard("leia").isUndercover());
        scn.DSUseCardAction(scn.GetDSCard("probot"), "'Break cover'");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("leia").isUndercover());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void ProbotBreaksNoCoverElsewhereOrWithoutForce() {
        var scn = MovePhase(false, 1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("probot"), "'Break cover'"));
        scn = MovePhase(true, 0);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("probot"), "'Break cover'"));
    }

    @Test
    public void ProbotIsImmuneToAttritionLessThanThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probot"));
        assertEquals(3, AttritionImmunity(scn, scn.GetDSCard("probot")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
