package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Three copies of one non-unique title among that player's participating cards. */
public class AttritionAbilityAwardsTests {
    @Test
    public void threeCopiesOfOneNonUniqueTitleEarnsInForce() {
        List<EarnedAchievement> awards = AttritionAbilityAwards.inForce("Luke", List.of(
                card("Rebel Trooper", false),
                card("Rebel Trooper", false),
                card("Rebel Trooper", false)));

        assertEquals(1, awards.size());
        assertEquals("Luke", awards.get(0).playerId());
        assertEquals(AttritionAbilityAwards.IN_FORCE, awards.get(0).achievementId());
        assertEquals("Rebel Trooper", awards.get(0).detail());
    }

    @Test
    public void fourCopiesEarnsOnce() {
        List<EarnedAchievement> awards = AttritionAbilityAwards.inForce("Luke", List.of(
                card("Rebel Trooper", false),
                card("Rebel Trooper", false),
                card("Rebel Trooper", false),
                card("Rebel Trooper", false)));

        assertEquals(1, awards.size());
        assertEquals("Rebel Trooper", awards.get(0).detail());
    }

    @Test
    public void twoCopiesEarnNothing() {
        assertTrue(AttritionAbilityAwards.inForce("Luke", List.of(
                card("Rebel Trooper", false),
                card("Rebel Trooper", false))).isEmpty());
    }

    @Test
    public void threeUniqueCopiesEarnNothing() {
        assertTrue(AttritionAbilityAwards.inForce("Luke", List.of(
                card("Luke Skywalker", true),
                card("Luke Skywalker", true),
                card("Luke Skywalker", true))).isEmpty());
    }

    @Test
    public void aUniqueCopyDoesNotCountTowardThree() {
        assertTrue(AttritionAbilityAwards.inForce("Vader", List.of(
                card("Stormtrooper", false),
                card("Stormtrooper", false),
                card("Stormtrooper", true))).isEmpty());
    }

    @Test
    public void differentTitlesDoNotAdd() {
        assertTrue(AttritionAbilityAwards.inForce("Luke", List.of(
                card("Rebel Trooper", false),
                card("Rebel Trooper", false),
                card("Stormtrooper", false))).isEmpty());
    }

    @Test
    public void eachQualifyingTitleEarnsItsOwnRow() {
        List<EarnedAchievement> awards = AttritionAbilityAwards.inForce("Luke", List.of(
                card("Rebel Trooper", false),
                card("Stormtrooper", false),
                card("Rebel Trooper", false),
                card("Stormtrooper", false),
                card("Rebel Trooper", false),
                card("Stormtrooper", false)));

        assertEquals(2, awards.size());
        assertEquals("Rebel Trooper", awards.get(0).detail());
        assertEquals("Stormtrooper", awards.get(1).detail());
        assertEquals(AttritionAbilityAwards.IN_FORCE, awards.get(0).achievementId());
        assertEquals(AttritionAbilityAwards.IN_FORCE, awards.get(1).achievementId());
    }

    @Test
    public void nullPlayerOrListEarnsNothing() {
        assertTrue(AttritionAbilityAwards.inForce(null, List.of(
                card("Rebel Trooper", false),
                card("Rebel Trooper", false),
                card("Rebel Trooper", false))).isEmpty());
        assertTrue(AttritionAbilityAwards.inForce("Luke", null).isEmpty());
    }

    private static AttritionAbilityAwards.ParticipatingCard card(String title, boolean unique) {
        return new AttritionAbilityAwards.ParticipatingCard(title, unique);
    }
}
