package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Dannik Jerriko (2_84o; docs/legacy-versions.md "Text states").
 * As printed the victim need not be "just" lost: he may wait and eat the soup of any opposing non-droid character lost or
 * forfeited at same site earlier in that battle, whenever another one is lost there or when the battle ends.
 */
public class Card_2_084_TextStates_Tests extends TextStateTestBase {
    @Test
    public void DannikJerrikoPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_84o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_84", "Printed",
                "Once per battle, may use 1 Force to 'eat the soup' of (place out of play) one opposing non-droid character lost or forfeited at same site. * Power = 1 + total ability of all victims whose soup was eaten.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** Vader and Dannik beat Luke (ability 4) and a Rebel Trooper (ability 1), who are forfeited in this order. */
    private static VirtualTableScenario battle(String id) {
        var scn = ground(Map.of("luke", "1_19"), Map.of("dannik", id, "vader", "1_168", "ig", "4_100"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSFiller(1), scn.GetDSCard("dannik"), scn.GetDSCard("vader"), scn.GetDSCard("ig"),
                scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        return scn;
    }

    private static boolean mayEat(VirtualTableScenario scn) {
        return darkMay(scn, scn.GetDSCard("dannik"), "Eat the soup");
    }

    private static void forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        scn.LSChooseCard(card);
    }

    @Test
    public void DannikJerrikoPrintedMayEatTheSoupOfACharacterLostEarlierInTheBattle() {
        var scn = battle("2_84o");
        var dannik = scn.GetDSCard("dannik");
        var luke = scn.GetLSCard("luke");
        forfeit(scn, luke);
        assertTrue(passResponsesUntil(scn, () -> mayEat(scn)));
        scn.DSPass();
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        scn.LSChooseCard(scn.GetLSFiller(1));
        assertTrue(passResponsesUntil(scn, () -> mayEat(scn)));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(dannik, "Eat the soup");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, luke.getZone());
        assertTrue(lost(scn.GetLSFiller(1)));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(1 + 4, scn.GetPower(dannik));
        // Once per battle
        assertFalse(passResponsesUntil(scn, () -> mayEat(scn)));
    }

    @Test
    public void DannikJerrikoEatsOnlyTheSoupOfTheCharacterJustLost() {
        var scn = battle("2_84");
        var luke = scn.GetLSCard("luke");
        forfeit(scn, luke);
        assertTrue(passResponsesUntil(scn, () -> mayEat(scn)));
        scn.DSPass();
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        scn.LSChooseCard(scn.GetLSFiller(1));
        assertTrue(passResponsesUntil(scn, () -> mayEat(scn)));
        scn.DSUseCardAction(scn.GetDSCard("dannik"), "Eat the soup");
        scn.PassAllResponses();
        assertTrue(lost(luke));
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("dannik")));
    }
}
