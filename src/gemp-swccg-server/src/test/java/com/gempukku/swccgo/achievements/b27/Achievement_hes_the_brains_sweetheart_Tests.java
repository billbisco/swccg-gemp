package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * He's The Brains, Sweetheart (hes-the-brains-sweetheart), Characters, 3 points, Light Side.
 * Catalog wording: "Your Brainiac is power 4 or more."
 * <p>
 * Changed by Bill 21 Dec 2026: no battle is needed (it was "... power 4 or more in a battle"). A Brainiac is watched
 * from when it deploys (or takes part in a battle); its power is read after each round of responses.
 * <p>
 * Brainiac (2_2, A New Hope): "Power = &radic;(3(X-Y)+2(A-B)+&pi;) (minimum power=1). X = Dark Side hand cards; Y =
 * Light Side hand cards; A = total number of Dark icons in play; B = total number of Light icons in play." Light's
 * hand is empty; Dark holds {@code darkHand} filler cards. Brainiac deploys to, or battles a Stormtrooper (1_194) at,
 * Tatooine: Marketplace.
 */
public class Achievement_hes_the_brains_sweetheart_Tests {
    private static final String ID = "hes-the-brains-sweetheart";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("brainiac", "2_2");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    /** Light battles at the Marketplace with Brainiac, Dark holding {@code darkHand} cards; returns Brainiac's power. */
    private static int lightBattles(VirtualTableScenario scn, int darkHand) {
        var site = scn.GetDSStartingLocation();
        var brainiac = scn.GetLSCard("brainiac");
        scn.MoveCardsToLocation(site, brainiac, scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        for (int i = 1; i <= darkHand; i++)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        assertEquals(darkHand, scn.GetDSHandCount());
        assertEquals(0, scn.GetLSHandCount());
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        // Brainiac's power is a square root: compare its whole part.
        return (int) Math.floor(scn.game().getModifiersQuerying().getPower(scn.gameState(), brainiac));
    }

    @Test
    public void HesTheBrainsSweetheartCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He's The Brains, Sweetheart", row.name());
        assertEquals("Your Brainiac is power 4 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void BrainiacAtPowerFourInABattleEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        int power = lightBattles(scn, 6);
        assertEquals(4, power);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("4", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BrainiacAtPowerThreeInABattleEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        int power = lightBattles(scn, 3);
        assertEquals(3, power);

        awards.AssertNobodyEarned(ID);
    }

    /** Dark holds {@code darkHand} cards; Light deploys Brainiac from hand to the Marketplace. Returns Brainiac's power. */
    private static int lightDeploysBrainiac(VirtualTableScenario scn, int darkHand) {
        var brainiac = scn.GetLSCard("brainiac");
        for (int i = 1; i <= darkHand; i++)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        B27Table.lightDeploys(scn, brainiac, scn.GetDSStartingLocation(), 5);
        assertEquals(darkHand, scn.GetDSHandCount());
        assertEquals(0, scn.GetLSHandCount());
        return (int) Math.floor(scn.game().getModifiersQuerying().getPower(scn.gameState(), brainiac));
    }

    @Test
    public void BrainiacDeployedAtPowerFourEarnsItWithoutABattle() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        int power = lightDeploysBrainiac(scn, 6);
        assertEquals(4, power);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("4", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BrainiacReachingPowerFourLaterOnTableEarnsIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        assertEquals(3, lightDeploysBrainiac(scn, 3));
        awards.AssertNobodyEarned(ID);

        // Dark's hand grows to 6; the next round of responses (Light's move phase starting) reads power 4.
        for (int i = 4; i <= 6; i++)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(4, (int) Math.floor(scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetLSCard("brainiac"))));

        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void BrainiacDeployedAtPowerThreeEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        int power = lightDeploysBrainiac(scn, 3);
        assertEquals(3, power);

        awards.AssertNobodyEarned(ID);
    }
}
