package com.gempukku.swccgo.cards.set2210.dark;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_26 (Anything Goes only). */
public class Card_2210_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_156");
                }},
                new HashMap<>() {{
                    put("urrur", "2210_26");
                    put("urorru", "1210_25");
                    put("gaffi", "1_315");
                    put("farm", "1_292");
                    put("moseisley", "1_295");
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
    public void UrRurStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("urrur").getBlueprint();

        assertEquals("Ur'Ru'r", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void UrRurDeploysOnTatooine() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(urrur);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.DSDeployAvailable(urrur));
        scn.DSDeployCard(urrur);
        scn.DSChooseCard(site);
        scn.PassAllResponses();

        assertAtLocation(site, urrur);
        assertEquals(Zone.AT_LOCATION, urrur.getZone());
    }

    @Test
    public void UrRurDeploysTuskenWeaponFromReserveWhileWithURoRRu() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var urorru = scn.GetDSCard("urorru");
        var gaffi = scn.GetDSCard("gaffi");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, urrur, urorru);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(gaffi);
        assertTrue(scn.DSCardActionAvailable(urrur, "Tusken weapon"));
        scn.DSUseCardAction(urrur, "Tusken weapon");
        assertTrue(scn.DSDecisionAvailable("Choose card"));
        scn.DSChooseCard(gaffi);
        assertTrue(scn.DSDecisionAvailable("Choose"));
        scn.DSChooseCard(urrur);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(urrur, gaffi));
    }

    @Test
    public void UrRurMovesAsARegularMoveDuringDeployPhase() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var farm = scn.GetDSCard("farm");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(site, urrur);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.IsAdjacentTo(site, farm));
        assertTrue(scn.DSCardActionAvailable(urrur, "Move as a regular move"));
        scn.DSUseCardAction(urrur, "Move as a regular move");
        scn.PassForceUseResponses();
        scn.PassAllResponses();

        assertAtLocation(farm, urrur);
    }

    @Test
    public void UrRurAddsTwoToTuskenWeaponDestiny() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var gaffi = scn.GetDSCard("gaffi");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var site = scn.GetDSStartingLocation();
        var destiny2 = scn.GetDSDestiny(2);

        scn.StartGame();
        scn.MoveCardsToLocation(site, urrur, luke);
        scn.AttachCardsTo(urrur, gaffi);
        scn.AttachCardsTo(luke, blaster);
        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(2);
        assertTrue(scn.DSCanInitiateBattle(site));
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Battle just initiated"));
        assertTrue(scn.DSCardActionAvailable(gaffi, "Fire"));
        scn.DSUseCardAction(gaffi, "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        scn.DSChooseCard(luke);
        scn.PassWeaponFireWithDestinyDraw(2);
        scn.PassAllResponses();
        scn.PassResponses("Battle just initiated");
        scn.PassAllResponses();

        assertEquals(9, lastLoggedDestinyTotal(scn));
        assertTrue(destiny2.getZone() == Zone.USED_PILE || destiny2.getZone() == Zone.LOST_PILE);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(blaster, "Fire"));
    }

    private int lastLoggedDestinyTotal(VirtualTableScenario scn) {
        Integer last = null;
        for (String msg : scn.gameState().getLastMessages()) {
            String lower = msg.toLowerCase();
            int idx = lower.lastIndexOf("destiny: ");
            if (idx >= 0) {
                String rest = msg.substring(idx + "destiny: ".length()).trim();
                last = (int) Float.parseFloat(rest.split("[^0-9.]")[0]);
            }
        }
        assertTrue(last != null);
        return last;
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_26");
                    put("current", "1210_26");
                    put("dsite", "1_289");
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
    public void UrRurVersionHasItsTextAndVersionInfo() {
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
        assertEquals("Deploys only on Tatooine. During your deploy phase, if with URoRRuR'R'R, may deploy a weapon with 'Tusken' in lore here from Reserve Deck; reshuffle; your weapon destiny draws for such weapons are +2. During your deploy phase, Ur'Ru'r may make a regular move.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_26", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void UrRurVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetDSCard(currentOnTable ? "version" : "current");
                scn.StartGame();
                var site = scn.GetDSCard("dsite");
                scn.MoveLocationToTable(site);
                if (otherOut)
                    scn.MoveCardsToLocation(site, onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }
}
