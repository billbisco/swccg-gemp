package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Their Chain (their-chain), Plays group, 1 point.
 * Catalog wording: "An opponent has That's One, Count Me In, and I'm With You Too all on table."
 * <p>
 * That's One is on Chewie and Count Me In on Leia; Light deploys I'm With You Too on Luke. Dark earns it.
 */
public class Achievement_their_chain_Tests {
    private static final String ID = "their-chain";

    @Test
    public void TheirChainCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Chain", row.name());
        assertEquals("An opponent has That's One, Count Me In, and I'm With You Too all on table.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightCompletingTheChainEarnsItForDarkOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.completeTheChain(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThatsOneAndCountMeInAloneDoNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.twoOfTheChain(scn);

        awards.AssertNobodyEarned(ID);
    }
}
