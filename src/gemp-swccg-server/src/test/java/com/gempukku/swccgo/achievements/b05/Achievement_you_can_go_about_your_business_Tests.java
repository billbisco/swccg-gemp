package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * You Can Go About Your Business (you-can-go-about-your-business), Battle, 3 points, Generic.
 * Catalog wording: "You exclude an opponent's character from a battle, stop it from battling, or make it move away
 * from a battle (or be lost instead)."
 * <p>
 * One moment of each kind: Obi-Wan Kenobi's move-away-or-lost, J'Quille's exclusion, Clash Of Sabers' "cannot move
 * or battle", and bribing an opponent's Trooper Jerrol Blendin. Table: {@link ExclusionTable}.
 */
public class Achievement_you_can_go_about_your_business_Tests {
    private static final String ID = "you-can-go-about-your-business";

    @Test
    public void YouCanGoAboutYourBusinessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Can Go About Your Business", row.name());
        assertEquals("You exclude an opponent's character from a battle, stop it from battling, or make it move away from a battle (or be lost instead).", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ObiWanMakingAStormtrooperMoveAwayOrBeLostEarnsItForLightOnly() {
        var scn = ExclusionTable.open();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ExclusionTable.placeCantina(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));

        ExclusionTable.obiWanMakesTheStormtrooperLost(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void JQuilleExcludingARebelTrooperEarnsItForDarkOnly() {
        var scn = ExclusionTable.open();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jquille"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));

        ExclusionTable.jQuilleExcludesARebelTrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ClashOfSabersStoppingAStormtrooperFromBattlingEarnsItForLightOnly() {
        var scn = ExclusionTable.open();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), trooper);
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        // "Use 2 Force to target a character present with your warrior with a lightsaber. Target cannot move or battle
        // until end of your next turn."
        scn.LSPlayCard(scn.GetLSCard("clash"));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BribingTrooperJerrolBlendinEarnsItForLightOnly() {
        var scn = ExclusionTable.open();
        var marketplace = scn.GetDSStartingLocation();
        var blendin = scn.GetDSCard("blendin");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, blendin, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(marketplace);

        // Blendin: "Opponent may use 2 Force to 'bribe' (exclude) Blendin from battle."
        scn.LSUseCardAction(blendin);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(blendin));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ObiWanThenABribeInOneGameEarnItOnce() {
        var scn = ExclusionTable.open();
        var blendin = scn.GetDSCard("blendin");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ExclusionTable.placeCantina(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"), blendin);

        ExclusionTable.obiWanMakesTheStormtrooperLost(scn);
        // Same battle, weapons segment: Light bribes Blendin too.
        scn.LSUseCardAction(blendin);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(blendin));

        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BlastTheDoorExcludingOnlyYourOwnLukeEarnsNothing() {
        var scn = ExclusionTable.open();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ExclusionTable.placeCantina(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // Both sides' characters of ability > 2 go: only Light's own Luke has one.
        ExclusionTable.blastTheDoorExcludesOnlyLuke(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ClashOfSabersOnYourOwnRebelTrooperEarnsNothing() {
        var scn = ExclusionTable.open();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), rebel, scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        // Clash Of Sabers may target any character present: Light picks its own Rebel Trooper.
        scn.LSPlayCard(scn.GetLSCard("clash"));
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertTrue(rebel.getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }
}
