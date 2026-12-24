package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertTrue;

/** Luke Skywalker, Strong In The Force original version of 1261_71. */
public class Card_2261_071_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lukes", "2261_71");
                    put("red5", "2_71");
                    put("rogue1", "3_66");
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("xwing", "1_146");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("have", "1_248"); // I Have You Now
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("tie", "1_304");
                    put("system", "1_282");
                    put("ds613", "1_174");
                }},
                20, 20,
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
    public void LukeSkywalkerStrongInTheForceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lukes").getBlueprint();

        assertEquals("Luke Skywalker, Strong In The Force", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.TATOOINE);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private static final String TO_POWER = "Add one destiny to total power";
    private static final String TO_ATTRITION = "Add one destiny to attrition";

    /** Your battle with Luke armed with Luke's Lightsaber or with a blaster. */
    private VirtualTableScenario Battle(String weapon) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("lukes"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("lukes"), scn.GetLSCard(weapon));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void LukeSkywalkerStrongInTheForceMayAddOneDestinyToPowerOrAttritionWhileArmedWithLukesLightsaber() {
        for (String action : new String[]{TO_POWER, TO_ATTRITION}) {
            var scn = Battle("saber");
            var luke = scn.GetLSCard("lukes");
            assertTrue(scn.LSCardActionAvailable(luke, TO_POWER));
            assertTrue(scn.LSCardActionAvailable(luke, TO_ATTRITION));
            scn.LSUseCardAction(luke, action);
            scn.PassAllResponses();
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(luke, TO_POWER));
            assertFalse(scn.LSCardActionAvailable(luke, TO_ATTRITION));
            boolean power = action.equals(TO_POWER);
            assertEquals(power ? 1 : 0, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
            assertEquals(power ? 0 : 1, scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.gameState(), scn.LS, false, false));
        }
    }

    @Test
    public void LukeSkywalkerStrongInTheForceAddsNoDestinyWithAnotherWeapon() {
        var scn = Battle("blaster");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lukes")));
    }

    private VirtualTableScenario SpaceBattle(String ship) {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard(ship), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("lukes"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("ds613"));
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void LukeSkywalkerStrongInTheForceMayAddADestinyWhilePilotingRed5ButNotAnotherXwing() {
        var scn = SpaceBattle("red5");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("lukes"), TO_POWER));
        assertEquals(scn.GetLSCard("red5").getBlueprint().getPower() + 3, scn.GetPower(scn.GetLSCard("red5")), scn.epsilon);
        scn = SpaceBattle("xwing");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lukes")));
        assertEquals(scn.GetLSCard("xwing").getBlueprint().getPower() + 3, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);
    }

    @Test
    public void LukeSkywalkerStrongInTheForceMayAddADestinyWhilePilotingRogue1() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rogue1"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("rogue1"), scn.GetLSCard("lukes"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("lukes"), TO_ATTRITION));
    }

    @Test
    public void LukeSkywalkerStrongInTheForcePlacesYourCardsOnHimInUsedPileWhenLeavingTable() {
        var scn = Battle("saber");
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("lukes"));
        scn.LSChooseCard(scn.GetLSCard("lukes"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lukes"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("saber"));
    }

    @Test
    public void LukeSkywalkerStrongInTheForceIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("lukes"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("lukes")), scn.epsilon);
    }

    /** I Have You Now is played while Vader is in a battle with Luke. */
    @Test
    public void LukeSkywalkerStrongInTheForceCancelsIHaveYouNowOnlyWhileArmedWithLukesLightsaber() {
        for (String weapon : new String[]{"saber", "blaster"}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            var have = scn.GetDSCard("have");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("lukes"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("lukes"), scn.GetLSCard(weapon));
            scn.MoveCardsToDSHand(have);
            scn.DSActivateForceCheat(5);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSPlayCard(have);
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, have);
            // Vader draws one; two more (the Rebel is Luke) unless canceled
            assertEquals(weapon.equals("saber") ? 1 : 3, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, true));
        }
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_71", "current", "1261_71")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LukeSkywalkerStrongInTheForceIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_71", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "[Pilot] 3. While piloting Red 5 or Rogue 1 (or armed with Luke's Lightsaber), may add one destiny to total power or attrition, and I Have You Now is canceled. When leaving table, place all your cards on Luke in Used Pile. Immune to attrition < 4.");
    }
}
