package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Don't Get Cocky (dont-get-cocky), Battle group, 1 point.
 * Catalog wording: "You draw 3 battle destiny in one battle."
 * At least 3. A normal draw is 1 when total ability is at least 4; added draws come from the cards.
 */
public class Achievement_dont_get_cocky_Tests {
    private static final String ID = "dont-get-cocky";

    /**
     * Light: Luke (ability 4, power 3), Han (ability 3, power 3), Don't Get Cocky.
     * Dark: Labria (ability 1, power 1). Labria is under 4 ability, so Dark is not offered a draw.
     */
    private VirtualTableScenario lightScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("han", "1_011");
                    put("lando", "13_027");
                    put("cocky", "1_076");
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                }},
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Dark: Vader (ability 6, so the normal draw is 1), I Have You Now.
     * Light: Luke (the Rebel I Have You Now adds two for). Luke's ability is 4, so Light is offered a draw and declines it.
     */
    private VirtualTableScenario darkScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("now", "1_248");
                }},
                40,
                40,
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
    public void DontGetCockyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Don't Get Cocky", row.name());
        assertEquals("You draw 3 battle destiny in one battle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeBattleDestinyByLightSideEarnsDontGetCockyForLightSideOnly() {
        var scn = lightScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("labria"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cocky"));
        // One card of each destiny exists in the pack. 0 + 1 + 2 = 3.
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        // Ability 4 + 3 is at least 4, so the normal draw is 1. Don't Get Cocky adds 2. Total 3.
        lightAddsTwoAndDraws(scn, site, 3);
        // 3 + 3 + 0 + 1 + 2 = 9 against 1: Dark owes 8 battle damage, then 3 attrition (the destiny total).
        assertEquals(8, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(3, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("labria"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoBattleDestinyDoesNotEarnDontGetCocky() {
        var scn = lightScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Luke's ability 4 gives the normal 1. Lando adds 1. Don't Get Cocky is not played. Total 2, one short.
        // Light initiates, so Lando's retrieve for an opponent's battle does not fire.
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("lando"), scn.GetDSCard("labria"));
        // 0 + 2 = 2.
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 2 battle destiny");
        assertEquals(2, scn.GetLSBattleDestinyCount());
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.LS));
        // 3 + 6 + 0 + 2 = 11 against 1: Dark owes 10 battle damage, then 2 attrition.
        assertEquals(10, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("labria"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeBattleDestinyByDarkSideEarnsDontGetCockyForDarkSideOnly() {
        var scn = darkScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("now"));
        // 0 + 1 + 2 = 3 before Vader's +1 on each draw.
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);

        // Vader's ability 6 gives the normal 1. I Have You Now adds 2 because Luke is in the battle. Total 3.
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPlayCard(scn.GetDSCard("now"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 3 battle destiny");
        scn.DSChooseYes();
        // Luke's ability is 4, so Light is offered one and declines it.
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(3, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Force to lose");
        // Vader adds 1 to each draw: 1 + 2 + 3 = 6. Power 6 + 6 = 12 against 3: Light owes 9, then 6 attrition.
        assertEquals(9, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(6, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Don't Get Cocky adds two, then Light draws {@code draws} prepared battle destiny. */
    private static void lightAddsTwoAndDraws(VirtualTableScenario scn, PhysicalCardImpl site, int draws) {
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSPlayCard(scn.GetLSCard("cocky"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(draws, scn.GetLSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw " + draws + " battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(draws, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.LS));
    }
}
