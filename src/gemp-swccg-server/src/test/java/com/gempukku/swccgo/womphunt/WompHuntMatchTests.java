package com.gempukku.swccgo.womphunt;

import org.junit.Test;

import java.util.Map;
import java.util.Random;

import static org.junit.Assert.*;

public class WompHuntMatchTests {
    @Test
    public void WavesFollowTheSitesThenTheBossThenTheCanyonAgain() {
        WompHuntMatch.Plan first = WompHuntMatch.plan(1, 1);
        assertEquals(WompHuntMatch.Site.BEGGARS, first.site);
        assertEquals(4, first.pack);
        assertFalse(first.boss);
        assertEquals(0, first.scurriers);

        assertEquals(WompHuntMatch.Site.FARM, WompHuntMatch.plan(2, 1).site);
        assertEquals(WompHuntMatch.Site.EISLEY, WompHuntMatch.plan(11, 1).site);

        WompHuntMatch.Plan boss = WompHuntMatch.plan(12, 1);
        assertTrue(boss.boss);
        assertEquals("Djas Puhr", boss.vipName);
        assertEquals(1, boss.vipPower);
        assertEquals(4, boss.vipAbility);

        WompHuntMatch.Plan again = WompHuntMatch.plan(13, 1);
        assertEquals(WompHuntMatch.Site.BEGGARS, again.site);
        assertFalse(again.boss);
        assertTrue(again.pack > first.pack);

        WompHuntMatch.Plan laterBoss = WompHuntMatch.plan(24, 1);
        assertEquals("Obi-Wan Kenobi", laterBoss.vipName);
        assertEquals(5, laterBoss.vipPower);
        assertEquals(6, laterBoss.vipAbility);
        assertEquals(WompHuntMatch.Weapon.SABER, laterBoss.vipWeapon);

        assertTrue(WompHuntMatch.plan(1, 8).pack > WompHuntMatch.plan(1, 1).pack);
    }

    @Test
    public void FerocityIsOneDestinyPlusTheOtherRatsAndATieDoesNotEat() {
        assertEquals(5, WompHuntMatch.wompFerocity(3, 2, false));
        assertEquals(4, WompHuntMatch.wompFerocity(3, 0, true));
        assertEquals(2, WompHuntMatch.scurrierFerocity(false, false));
        assertEquals(4, WompHuntMatch.scurrierFerocity(true, false));
        assertEquals(5, WompHuntMatch.scurrierFerocity(true, true));
        assertFalse(WompHuntMatch.eaten(2, 2, 3, 0));
        assertTrue(WompHuntMatch.eaten(3, 2, 3, 0));
        assertFalse(WompHuntMatch.eaten(4, 3, 4, 2));
        assertTrue(WompHuntMatch.eaten(6, 3, 4, 2));
        assertFalse(WompHuntMatch.fightWins(4, 4));
        assertTrue(WompHuntMatch.fightWins(5, 4));
        assertEquals(0, WompHuntMatch.zoneOwner(100, 1));
        assertEquals(0, WompHuntMatch.zoneOwner(100, 2));
        assertEquals(1, WompHuntMatch.zoneOwner(700, 2));
    }

    @Test
    public void ASecondRatCountsAndATieLeavesLukeStanding() {
        WompHuntMatch match = solo(10_000);
        for (int i = 2; i < match.pests.size(); i++)
            match.pest(i).alive = false;
        WompHuntMatch.Npc luke = match.npcNamed("Luke");
        assertEquals(2, luke.power);
        assertEquals(3, luke.ability);
        match.movePestTo(0, luke.x, luke.y);
        match.queueDestiny(1);
        match.advanceTo(10_050);
        assertTrue(luke.alive);
        assertEquals(0, match.hunter("Solo").strikes);
        Map<String, Object> clip = clips(match).get(0);
        assertEquals(1, clip.get("destiny"));
        assertEquals(1, clip.get("others"));
        assertEquals(2, clip.get("ferocity"));
        assertEquals(Boolean.FALSE, clip.get("eaten"));
    }

    @Test
    public void ThreeStrikesFiresThatPlayerAndTheTableEndsWhenTheLastOneIsFired() {
        WompHuntMatch match = solo(20_000);
        eatAll(match, 20_000);
        assertEquals(2, match.hunter("Solo").strikes);
        assertFalse(match.hunter("Solo").fired);
        assertTrue((Boolean) match.snapshot("Solo", 20_100).get("traveling"));
        match.advanceTo(20_100 + WompHuntMatch.TRAVEL_MS + 50);
        assertEquals(2, match.wave);
        WompHuntMatch.Npc farmer = match.npcs.get(0);
        match.movePestTo(0, farmer.x, farmer.y);
        match.queueDestiny(7);
        match.advanceTo(20_100 + WompHuntMatch.TRAVEL_MS + 80);
        assertTrue(match.hunter("Solo").fired);
        assertTrue(match.over());
    }

