package com.gempukku.swccgo.cards.set1261.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1261_115_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("oola", "6_29");
                    put("lando", "13_27");
                    put("chewie", "109_1");
                    put("threepio", "1_5");
                    put("leia", "201_5");
                    put("han", "1_11");
                    put("jawa", "1_12");
                    put("boshek", "1_4");
                    put("quigon", "14_27");
                    put("ywing", "1_147");
                    put("gold4", "7_142");
                    put("hcf", "13_21");
                    put("tatooine", "1_127");
                    put("ketwol", "7_25");
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("shield", "1261_115");
                    put("vader", "1_168");
                    put("dsJawa", "1_182");
                    put("tie", "1_304");
                }},
                30, 30,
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
    public void WipeThemOutAllOfThemVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("shield").getBlueprint();
        assertEquals("Wipe Them Out, All Of Them", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private VirtualTableScenario started(boolean withShield) {
        var scn = GetScenario();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        return scn;
    }

    /** Vader battles Lando, Chewie with C-3PO, and Leia with Han (four battle destiny) and one more character. */
    private int lightDestiniesAtSite(boolean withShield, String extraLight, String extraDark) {
        var scn = started(withShield);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("lando"), scn.GetLSCard("chewie"), scn.GetLSCard("threepio"),
                scn.GetLSCard("leia"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        if (extraLight != null) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(extraLight));
        }
        if (extraDark != null) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(extraDark));
        }
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return Math.min(scn.GetLSBattleDestinyCount(), scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void WipeThemOutAllOfThemVLimitsOpponentToTwoBattleDestinyWithNonUniqueAlienInBattle() {
        assertEquals(4, lightDestiniesAtSite(false, "jawa", null));
        assertEquals(2, lightDestiniesAtSite(true, "jawa", null));
    }

    @Test
    public void WipeThemOutAllOfThemVLimitsOpponentToTwoBattleDestinyWithJediInBattle() {
        assertEquals(4, lightDestiniesAtSite(false, "quigon", null));
        assertEquals(2, lightDestiniesAtSite(true, "quigon", null));
    }

    @Test
    public void WipeThemOutAllOfThemVDoesNotLimitWithUniqueAlien() {
        assertEquals(4, lightDestiniesAtSite(true, "boshek", null));
    }

    @Test
    public void WipeThemOutAllOfThemVDoesNotCountYourOwnNonUniqueAlien() {
        assertEquals(4, lightDestiniesAtSite(true, null, "dsJawa"));
    }

    /** The Falcon (one from ability, one from its text) and Lando piloting a starfighter: three battle destiny. */
    private int lightDestiniesAtSystem(boolean withShield, String landosShip) {
        var scn = started(withShield);
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("hcf"), scn.GetLSCard(landosShip), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(landosShip), scn.GetLSCard("lando"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        return Math.min(scn.GetLSBattleDestinyCount(), scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void WipeThemOutAllOfThemVLimitsOpponentWithNonUniqueStarfighterInBattle() {
        assertEquals(3, lightDestiniesAtSystem(false, "ywing"));
        assertEquals(2, lightDestiniesAtSystem(true, "ywing"));
    }

    @Test
    public void WipeThemOutAllOfThemVDoesNotLimitWithUniqueStarfighters() {
        assertEquals(3, lightDestiniesAtSystem(true, "gold4"));
    }

    @Test
    public void WipeThemOutAllOfThemVCancelsOolasGameText() {
        for (boolean withShield : new boolean[]{true, false}) {
            var scn = started(withShield);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("oola"));
            scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
            scn.LSActivateForceCheat(2);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!withShield, scn.LSCardActionAvailable(scn.GetLSCard("oola")));
        }
    }

    private VirtualTableScenario ketwolExchangesDockingBay(boolean withShield) {
        var scn = started(withShield);
        var lost = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ketwol"));
        scn.MoveCardsToTopOfLSLostPile(lost);
        scn.MoveCardsToLSHand(scn.GetLSCard("bay"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("ketwol"), "Exchange docking bay");
        scn.PassAllResponses();
        assertInHand(lost);
        return scn;
    }

    @Test
    public void WipeThemOutAllOfThemVPlacesDockingBayExchangedByKetwolOutOfPlay() {
        var scn = ketwolExchangesDockingBay(true);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("bay"));
    }

    @Test
    public void DockingBayExchangedByKetwolStaysInLostPileWithoutWipeThemOutAllOfThemV() {
        var scn = ketwolExchangesDockingBay(false);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("bay")));
    }
}
