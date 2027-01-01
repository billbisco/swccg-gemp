package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_13_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("plan", "8_35");
                }},
                new HashMap<>() {{
                    put("order", "13_54");
                    put("tie", "9_175");
                    put("system", "1_282");
                }},
                10,
                10,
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
    public void BattleOrderShieldStatsAndKeywordsAreCorrect() {
        /**
         * Title: Battle Order
         * Type: Defensive Shield
         * Game Text: Plays on table. Unless Battle Plan on table, for either player to initiate a Force drain,
         *         that player must first use 3 Force unless that player occupies a battleground site and a battleground system.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals(Title.Battle_Order, card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void BattleOrderRequiresThreeForceToDrainUnlessOccupyingBattlegroundSiteAndSystem() {
        var scn = GetScenario();

        var order = scn.GetDSCard("order");
        var trooper = scn.GetDSFiller(1);
        var tie = scn.GetDSCard("tie");
        var site = scn.GetDSStartingLocation();
        var system = scn.GetDSCard("system");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLocation(site, trooper);

        float siteOnly = scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS);
        assertEquals(3, siteOnly, scn.epsilon);

        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, tie);

        float siteAndSystem = scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS);
        assertEquals(0, siteAndSystem, scn.epsilon);
    }

    /** Force Dark Side uses for a Force drain at its starting site. */
    private int ForceUsedToDrain(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(site);
        scn.PassForceUseResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BattleOrderMakesYouUseThreeForceToDrainWithoutABattlegroundSystem() {
        //test1: occupying only a battleground site
        //test2: occupying a battleground site and a battleground system
        //test3: with Battle Plan on table, only Battle Plan's own 3 Force is used, not 6
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        assertEquals(3, ForceUsedToDrain(scn)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("tie"));
        assertEquals(0, ForceUsedToDrain(scn)); //test2

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("plan"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        assertEquals(3, ForceUsedToDrain(scn)); //test3
    }

    @Test
    public void BattleOrderStopsAForceDrainYouCannotPayFor() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(2);
        scn.LSDecided(2);
        scn.PassActivateActions();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2, scn.GetDSForcePileCount());
        assertFalse(scn.DSForceDrainAvailable(site));
    }

    @Test
    public void BattleOrderAppliesToOpponentToo() {
        //test1: opponent occupying only a site uses 3 Force
        //test2: opponent occupying a battleground site and a battleground system uses none
        var scn = GetScenario();
        assertEquals(3, ForceUsedByLightSide(scn, false)); //test1
        assertEquals(0, ForceUsedByLightSide(GetScenario(), true)); //test2
    }

    private int ForceUsedByLightSide(VirtualTableScenario scn, boolean occupySystem) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        if (occupySystem)
            scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("xwing"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(site);
        scn.PassForceUseResponses();
        return force - scn.GetLSForcePileCount();
    }
}
