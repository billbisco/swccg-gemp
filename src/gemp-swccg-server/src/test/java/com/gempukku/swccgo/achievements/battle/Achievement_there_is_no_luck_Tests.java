package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * There Is No Luck, Battle group, 3 points.
 * Catalog wording: "You use a card or an ability number instead of drawing a destiny."
 * Smoke Screen uses a character's ability. Watch Your Back! uses a starfighter's maneuver.
 * Drawing the card is the near miss.
 */
public class Achievement_there_is_no_luck_Tests {
    private static final String ID = "there-is-no-luck";

    @Test
    public void ThereIsNoLuckCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There Is No Luck", row.name());
        assertEquals("You use a card or an ability number instead of drawing a destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SmokeScreenSubstitutingLukesAbilityEarnsItForLightSideOnly() {
        var scn = siteBattle();
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, luke, tarkin);
        scn.MoveCardsToLSHand(scn.GetLSCard("smoke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(1);

        reachLightDestiny(scn, site);
        scn.LSPlayCard(scn.GetLSCard("smoke"), "Substitute destiny");
        scn.LSChooseCard(luke);
        scn.PassAllResponsesUntil("forfeit");
        // Luke's ability is 4, used instead of the card. 3 + 4 = 7 against Tarkin's 4: Dark owes 3, then 4 attrition.
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(4, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(tarkin);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DrawingTheBattleDestinyCardDoesNotEarnIt() {
        var scn = siteBattle();
        var site = scn.GetDSStartingLocation();
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), tarkin);
        scn.MoveCardsToLSHand(scn.GetLSCard("smoke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(1);

        reachLightDestiny(scn, site);
        scn.LSPass();
        scn.PassAllResponsesUntil("forfeit");
        // The card was a 1. 3 + 1 = 4 against 4: no battle damage, then 1 attrition.
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
        assertEquals(1, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(tarkin);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WatchYourBackSubstitutingManeuverEarnsItForDarkSideOnly() {
        var scn = systemBattle();
        var kessel = scn.GetDSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, tie, xwing);
        scn.BoardAsPilot(tie, scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("watch"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(1);

        // Vader's ability is 6, so Dark draws one. The X-wing has no pilot, so Light draws none.
        // Kessel asks Light for ability 6, which the unpiloted fighter does not have.
        scn.DSInitiateBattle(kessel);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPlayCard(scn.GetDSCard("watch"), "Substitute destiny");
        scn.DSChooseCard(tie);
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    private VirtualTableScenario siteBattle() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("smoke", "5_069");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private VirtualTableScenario systemBattle() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("kessel", "1_288");
                    put("watch", "7_268");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Battle at the site, through Light's "about to draw battle destiny" window. Tarkin is not offered a draw. */
    private static void reachLightDestiny(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site) {
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }
}
