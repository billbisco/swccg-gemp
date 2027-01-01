package com.gempukku.swccgo.cards.set2273.dark;

import com.gempukku.swccgo.cards.legacy.MissionTestSupport;
import com.gempukku.swccgo.cards.set1273.dark.LegacyVb73DarkTestSupport;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original IG-100 MagnaGuard (Jun 2011 slip, printed as IG Bodyguard Droid: "or with Cyborg Commander"), a version of 1273_6. */
public class Card_2273_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("magnaguard", "2273_6");
                    put("trooper", "1_194"); // Imperial warrior
                    put("grievous", "203_27"); // General Grievous
                    put("quarters", "1273_17"); // Coruscant: Palpatine's Quarters
                }},
                10, 10,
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
    public void IG100MagnaGuardStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("magnaguard").getBlueprint();
        assertEquals("IG-100 MagnaGuard", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.GUARD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.WARRIOR);
            add(Icon.PRESENCE);
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.DAGOBAH);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_7_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IG100MagnaGuardShockstaffDeploysAndFiresForFreeOnThisDroid() {
        var scn = GetScenario();
        var magnaguard = scn.GetDSCard("magnaguard");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var staff = MissionTestSupport.putInHand(scn, 7306, scn.DS, LegacyVb73DarkTestSupport.shockstaff());
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, magnaguard, trooper, luke);
        var qs = scn.game().getModifiersQuerying();
        assertEquals(2, qs.getDeployCost(scn.gameState(), staff, staff, trooper, false, null, false, 0, null, false), scn.epsilon);
        assertEquals(0, qs.getDeployCost(scn.gameState(), staff, staff, magnaguard, false, null, false, 0, null, false), scn.epsilon);

        scn.AttachCardsTo(trooper, staff);
        assertEquals(1, qs.getFireWeaponCost(scn.gameState(), staff, trooper, luke, 1), scn.epsilon);
        scn.AttachCardsTo(magnaguard, staff);
        assertEquals(0, qs.getFireWeaponCost(scn.gameState(), staff, magnaguard, luke, 1), scn.epsilon);
    }

    @Test
    public void IG100MagnaGuardIsHeroicAndPowerPlusTwoOnCoruscant() {
        var scn = GetScenario();
        var magnaguard = scn.GetDSCard("magnaguard");
        var quarters = scn.GetDSCard("quarters");
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), magnaguard);
        assertEquals(3, scn.GetPower(magnaguard));
        assertFalse(scn.HasKeyword(magnaguard, Keyword.HEROIC));
        scn.MoveCardsToLocation(quarters, magnaguard);
        assertEquals(5, scn.GetPower(magnaguard));
        assertTrue(scn.HasKeyword(magnaguard, Keyword.HEROIC));
    }


    @Test
    public void IG100MagnaGuardYourCharactersHereImmuneToAmbushClashOfSabersAndAttritionLessThanFour() {
        var scn = GetScenario();
        var magnaguard = scn.GetDSCard("magnaguard");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, magnaguard, trooper, luke);
        var qs = scn.game().getModifiersQuerying();
        assertTrue(qs.isImmuneToCardTitle(scn.gameState(), trooper, Title.Ambush));
        assertTrue(qs.isImmuneToCardTitle(scn.gameState(), trooper, Title.Clash_Of_Sabers));
        assertEquals(4, qs.getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
        assertFalse(qs.isImmuneToCardTitle(scn.gameState(), luke, Title.Ambush));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        assertFalse(qs.isImmuneToCardTitle(scn.gameState(), trooper, Title.Ambush));
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("luke", "1_19");
        }}, new HashMap<>() {{
            put("magnaguard", "2273_6");
            put("current", "1273_6");
            put("cyborgCommander", "1271_1");
            put("generalGrievous", "203_27");
        }}, 10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields,
                StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IG100MagnaGuardOriginalMagnaGuardIsTheCurrentCardWithTheJune2011Text() {
        var s = scenario();
        assertVersion(s.GetDSCard("magnaguard").getBlueprint(), s.GetDSCard("current").getBlueprint(), "1273_6", "",
                LocalDate.of(2011, 6, 3), LocalDate.of(2013, 4, 27),
                "Shockstaff deploys and fires for free on this droid. While on Blockade Flagship or Coruscant (or with Cyborg Commander), this droid is Heroic and power +2. Your characters here are immune to Ambush, Clash Of Sabers, and attrition < 4.");
    }

    @Test
    public void IG100MagnaGuardOriginalMagnaGuardIsHeroicAndPowerPlusTwoWithCyborgCommander() {
        var s = scenario();
        var magnaguard = s.GetDSCard("magnaguard");
        s.StartGame();
        s.MoveCardsToLocation(s.GetDSStartingLocation(), magnaguard, s.GetDSCard("cyborgCommander"));
        assertEquals(5, s.GetPower(magnaguard));
        assertTrue(s.HasKeyword(magnaguard, Keyword.HEROIC));
    }

    @Test
    public void IG100MagnaGuardOriginalMagnaGuardGetsNothingWithAnotherGrievousButTheCurrentCardDoes() {
        var s = scenario();
        var magnaguard = s.GetDSCard("magnaguard");
        var current = s.GetDSCard("current");
        s.StartGame();
        s.MoveCardsToLocation(s.GetDSStartingLocation(), magnaguard, current, s.GetDSCard("generalGrievous"));
        assertEquals(3, s.GetPower(magnaguard));
        assertFalse(s.HasKeyword(magnaguard, Keyword.HEROIC));
        assertEquals(5, s.GetPower(current));
    }
}
