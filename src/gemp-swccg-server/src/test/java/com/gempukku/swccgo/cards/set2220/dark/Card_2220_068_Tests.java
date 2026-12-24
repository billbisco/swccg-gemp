package com.gempukku.swccgo.cards.set2220.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Slip Sliding Away: original (pre-errata) version of 1220_68. */
public class Card_2220_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("vane", "1106_22");
                    put("path", "5_62");
                    put("sense", "1_109");
                    put("leia", "1_17");
                    put("plaza", "5_82");
                }},
                new HashMap<>() {{
                    put("slip", "2220_68");
                    put("trooper", "1_194");
                    put("darkvane", "5_127");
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
    public void SlipSlidingAwayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("slip").getBlueprint();

        assertEquals("Slip Sliding Away", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }


    private VirtualTableScenario AtCloudCity(Phase phase, boolean interior) {
        var scn = GetScenario();
        scn.StartGame();
        var site = interior ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("darkvane"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("slip"));
        scn.SkipToPhase(phase);
        return scn;
    }

    private VirtualTableScenario TargetLeia(int destiny) {
        var scn = AtCloudCity(Phase.MOVE, true);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("slip"), "Relocate opponent's character");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("slip"));
        return scn;
    }

    @Test
    public void SlipSlidingAwayRelocatesOpponentsCharacterWhenDestinyExceedsAbility() {
        var scn = TargetLeia(4);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("darkvane"), scn.GetLSCard("leia")));
    }

    @Test
    public void SlipSlidingAwayFailsWhenDestinyEqualsAbility() {
        var scn = TargetLeia(3);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
    }

    @Test
    public void SlipSlidingAwayTargetsOpponentOnlyDuringYourMovePhase() {
        var scn = AtCloudCity(Phase.DEPLOY, true);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("slip"), "Relocate opponent's character"));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("slip"), "Relocate your character"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("slip"), "Relocate opponent's character"));
    }

    @Test
    public void SlipSlidingAwayDoesNothingAwayFromCloudCity() {
        var scn = AtCloudCity(Phase.MOVE, false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("slip")));
    }

    @Test
    public void SlipSlidingAwayCancelsPathOfLeastResistanceAndCannotBeSensed() {
        var scn = GetScenario();
        scn.StartGame();
        var path = scn.GetLSCard("path");
        var luke = scn.GetLSCard("luke");
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToHand(path, scn.GetLSCard("sense"), scn.GetDSCard("slip"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(path, "Relocate");
        scn.LSChooseCard(luke);
        scn.LSChooseCard(scn.GetLSCard("plaza"));
        scn.DSPlayCard(scn.GetDSCard("slip"));
        assertTrue(scn.LSDecisionAvailable("Optional responses"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, path);
        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("vane", "1220_51");
                    put("trooper", "1_194");
                    put("version", "2220_68");
                    put("current", "1220_68");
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
    public void SlipSlidingAwayVersionHasTheOldTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Cancel Path Of Least Resistance. (Immune to Sense.) OR During your move phase, target opponent's character at an interior Cloud City site. Draw destiny. Relocate target to Weather Vane if destiny > target's ability. OR Relocate your character at an interior Cloud City site to Weather Vane.",
                card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_68", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2013, 8, 1), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void SlipSlidingAwayRelocatesYourCharacterAtInteriorCloudCitySiteToWeatherVane() {
        var scn = GetVersionScenario();
        var slip = scn.GetDSCard("version");
        var vane = scn.GetDSCard("vane");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToDSHand(slip);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardPlayAvailable(slip, "Relocate your character to Weather Vane"));
        scn.DSPlayCard(slip, "Relocate your character to Weather Vane");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, slip);
        assertTrue(scn.IsStackedOn(vane, trooper));
    }
}
