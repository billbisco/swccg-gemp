package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plan", "8_35");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("stew", "1_72");
                }},
                new HashMap<>() {{
                    put("combo", "12_129");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("tatooine", "1_289");
                    put("devastator", "1_302");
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
    public void BattleOrderAndFirstStrikeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Battle Order & First Strike", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BattleOrderAndFirstStrikeHasBothTitles() {
        var scn = GetScenario();
        assertTrue(Filters.title(Title.Battle_Order).accepts(scn.game(), scn.GetDSCard("combo")));
        assertTrue(Filters.title(Title.First_Strike).accepts(scn.game(), scn.GetDSCard("combo")));
    }

    private VirtualTableScenario comboOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("combo"));
        return scn;
    }

    @Test
    public void BattleOrderAndFirstStrikeLetsOnlyYouInitiateBattlesForFree() {
        var scn = comboOnTable();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(site, "Initiate battle for free");
        scn.PassBattleStartResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetDSForcePileCount());

        var opponents = comboOnTable();
        opponents.MoveCardsToLocation(site(opponents), opponents.GetDSCard("vader"), opponents.GetLSCard("luke"));
        opponents.SkipToLSTurn(Phase.BATTLE);
        force = opponents.GetLSForcePileCount();
        assertFalse(opponents.LSCardActionAvailable(site(opponents), "for free"));
        opponents.LSInitiateBattle(site(opponents));
        opponents.PassAllResponses();
        assertEquals(force - 1, opponents.GetLSForcePileCount());
    }

    private PhysicalCardImpl site(VirtualTableScenario scn) {
        return scn.GetDSStartingLocation();
    }

    /** Light Side holds Beru Stew, which costs nothing to play, in a battle; it has the given Force left. */
    private VirtualTableScenario battleWithBeruStew(boolean darkInitiates, int force) {
        var scn = comboOnTable();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (darkInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureLSForcePile(force);
            scn.DrainLSForcePileTo(force);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            scn.DSPass();
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(force + 1);
            scn.DrainLSForcePileTo(force + 1);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void BattleOrderAndFirstStrikeMakesOpponentUseOneForceToPlayInterruptInBattleYouInitiate() {
        var scn = battleWithBeruStew(true, 1);
        scn.LSPlayCard(scn.GetLSCard("stew"));
        scn.PassAllResponses();
        //1 used, then 2 activated by Beru Stew
        assertEquals(2, scn.GetLSForcePileCount());

        var withoutForce = battleWithBeruStew(true, 0);
        assertFalse(withoutForce.LSCardPlayAvailable(withoutForce.GetLSCard("stew")));
    }

    @Test
    public void BattleOrderAndFirstStrikeDoesNotTaxInterruptsInBattleOpponentInitiates() {
        var scn = battleWithBeruStew(false, 0);
        scn.LSPlayCard(scn.GetLSCard("stew"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSForcePileCount());
    }

    /** Dark Side's control phase with a Stormtrooper controlling Chasm Walkway, with the given Force. */
    private VirtualTableScenario darkControlPhase(boolean occupiesSystem, boolean battlePlan, int force) {
        var scn = comboOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        if (occupiesSystem) {
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
        }
        if (battlePlan) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("plan"));
        }
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        //activates no Force
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        return scn;
    }

    @Test
    public void BattleOrderAndFirstStrikeForceDrainCostsYouThreeForce() {
        var scn = darkControlPhase(false, false, 3);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        scn.PassForceDrainStartResponses();
        assertEquals(0, scn.GetDSForcePileCount());

        var twoForce = darkControlPhase(false, false, 2);
        assertFalse(twoForce.DSForceDrainAvailable(twoForce.GetLSStartingLocation()));
    }

    @Test
    public void BattleOrderAndFirstStrikeForceDrainIsFreeIfYouOccupyBattlegroundSystemAndSite() {
        var scn = darkControlPhase(true, false, 0);
        assertTrue(scn.DSForceDrainAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void BattleOrderAndFirstStrikeAddsNoForceDrainCostWithBattlePlanOnTable() {
        //the 3 Force used are for Battle Plan itself
        var scn = darkControlPhase(false, true, 3);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        scn.PassForceDrainStartResponses();
        assertTrue(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BattleOrderAndFirstStrikeForceDrainCostsOpponentThreeForceUnlessOccupyingBattlegroundSystemAndSite() {
        for (boolean occupiesSystem : new boolean[]{false, true}) {
            var scn = comboOnTable();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            if (occupiesSystem) {
                scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
            }
            scn.LSActivateForceCheat(3);
            scn.SkipToLSTurn(Phase.CONTROL);
            int force = scn.GetLSForcePileCount();
            scn.LSForceDrainAt(scn.GetLSStartingLocation());
            scn.PassForceUseResponses();
        scn.PassForceDrainStartResponses();
            assertEquals(occupiesSystem ? force : force - 3, scn.GetLSForcePileCount());
        }
    }
}
