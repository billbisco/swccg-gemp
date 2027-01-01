package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_8_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plan", "8_35");
                    put("rebel", "1_28");
                    put("kessel", "1_126");
                    put("alter", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("order", "8_118");
                    put("trooper", "1_194");
                    put("tie", "1_304");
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
    public void BattleOrderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals("Battle Order", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Force the player uses to drain at the Light Side starting site after activating this much; -1 if it may not. */
    private int DrainCost(VirtualTableScenario scn, boolean dark, int force) {
        var site = scn.GetLSStartingLocation();
        if (dark) {
            scn.SkipToDSTurn();
            scn.DrainDSForcePileTo(0);
            scn.DSChooseAction("Activate Force");
            scn.DSDecided(force);
            scn.LSExpectDecision("Choose amount of Force to allow opponent to activate");
            scn.LSDecided(force);
        }
        else {
            scn.SkipToLSTurn();
            scn.DrainLSForcePileTo(0);
            scn.LSChooseAction("Activate Force");
            scn.LSDecided(force);
            scn.DSExpectDecision("Choose amount of Force to allow opponent to activate");
            scn.DSDecided(force);
        }
        scn.PassActivateActions();
        assertEquals(Phase.CONTROL, scn.GetCurrentPhase());
        assertEquals(force, dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount());
        if (dark ? !scn.DSForceDrainAvailable(site) : !scn.LSForceDrainAvailable(site))
            return -1;
        if (dark)
            scn.DSForceDrainAt(site);
        else
            scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        return force - (dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount());
    }

    @Test
    public void BattleOrderEitherPlayerMustUseThreeForceToInitiateForceDrain() {
        var scn = GetScenario();
        //test1: Dark Side
        //test2: Light Side
        for (var dark : new boolean[] {true, false}) {
            scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), dark ? scn.GetDSCard("trooper") : scn.GetLSCard("rebel"));
            assertEquals(3, DrainCost(scn, dark, 3)); //test1 test2
        }
    }

    @Test
    public void BattleOrderForceDrainMayNotBeInitiatedWithTwoForce() {
        var scn = GetScenario();
        var order = scn.GetDSCard("order");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.SkipToLSTurn();
        assertEquals(-1, DrainCost(scn, true, 2));
    }

    @Test
    public void BattleOrderPlayerWhoOccupiesBattlegroundSiteAndSystemForceDrainsForFree() {
        var scn = GetScenario();
        //test1: site and system: free
        //test2: the opponent still pays
        var order = scn.GetDSCard("order");
        var trooper = scn.GetDSCard("trooper");
        var tie = scn.GetDSCard("tie");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLocation(kessel, tie);
        scn.SkipToLSTurn();
        assertEquals(0, DrainCost(scn, true, 3)); //test1
        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("tie"));
        assertEquals(3, DrainCost(scn, false, 3)); //test2
    }

    @Test
    public void BattleOrderAddsNoSecondForceDrainCostWhileBattlePlanOnTable() {
        var scn = GetScenario();
        var order = scn.GetDSCard("order");
        var plan = scn.GetLSCard("plan");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rebel);
        assertEquals(3, DrainCost(scn, false, 3)); //Battle Plan's own cost
    }

    @Test
    public void BattleOrderYouInitiateBattlesForFree() {
        var scn = GetScenario();
        //test1: Dark Side for free
        //test2: Light Side for 1 Force
        for (var dark : new boolean[] {true, false}) {
            scn = GetScenario();
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
            if (dark) {
                scn.SkipToPhase(Phase.BATTLE);
                int force = scn.GetDSForcePileCount();
                scn.DSUseCardAction(site, "free");
                scn.PassAllResponses();
                assertTrue(scn.IsActiveBattle());
                assertEquals(force, scn.GetDSForcePileCount()); //test1
            }
            else {
                scn.SkipToLSTurn(Phase.BATTLE);
                int force = scn.GetLSForcePileCount();
                scn.LSInitiateBattle(site);
                assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
            }
        }
    }

    @Test
    public void BattleOrderIsImmuneToAlter() {
        var scn = GetScenario();
        var order = scn.GetDSCard("order");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
