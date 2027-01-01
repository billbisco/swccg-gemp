package com.gempukku.swccgo.cards.set2210.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_56 (Anything Goes only). */
public class Card_2210_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsblaster", "1_152");
                }},
                new HashMap<>() {{
                    put("attack", "2210_56");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("vader", "1210_7");
                    put("saber", "1_324");
                    put("black3", "1210_74");
                    put("ds613", "1_174");
                    put("dantooine", "1_282");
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
    public void CoordinatedAttackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("attack").getBlueprint();

        assertEquals("Coordinated Attack", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }



    @Test
    public void CoordinatedAttackLostCancelsHeroicAndImmunityToAttritionThisTurn() {
        var scn = GetScenario();
        var attack = scn.GetDSCard("attack");
        var black3 = scn.GetDSCard("black3");
        var ds613 = scn.GetDSCard("ds613");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, black3);
        scn.BoardAsPilot(black3, ds613);
        scn.MoveCardsToDSHand(attack);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.HasKeyword(black3, Keyword.HEROIC));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), black3), scn.epsilon);
        assertTrue(scn.DSCardPlayAvailable(attack, "Cancel Heroic"));
        scn.DSPlayCard(attack, "Cancel Heroic");
        scn.DSChooseCard(black3);
        scn.PassAllResponses();

        assertFalse(scn.HasKeyword(black3, Keyword.HEROIC));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), black3), scn.epsilon);
        assertInZone(Zone.LOST_PILE, attack);
    }

    /** Dark Side hits Luke with the given weapon and Light Side declines to respond to the hit. */
    private VirtualTableScenario hitLukeWith(String character, String weapon, int draws) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(character), luke);
        scn.AttachCardsTo(scn.GetDSCard(character), scn.GetDSCard(weapon));
        scn.AttachCardsTo(luke, scn.GetLSCard("lsblaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("attack"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        for (int i = 0; i < draws; ++i)
            scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        for (int i = 0; i < draws; ++i)
            scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
        scn.LSExpectDecision("ptional responses");
        scn.LSPass();
        assertTrue(luke.isHit());
        return scn;
    }

    @Test
    public void CoordinatedAttackUsedPlacesJustHitTargetAndAllCardsOnItInOwnersUsedPile() {
        var scn = hitLukeWith("trooper", "blaster", 1);
        var attack = scn.GetDSCard("attack");

        assertTrue(scn.DSCardPlayAvailable(attack, "Place target"));
        scn.DSPlayCard(attack, "Place target");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, scn.GetLSCard("luke"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("lsblaster"));
        assertInZone(Zone.USED_PILE, attack);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void CoordinatedAttackUsedIsNotOfferedAfterALightsaberHit() {
        var scn = hitLukeWith("vader", "saber", 2);

        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("attack")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_56");
                    put("current", "1210_56");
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
    public void CoordinatedAttackVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("USED: If you just hit a target with a non-lightsaber, non-[Permanent Weapon] weapon, place target (and all cards on it) in owner's Used Pile. LOST: Cancel Heroic (and any immunity to attrition) on a character or starship this turn.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_56", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
