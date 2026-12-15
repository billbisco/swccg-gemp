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
 * Most Impressive, Battle group, 5 points.
 * Catalog wording: "You draw 5 battle destiny in one battle."
 * At least 5, so the same battle earns Don't Get Cocky and The Force Is Strong With This One.
 */
public class Achievement_most_impressive_Tests {
    private static final String ID = "most-impressive";

    private VirtualTableScenario lightScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("han", "1_011");
                    put("obiwan", "1_021");
                    put("lando", "13_027");
                    put("cocky", "1_076");
                    put("mentor", "1_082");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("droid", "1_186");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MostImpressiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Most Impressive", row.name());
        assertEquals("You draw 5 battle destiny in one battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveBattleDestinyByLightSideEarnsAllThreeDestinyRows() {
        var scn = lightScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("obiwan"),
                scn.GetDSCard("tarkin"), scn.GetDSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cocky"), scn.GetLSCard("mentor"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        // 0 + 1 + 2 + 3 + 4 = 10. Prepared after activation so the top card is not spent as Force.
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);

        // Normal 1, Don't Get Cocky adds 2, Gift Of The Mentor adds 2. Total 5. Reported once, at the end of the battle.
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSPlayCard(scn.GetLSCard("cocky"), "Add two battle destiny");
        scn.PassAllResponses();
        // Weapons segment actions alternate. Dark passes, then Light plays the second interrupt.
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("mentor"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 5 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(5, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.LS));
        // 3 + 3 + 5 + 10 = 21 against Tarkin 4 + the droid's 0: Dark owes 17, then 10 attrition.
        // Tarkin's forfeit is 6 and the droid's is 4. Tarkin's ability is 3, so Dark is not offered a draw.
        assertEquals(17, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(10, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("tarkin"));
        assertEquals(4, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "dont-get-cocky");
        awards.AssertEarned(scn.LS, "the-force-is-strong-with-this-one");
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourBattleDestinyDoesNotEarnMostImpressive() {
        var scn = lightScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Lando's +1 instead of Gift Of The Mentor's +2: normal 1 + 2 + 1 = 4.
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("lando"),
                scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cocky"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);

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
        // 3 + 3 + 6 + 6 = 18 against 4: Dark owes 14, then 6 attrition.
        assertEquals(14, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(6, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, "the-force-is-strong-with-this-one");
    }

    @Test
    public void FiveBattleDestinyByDarkSideEarnsMostImpressiveForDarkSideOnly() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("leia", "1_017");
                    put("han", "1_011");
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
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"),
                scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("now"), scn.GetDSCard("collab"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(4);

        // Normal 1, I Have You Now adds 2 because Luke is here, Dark Collaboration adds 2. Total 5.
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPlayCard(scn.GetDSCard("now"), "Add two battle destiny");
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("collab"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(5, scn.GetDSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 5 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(5, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("forfeit");
        // Vader adds 1 to each: 1 + 2 + 3 + 4 + 5 = 15. Power 6 + 4 + 3 + 15 = 28 against 3 + 3 + 3 = 9: Light owes 19, then 15 attrition.
        assertEquals(19, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(15, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("luke"));
        assertEquals(8, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("leia"));
        assertEquals(2, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
