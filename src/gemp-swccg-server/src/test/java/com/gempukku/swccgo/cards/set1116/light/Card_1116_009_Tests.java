package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

public class Card_1116_009_Tests {
    private VirtualTableScenario scenario() {
        StartingSetup objectivesOutsideDeck = new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                return new HashMap<>() {{ put("original", "1116_11"); put("legacy", "1250_78"); }};
            }
            @Override public void Setup(VirtualTableScenario s) { }
        };
        return new VirtualTableScenario(new HashMap<>() {{
            put("clone", "1116_9"); put("palpatine", "12_28"); put("luke", "1_19"); put("leader", "9_9"); put("jedi", "1_21"); put("dock", "12_74"); put("plains", "12_79");
        }}, new HashMap<>(), 35, 35, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                objectivesOutsideDeck, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CloneTrooperStatsIconsAndKeywordsAreCorrect() {
        var s = scenario(); var bp = s.GetLSCard("clone").getBlueprint();
        assertEquals("Clone Trooper", bp.getTitle()); assertFalse(bp.hasVirtualSuffix());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet()); assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), s.epsilon); assertEquals(2, bp.getDeployCost(), s.epsilon);
        assertEquals(2, bp.getPower(), s.epsilon); assertEquals(2, bp.getAbility(), s.epsilon);
        assertEquals(3, bp.getForfeit(), s.epsilon); assertEquals(4, bp.getArmor(), s.epsilon);
        s.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.REPUBLIC)));
        s.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.REPUBLIC, Icon.A_NEW_HOPE, Icon.EPISODE_I,
                Icon.WARRIOR)));
        s.BlueprintKeywordCheck(bp, new ArrayList<>(List.of(Keyword.HEROIC, Keyword.CLONE_TROOPER)));
    }

    /** Puts the given objective on table with its They Will Be Lost And Confused side up. */
    private void flipObjective(VirtualTableScenario s, String name) {
        var objective = s.GetLSCard(name); s.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true); s.gameState().flipCard(s.game(), objective, true);
        assertEquals("They Will Be Lost And Confused", objective.getBlueprint().getTitle());
    }

    private int drainTotalAt(VirtualTableScenario s, PhysicalCardImpl site) {
        s.SkipToLSTurn(Phase.CONTROL);
        s.LSForceDrainAt(site); s.PassForceDrainStartResponses();
        return (int) s.GetForceDrainTotal();
    }

    @Test
    public void CloneTrooperTheyWillBeLostAndConfusedAddsOneToDrainsAtTheClonesSite() {
        var s = scenario(); s.StartGame(); var dock = s.GetLSCard("dock");
        s.MoveLocationToTable(dock); s.MoveCardsToLocation(dock, s.GetLSCard("clone"));
        flipObjective(s, "original");
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, s.GetLSCard("original").getBlueprint().getExpansionSet());
        assertEquals(2, drainTotalAt(s, dock));
    }

    private int drainAtOtherSite(boolean objectiveBack) {
        var s = scenario(); s.StartGame(); var dock = s.GetLSCard("dock"); var plains = s.GetLSCard("plains");
        s.MoveLocationToTable(dock); s.MoveLocationToTable(plains);
        s.MoveCardsToLocation(dock, s.GetLSCard("clone")); s.MoveCardsToLocation(plains, s.GetLSCard("luke"));
        if (objectiveBack) flipObjective(s, "original");
        return drainTotalAt(s, plains);
    }

    @Test
    public void CloneTrooperTheyWillBeLostAndConfusedDoesNotAddToDrainsAtAnotherSite() {
        assertEquals(drainAtOtherSite(false), drainAtOtherSite(true));
    }

    private void assertPowerAndForfeitBonus(int bonus, boolean coruscant, String companion) {
        var s = scenario(); s.StartGame(); var clone = s.GetLSCard("clone");
        var dock = s.GetLSCard("dock"); s.MoveLocationToTable(dock);
        var site = coruscant ? dock : s.GetLSStartingLocation();
        s.MoveCardsToLocation(site, clone);
        if (companion != null) s.MoveCardsToLocation(site, s.GetLSCard(companion));
        assertEquals(2 + bonus, s.GetPower(clone)); assertEquals(3 + bonus, s.GetForfeit(clone));
    }

    @Test
    public void CloneTrooperIsPowerAndForfeitPlusOneOnCoruscantAloneOrWithAnotherCharacter() {
        assertPowerAndForfeitBonus(1, true, null);
        assertPowerAndForfeitBonus(1, true, "luke");
    }

    @Test
    public void CloneTrooperIsPowerAndForfeitPlusTwoOnCoruscantWithAJediOrLeader() {
        assertPowerAndForfeitBonus(2, true, "jedi");
        assertPowerAndForfeitBonus(2, true, "leader");
    }

    @Test
    public void CloneTrooperGainsNothingElsewhereEvenWithAJedi() {
        assertPowerAndForfeitBonus(0, false, "jedi");
    }

    @Test
    public void CloneTrooperJediAtAnotherCoruscantSiteDoesNotAddTheSecondBonus() {
        var s = scenario(); s.StartGame(); var clone = s.GetLSCard("clone");
        s.MoveLocationToTable(s.GetLSCard("dock")); s.MoveLocationToTable(s.GetLSCard("plains"));
        s.MoveCardsToLocation(s.GetLSCard("dock"), clone); s.MoveCardsToLocation(s.GetLSCard("plains"), s.GetLSCard("jedi"));
        assertEquals(3, s.GetPower(clone));
    }

    private float palpatineImmunity(String objective) {
        var s = scenario(); s.StartGame(); var palpatine = s.GetLSCard("palpatine");
        s.MoveCardsToLocation(s.GetLSStartingLocation(), s.GetLSCard("clone"));
        s.MoveCardsToLocation(s.GetDSStartingLocation(), palpatine);
        if (objective != null) flipObjective(s, objective);
        return s.game().getModifiersQuerying().getImmunityToAttritionLessThan(s.gameState(), palpatine);
    }

    @Test
    public void CloneTrooperMakesPalpatineImmuneToAttritionWithTheVirtualSet16ObjectiveOnly() {
        assertTrue(palpatineImmunity(null) < 6);
        assertTrue(palpatineImmunity("legacy") < 6);
        assertEquals(Float.MAX_VALUE, palpatineImmunity("original"), 0);
    }

    @Test
    public void CloneTrooperDoesNotAddToDrainsWithTheBlock5Objective() {
        var s = scenario(); s.StartGame(); var dock = s.GetLSCard("dock");
        s.MoveLocationToTable(dock); s.MoveCardsToLocation(dock, s.GetLSCard("clone"));
        flipObjective(s, "legacy");
        assertEquals(1, drainTotalAt(s, dock));
    }
}
