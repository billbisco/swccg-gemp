package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Combat Expert (combat-expert), People, 3 points, Light Side.
 * Catalog wording: "You have Garon Nas Tal at the Audience Chamber and 2 or more other Saurins, or characters with Sai'torr Kal Fas, on table."
 * <p>
 * Garon Nas Tal (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Saurin (A New Hope); the second Saurin is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Garon makes your other Saurins forfeit +2 and characters trained by Sai'torr Kal Fas power and forfeit +1 there.
 */
public class Achievement_combat_expert_Tests {
    private static final String ID = "combat-expert";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_014");     // Garon Nas Tal (Jabba's Palace)
                    put("member1", "2_020");    // Saurin (A New Hope)
                    put("member2", "2_020");
                    put("wrong", "1_028");      // Rebel Trooper: not a Saurin
                    put("saitorr", "1_064");    // Sai'torr Kal Fas (Premiere)
                }},
                new HashMap<>());
    }

    @Test
    public void CombatExpertCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Combat Expert", row.name());
        assertEquals("You have Garon Nas Tal at the Audience Chamber and 2 or more other Saurins, or characters with Sai'torr Kal Fas, on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondSaurinDeployedWhileGaronNasTalIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Saurin deploys for 2: Garon Nas Tal at the Audience Chamber, 2 other Saurins on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SaitorrKalFasDeployedOnARebelTrooperCountsAsTheSecondEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Garon at the Audience Chamber with one Saurin; a Rebel Trooper waits at Tatooine: Marketplace.
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("wrong"));
        awards.AssertNobodyEarned(ID);

        // Sai'torr Kal Fas (an Effect, no deploy cost) deploys on the Rebel Trooper: now 2 others count (1 Saurin and
        // 1 character with Sai'torr Kal Fas).
        var saitorr = scn.GetLSCard("saitorr");
        scn.MoveCardsToLSHand(saitorr);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(saitorr);
        scn.LSChooseCard(scn.GetLSCard("wrong"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("wrong"), saitorr.getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GaronNasTalAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Garon Nas Tal is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneSaurinAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Garon Nas Tal has only 1 other Saurin with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