    @Test
    public void TwoPlayersTakeStrikesForTheirOwnHalf() {
        WompHuntMatch match = new WompHuntMatch("AB12", "Left", 2, new Random(1));
        match.join("Left");
        match.join("Right");
        match.start(30_000);
        WompHuntMatch.Npc left = match.npcs.get(0);
        WompHuntMatch.Npc right = match.npcs.get(1);
        assertEquals(0, WompHuntMatch.zoneOwner(left.x, 2));
        assertEquals(1, WompHuntMatch.zoneOwner(right.x, 2));
        match.movePestTo(0, right.x, right.y);
        match.queueDestiny(7);
        match.advanceTo(30_040);
        assertEquals(0, match.hunter("Left").strikes);
        assertEquals(1, match.hunter("Right").strikes);
        assertFalse(match.over());
    }

    @Test
    public void SupersTakeHitsOnlyDuringALungeAndTheFirstHitScoresOnce() {
        WompHuntMatch match = solo(40_000);
        match.jumpToWave(5, 40_000);
        WompHuntMatch.Pest superRat = null;
        for (WompHuntMatch.Pest pest : match.pests)
            if (pest.superPest())
                superRat = pest;
        assertNotNull(superRat);
        int index = match.pests.indexOf(superRat);
        match.movePestTo(index, 100, 100);
        match.hunter("Solo").aimX = 100;
        match.hunter("Solo").aimY = 100;
        match.aim("Solo", 100, 100, true, 40_000);
        assertEquals(0, superRat.hits);
        assertEquals(0, match.hunter("Solo").score);
        match.forceLunge(index, 50_000);
        match.aim("Solo", 100, 100, true, 40_010);
        match.aim("Solo", 100, 100, true, 40_020);
        assertEquals(2, superRat.hits);
        assertEquals(350, match.hunter("Solo").score);
    }

    @Test
    public void AbilityFourFightsBackAndAMissStillDrawsTheRatsDestiny() {
        WompHuntMatch match = solo(50_000);
        match.jumpToWave(8, 50_000);
        WompHuntMatch.Npc luke = match.npcNamed("Luke Skywalker");
        assertEquals(3, luke.power);
        assertEquals(4, luke.ability);
        WompHuntMatch.Pest rat = firstWomp(match);
        for (WompHuntMatch.Pest pest : match.pests)
            if (pest != rat)
                pest.alive = false;
        match.movePestTo(match.pests.indexOf(rat), luke.x, luke.y);
        match.queueDestiny(2);
        match.advanceTo(50_040);
        assertFalse(rat.alive);
        assertTrue(luke.alive);
        assertEquals(0, match.hunter("Solo").strikes);

        match.jumpToWave(8, 60_000);
        luke = match.npcNamed("Luke Skywalker");
        rat = firstWomp(match);
        for (WompHuntMatch.Pest pest : match.pests)
            if (pest != rat)
                pest.alive = false;
        match.movePestTo(match.pests.indexOf(rat), luke.x, luke.y);
        match.queueDestiny(1, 0, 0);
        match.advanceTo(60_040);
        assertTrue(rat.alive);
        Map<String, Object> clip = clips(match).get(0);
        assertEquals("miss", clip.get("fight"));
        assertEquals(0, clip.get("destiny"));
        assertEquals(0, clip.get("addedDestiny"));
    }

    @Test
    public void AScurrierShowsNoDestinyCard() {
        WompHuntMatch match = solo(70_000);
        match.jumpToWave(4, 70_000);
        WompHuntMatch.Pest scurrier = null;
        for (WompHuntMatch.Pest pest : match.pests)
            if (pest.scurrier)
                scurrier = pest;
        assertNotNull(scurrier);
        WompHuntMatch.Npc npc = match.npcs.get(0);
        match.movePestTo(match.pests.indexOf(scurrier), npc.x, npc.y);
        match.advanceTo(70_040);
        Map<String, Object> clip = clips(match).get(0);
        assertNull(clip.get("destiny"));
        assertEquals(2, clip.get("ferocity"));
        assertEquals(Boolean.TRUE, clip.get("eaten"));
    }

