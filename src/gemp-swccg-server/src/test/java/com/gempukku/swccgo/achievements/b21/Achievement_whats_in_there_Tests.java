package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * What's In There? (whats-in-there), Plays group, 1 point, Light Side.
 * Catalog wording: "An opponent's Failure At The Cave suspends your Jedi Test, or you fail a Jedi Test while an opponent's Broken Concentration is on table."
 * The inverse row of Failure At The Cave. Cards and table: see {@link CaveTable}. The near miss is a failed Jedi Test
 * without Broken Concentration.
 */
public class Achievement_whats_in_there_Tests {
    private static final String ID = "whats-in-there";

    @Test
    public void WhatSInThereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("What's In There?", row.name());
        assertEquals("An opponent's Failure At The Cave suspends your Jedi Test, or you fail a Jedi Test while an opponent's Broken Concentration is on table.", row.description());
        assertEquals(1, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FailureAtTheCaveSuspendsGreatWarriorEarningItForLightOnly() {
        var scn = CaveTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CaveTable.greatWarriorOnTheCave(scn);
        CaveTable.failureAtTheCaveOnLuke(scn);

        assertEquals(scn.GetLSCard("luke"), scn.GetLSCard("warrior").getTargetedCard(scn.gameState(), TargetId.JEDI_TEST_APPRENTICE));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeFailsJediTestOneUnderBrokenConcentrationEarningItForLightOnly() {
        var scn = CaveTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("broken"));
        CaveTable.greatWarriorOnTheCave(scn);
        CaveTable.lukeFailsJediTestOne(scn);

        assertTrue(scn.GetLSCard("warrior").getZone().isInPlay());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeFailsJediTestOneWithoutBrokenConcentrationEarnsNothing() {
        var scn = CaveTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CaveTable.greatWarriorOnTheCave(scn);
        CaveTable.lukeFailsJediTestOne(scn);

        assertTrue(scn.GetLSCard("warrior").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
