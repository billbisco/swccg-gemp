package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Boss Nass */
public class Card_14_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bossNass", "14_6");
                    put("chambers", "14_49"); // Boss Nass Chambers
                    put("plains", "12_79"); // Battle Plains
                    put("warrior", "12_7"); // Gungan Warrior
                    put("general", "14_12"); // Gungan General
                    put("steady", "14_36"); // Steady Steady
                    put("luke", "1_19"); // Luke Skywalker
                    put("bink", "11_4"); // Jar Jar Binks
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("cantina", "1_290"); // Cantina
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
    public void BossNassStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bossNass").getBlueprint();
        
        assertEquals("Boss Nass", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GUNGAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    /** Light Side battles with a Gungan at Battle Plains; returns the number of battle destinies Light Side may draw. */
    private int GetBattleDestinies(boolean underwater, String companion, boolean onNaboo) {
        var scn = GetScenario();
        var bossNass = scn.GetLSCard("bossNass");
        var chambers = scn.GetLSCard("chambers");
        var plains = scn.GetLSCard("plains");
        var general = scn.GetLSCard("general");
        var storm = scn.GetDSCard("storm");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        scn.MoveLocationToTable(plains);
        var site = onNaboo ? plains : dstart;
        scn.MoveCardsToLocation(underwater ? chambers : lstart, bossNass);
        scn.MoveCardsToLocation(site, general, storm);
        if (companion != null) {
            scn.MoveCardsToLocation(chambers, scn.GetLSCard(companion));
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void BossNassAddsOneBattleDestinyAtNabooSitesWhileAtAnUnderwaterSiteWithOnlyGungansOnNaboo() {
        var scn = GetScenario();
        //test1: with another Gungan
        //test2: Luke on Naboo
        //test3: Boss Nass not at an underwater site
        //test4: battle not on Naboo
        assertEquals(1, GetBattleDestinies(true, "warrior", true)); //test1
        assertEquals(0, GetBattleDestinies(true, "luke", true)); //test2
        assertEquals(0, GetBattleDestinies(false, null, true)); //test3
        assertEquals(0, GetBattleDestinies(true, null, false)); //test4
    }

    @Test
    public void BossNassDeploysAGunganOrSteadySteadyFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: Gungans and Steady, Steady only
        //test2: once per deploy phase
        var bossNass = scn.GetLSCard("bossNass");
        var chambers = scn.GetLSCard("chambers");
        var plains = scn.GetLSCard("plains");
        var warrior = scn.GetLSCard("warrior");
        var steady = scn.GetLSCard("steady");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(chambers, bossNass);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfLSReserveDeck(warrior, steady, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(bossNass);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(warrior, steady)); //test1
        scn.LSChooseCard(steady);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, steady);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(bossNass)); //test2
    }

    @Test
    public void BossNassMayNotDeployFromReserveDeckWithANonGunganOnNabooOrAwayFromAnUnderwaterSite() {
        var scn = GetScenario();
        var bossNass = scn.GetLSCard("bossNass");
        var chambers = scn.GetLSCard("chambers");
        var plains = scn.GetLSCard("plains");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, bossNass);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(bossNass));
        scn.MoveCardsToLocation(chambers, bossNass, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(bossNass));
    }
}
