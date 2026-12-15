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
 * The Force Is Strong With This One, Battle group, 3 points.
 * Catalog wording: "You draw 4 battle destiny in one battle."
 * At least 4, so this battle also earns Don't Get Cocky. The near miss is 3.
 */
public class Achievement_the_force_is_strong_with_this_one_Tests {
    private static final String ID = "the-force-is-strong-with-this-one";

    private VirtualTableScenario lightScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("han", "1_011");
                    put("lando", "13_027");
                    put("cocky", "1_076");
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

    /** Vader (normal draw, and +1 to each), Leia so I Have You Now adds one, Tarkin and Motti so Dark Collaboration adds two. */
    private VirtualTableScenario darkScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("leia", "1_017");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("motti", "1_164");
                    put("now", "1_248");
                    put("collab", "1_239");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ForceIsStrongCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Force Is Strong With This One", row.name());
        assertEquals("You draw 4 battle destiny in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FourBattleDestinyByLightSideEarnsForceIsStrongAndDontGetCocky() {
        var scn = lightScenario();
        var site = scn.GetDSStartingLocation();
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("lando"), tarkin);
        scn.MoveCardsToLSHand(scn.GetLSCard("cocky"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        // 0 + 1 + 2 + 3 = 6. Prepared after activation so the top card is not spent as Force.
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);

        // Ability is at least 4, so the normal draw is 1. Don't Get Cocky adds 2. Lando adds 1. Total 4.
        // Light initiates, so Lando's retrieve does not fire.
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSPlayCard(scn.GetLSCard("cocky"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(4, scn.GetLSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 4 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(4, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.LS));
        // 3 + 3 + 6 + 6 = 18 against Tarkin's 4: Dark owes 14, then 6 attrition. Tarkin's forfeit is 6.
        assertEquals(14, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(6, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(tarkin);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "dont-get-cocky");
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeBattleDestinyDoesNotEarnForceIsStrong() {
        var scn = lightScenario();
        var site = scn.GetDSStartingLocation();
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // No Lando, so the normal 1 plus Don't Get Cocky's 2 is 3. One short of 4, and Don't Get Cocky still earns.
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), tarkin);
        scn.MoveCardsToLSHand(scn.GetLSCard("cocky"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);

        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSPlayCard(scn.GetLSCard("cocky"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 3 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(3, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.LS));
        // 3 + 3 + 0 + 1 + 2 = 9 against 4: Dark owes 5, then 3 attrition.
        assertEquals(5, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(3, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(tarkin);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, "dont-get-cocky");
    }

    @Test
    public void FourBattleDestinyByDarkSideEarnsForceIsStrongForDarkSideOnly() {
        var scn = darkScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"),
                scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("now"), scn.GetDSCard("collab"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);

        // Normal 1, plus one because Leia is a non-Luke Rebel of ability 3, plus two from Dark Collaboration. Total 4.
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPlayCard(scn.GetDSCard("now"), "Add one battle destiny");
        scn.PassAllResponses();
        // Weapons segment actions alternate. Light passes, then Dark plays the second interrupt.
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("collab"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 4 battle destiny");
        scn.DSChooseYes();
        // Luke's ability is 4, so Light is offered one draw and declines it.
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(4, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("forfeit");
        // Vader adds 1 to each: 1 + 2 + 3 + 4 = 10. Power 6 + 4 + 3 + 10 = 23 against 3 + 3 = 6: Light owes 17, then 10 attrition.
        assertEquals(17, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(10, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("luke"));
        assertEquals(3, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
