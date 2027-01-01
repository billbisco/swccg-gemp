package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("hiddenWeapons", "6_154");
                    put("slaveI", "109_8"); // Boba Fett In Slave I
                    put("boba", "5_091"); // Boba Fett (character)
                    put("db", "1_291"); // Tatooine: Docking Bay 94
                    put("trooper", "1_194");
                    put("armor", "5_109");
                    put("other", "1_290");
                }},
                10,
                10,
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
    public void HiddenWeaponsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hiddenWeapons").getBlueprint();
        
        assertEquals("Hidden Weapons", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HiddenWeaponsCannotPlayWhenBobaFettIsOnlyAPermanentPilot() {
        var scn = GetScenario();

        var trooper = scn.GetLSFiller(1);
        var hiddenWeapons = scn.GetDSCard("hiddenWeapons");
        var slaveI = scn.GetDSCard("slaveI");
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveCardsToDSHand(hiddenWeapons);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, slaveI, trooper);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(db);

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(hiddenWeapons));
    }

    @Test
    public void HiddenWeaponsCanPlayWithCharacterBobaFettPresent() {
        var scn = GetScenario();

        var trooper = scn.GetLSFiller(1);
        var hiddenWeapons = scn.GetDSCard("hiddenWeapons");
        var boba = scn.GetDSCard("boba");
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveCardsToDSHand(hiddenWeapons);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, boba, trooper);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(db);

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardPlayAvailable(hiddenWeapons));
    }

    /** Boba Fett battles Luke; Hidden Weapons targets Luke and draws the given destiny. */
    private void FireAtLuke(VirtualTableScenario scn, int destiny) {
        var hiddenWeapons = scn.GetDSCard("hiddenWeapons");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(hiddenWeapons);
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), luke, scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(hiddenWeapons);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, scn.GetLSCard("leia")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("boba")));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
    }

    @Test
    public void HiddenWeaponsHasNoEffectOnDestinyOfOne() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        FireAtLuke(scn, 1);
        assertAtLocation(scn.GetDSStartingLocation(), luke);
        assertFalse(luke.isHit());
        assertFalse(luke.isCaptive());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("hiddenWeapons"));
    }

    @Test
    public void HiddenWeaponsCapturesOnDestinyOfTwoOrThree() {
        for (int destiny : new int[]{2, 3}) {
            var scn = GetScenario();
            var luke = scn.GetLSCard("luke");
            FireAtLuke(scn, destiny);
            assertTrue(scn.DSCaptureDecisionAvailable());
            scn.DSChooseSeizeCaptive();
            scn.PassAllResponses();
            assertTrue(luke.isCaptive());
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("boba"), luke));
        }
    }

    @Test
    public void HiddenWeaponsHitsOnDestinyOfFourOrFive() {
        for (int destiny : new int[]{4, 5}) {
            var scn = GetScenario();
            var luke = scn.GetLSCard("luke");
            FireAtLuke(scn, destiny);
            assertTrue(luke.isHit());
            assertAtLocation(scn.GetDSStartingLocation(), luke);
        }
    }

    @Test
    public void HiddenWeaponsMakesTargetLostOnDestinyOfSixOrMore() {
        for (int destiny : new int[]{6, 7}) {
            var scn = GetScenario();
            var luke = scn.GetLSCard("luke");
            FireAtLuke(scn, destiny);
            assertInZone(Zone.TOP_OF_LOST_PILE, luke);
        }
    }

    @Test
    public void HiddenWeaponsNeedsBobaFettOrYourCharacterWithMandalorianArmorPresent() {
        //test1: a stormtrooper alone is not enough, even with Boba Fett at another site
        //test2: with Mandalorian Armor on the stormtrooper it is
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var other = scn.GetDSCard("other");
        scn.StartGame();
        scn.MoveLocationToTable(other);
        scn.MoveCardsToDSHand(scn.GetDSCard("hiddenWeapons"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(other, scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("hiddenWeapons"))); //test1

        scn = GetScenario();
        site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("hiddenWeapons"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("armor"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("hiddenWeapons"))); //test2
    }

    @Test
    public void HiddenWeaponsMayNotBePlayedAfterTheWeaponsSegment() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("hiddenWeapons"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("hiddenWeapons")));
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        // Dark Side is not asked for another action before the battle ends
        assertFalse(scn.IsActiveBattle());
        assertInHand(scn.GetDSCard("hiddenWeapons"));
    }
}
