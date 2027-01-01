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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_31 (Anything Goes only). */
public class Card_2210_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooine", "1_127");
                    put("falcon", "1_143");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("shortage", "2210_31");
                    put("chimaera", "9_154");
                    put("bobaMaint", "13_59");
                    put("lott", "12_110");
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
    public void AstromechShortageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shortage").getBlueprint();

        assertEquals("Astromech Shortage", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AstromechShortageDeploysOnTable() {
        var scn = GetScenario();
        var shortage = scn.GetDSCard("shortage");

        scn.StartGame();
        scn.MoveCardsToDSHand(shortage);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.DSCardPlayAvailable(shortage) || scn.DSDeployAvailable(shortage));
        scn.DSPlayCard(shortage);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, shortage);
    }

    @Test
    public void AstromechShortageReducesStarshipImmunityToAttritionByXDuringPowerSegment() {
        var scn = GetScenario();
        var shortage = scn.GetDSCard("shortage");
        var tatooine = scn.GetLSCard("tatooine");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        var chimaera = scn.GetDSCard("chimaera");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSSideOfTable(shortage);
        scn.MoveCardsToLocation(tatooine, falcon, chimaera);
        scn.BoardAsPilot(falcon, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(tatooine);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();

        float before = scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), chimaera);
        boolean offered = false;
        for (int i = 0; i < 24; i++) {
            if (dsHasCardActions(scn) && scn.DSCardActionAvailable(shortage, "Reduce starship immunity")) {
                scn.DSUseCardAction(shortage, "Reduce starship immunity");
                offered = true;
                break;
            }
            if (scn.LSGetDecision() != null) {
                scn.LSPass();
                continue;
            }
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
                continue;
            }
            break;
        }
        assertTrue(offered);
        scn.DSChooseCard(chimaera);
        scn.DSDecided(2);
        scn.PassAllResponses();

        assertEquals(before - 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), chimaera), scn.epsilon);
    }

    @Test
    public void AstromechShortageCancelsMaintenanceCharacterOrSenatorGameTextOncePerTurn() {
        var scn = GetScenario();
        var shortage = scn.GetDSCard("shortage");
        var lott = scn.GetDSCard("lott");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shortage);
        scn.MoveCardsToLocation(site, lott);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.DSCardActionAvailable(shortage, "Cancel character game text"));
        scn.DSUseCardAction(shortage, "Cancel character game text");
        scn.DSChooseCard(lott);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();

        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), lott));
    }

    private boolean dsHasCardActions(VirtualTableScenario scn) {
        return scn.DSGetDecision() != null && scn.DSGetADParam("cardId") != null;
    }

    private void reenterDsPhaseActions(VirtualTableScenario scn) {
        for (int i = 0; i < 6; i++) {
            if (dsHasCardActions(scn)) {
                return;
            }
            if (scn.LSGetDecision() != null && (scn.LSChoiceAvailable("Pass")
                    || scn.LSDecisionAvailable("optional") || scn.LSDecisionAvailable("Optional"))) {
                scn.LSPass();
                continue;
            }
            if (scn.DSGetDecision() != null && (scn.DSChoiceAvailable("Pass")
                    || scn.DSDecisionAvailable("optional") || scn.DSDecisionAvailable("Optional"))) {
                scn.DSPass();
                continue;
            }
            break;
        }
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_31");
                    put("current", "1210_31");
                    put("lott", "12_110");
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
    public void AstromechShortageVersionHasItsTextAndVersionInfo() {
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
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on table. During the power segment of a battle, may use X Force to reduce a starship's immunity to attrition by X for remainder of turn. Once per turn, may use 2 Force to cancel the game text of a [Maintenance] character or a senator for remainder of turn.",
                card.getGameText());
        assertNotEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1210_31", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2013, 4, 27), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void AstromechShortageVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetDSCard(currentOnTable ? "version" : "current");
                scn.StartGame();

                if (otherOut)
                    scn.MoveCardsToDSSideOfTable(onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }

    @Test
    public void AstromechShortageOriginalCancelsASenatorsGameText() {
        var scn = GetVersionScenario();
        var shortage = scn.GetDSCard("version");
        var lott = scn.GetDSCard("lott");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shortage);
        scn.MoveCardsToLocation(site, lott);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.DSCardActionAvailable(shortage, "Cancel character game text"));
        scn.DSUseCardAction(shortage, "Cancel character game text");
        scn.DSChooseCard(lott);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();

        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), lott));
    }
}