    @Test
    public void APersonWalksUntilAPestIsCloseThenRuns() {
        WompHuntMatch match = solo(15_000);
        WompHuntMatch.Npc luke = match.npcNamed("Luke");
        for (int i = 0; i < match.pests.size(); i++)
            match.movePestTo(i, 10, 10);
        double y0 = luke.y;
        match.advanceTo(15_120);
        assertFalse(luke.running);
        double walked = luke.y - y0;
        match.movePestTo(0, luke.x, luke.y - 80);
        y0 = luke.y;
        match.advanceTo(15_240);
        assertTrue(luke.running);
        assertTrue(luke.y - y0 > walked);
        assertEquals(Boolean.TRUE, npcRow(match, "Luke").get("running"));
    }

    @Test
    public void ThePackDoesNotGrowAndClearingItOpensTheNextSite() {
        WompHuntMatch match = solo(80_000);
        assertEquals(4, match.pests.size());
        int id = match.pest(0).id;
        match.advanceTo(80_200);
        assertEquals(4, match.pests.size());
        assertEquals(id, match.pest(0).id);
        for (int i = 0; i < match.pests.size(); i++) {
            match.movePestTo(i, 10, 10);
            match.aim("Solo", 10, 10, true, 80_200 + i + 1);
        }
        assertEquals(0, match.livingPests());
        assertTrue((Boolean) match.snapshot("Solo", 80_300).get("traveling"));
        match.advanceTo(80_300 + WompHuntMatch.TRAVEL_MS + 20);
        assertEquals(2, match.wave);
        assertEquals("Farm", match.snapshot("Solo", 80_300 + WompHuntMatch.TRAVEL_MS + 20).get("site"));
    }

    @Test
    public void TheBossStaysAfterTheVipIsEatenAndALaterBossIsTougherThanDefenseFour() {
        WompHuntMatch match = solo(90_000);
        match.jumpToWave(12, 90_000);
        assertEquals("Djas Puhr", match.npcs.get(0).name);
        WompHuntMatch.Pest boss = match.pest(0);
        assertTrue(boss.boss);
        assertTrue(boss.defense > 4);
        match.movePestTo(0, match.npcs.get(0).x, match.npcs.get(0).y);
        match.queueDestiny(7, 7, 7);
        match.advanceTo(90_040);
        assertFalse(match.npcs.get(0).alive);
        assertTrue(boss.alive);
        assertEquals(1, match.hunter("Solo").strikes);
        assertTrue(match.enraged);
        assertFalse(match.over());

        assertTrue(WompHuntMatch.fightWins(5, 4));
        assertFalse(WompHuntMatch.fightWins(5, WompHuntMatch.plan(24, 1).boss ? 8 + 2 : 4));
    }

    @Test
    public void EveryStripHasSomeoneAndTheBlasterLukeIsOnTheTable() {
        WompHuntMatch match = new WompHuntMatch("EIGHT", "H0", 8, new Random(1));
        for (int i = 0; i < 8; i++)
            match.join("H" + i);
        match.start(1_000);
        assertEquals(8, match.npcs.size());
        boolean[] seen = new boolean[8];
        for (WompHuntMatch.Npc npc : match.npcs)
            seen[WompHuntMatch.zoneOwner(npc.x, 8)] = true;
        for (boolean strip : seen)
            assertTrue(strip);
        match.jumpToWave(10, 2_000);
        WompHuntMatch.Npc luke = match.npcNamed("Luke Skywalker");
        assertNotNull(luke);
        assertEquals(WompHuntMatch.Weapon.BLASTER, luke.weapon);
        assertEquals(3, luke.power);
        assertEquals(4, luke.ability);
    }

    private static WompHuntMatch solo(long now) {
        WompHuntMatch match = new WompHuntMatch("SOLO", "Solo", 1, new Random(2));
        match.join("Solo");
        match.start(now);
        return match;
    }

    private static void eatAll(WompHuntMatch match, long now) {
        match.queueDestiny(7, 7, 7, 7);
        for (int i = 0; i < match.npcs.size(); i++) {
            WompHuntMatch.Npc npc = match.npcs.get(i);
            match.movePestTo(i, npc.x, npc.y);
        }
        match.advanceTo(now + 40);
    }

    private static WompHuntMatch.Pest firstWomp(WompHuntMatch match) {
        for (WompHuntMatch.Pest pest : match.pests)
            if (!pest.scurrier && pest.alive)
                return pest;
        throw new AssertionError("no womp");
    }

    @SuppressWarnings("unchecked")
    private static java.util.List<Map<String, Object>> clips(WompHuntMatch match) {
        return (java.util.List<Map<String, Object>>) match.snapshot("Solo", match.lastTick).get("clips");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> npcRow(WompHuntMatch match, String name) {
        java.util.List<Map<String, Object>> rows =
                (java.util.List<Map<String, Object>>) match.snapshot("Solo", match.lastTick).get("npcs");
        for (Map<String, Object> row : rows)
            if (name.equals(row.get("name")))
                return row;
        throw new AssertionError(name);
    }
}
