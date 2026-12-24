package com.gempukku.swccgo.cards.set1261.light;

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

public class Card_1261_117_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1261_117");
                    put("chewie", "109_1");
                    put("jawa", "1_12");
                    put("falcon", "13_21");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("onith", "1_187");
                    put("ig88", "109_11");
                    put("lom", "109_6");
                    put("jabba", "6_109");
                    put("jango", "201_25");
                    put("dsJawa", "1_182");
                    put("giran", "6_106");
                    put("vader", "1_168");
                    put("black3", "1_300");
                    put("tieScout", "1_305");
                    put("bossk", "7_301");
                    put("brangus", "7_169");
                    put("brangusV", "1263_2");
                    put("bay", "1_291");
                    put("st1", "1_194");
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
    public void AnotherPatheticLifeformVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("shield").getBlueprint();
        assertEquals("Another Pathetic Lifeform", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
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
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        return scn;
    }

    /** IG-88 with a bounty hunter, 4-LOM with Jabba, and Jango Fett with Chewie's permanent weapon (four battle destiny) and one more character. */
    private int darkDestiniesAtSite(boolean withShield, String extraDark, String extraLight) {
        var scn = started(withShield);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("ig88"), scn.GetDSCard("lom"), scn.GetDSCard("jabba"), scn.GetDSCard("jango"), scn.GetLSCard("chewie"));
        if (extraDark != null) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(extraDark));
        }
        if (extraLight != null) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(extraLight));
        }
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return Math.min(scn.GetDSBattleDestinyCount(), scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void AnotherPatheticLifeformVLimitsOpponentToTwoBattleDestinyWithNonUniqueAlienInBattle() {
        assertEquals(4, darkDestiniesAtSite(false, "dsJawa", null));
        assertEquals(2, darkDestiniesAtSite(true, "dsJawa", null));
    }

    @Test
    public void AnotherPatheticLifeformVLimitsOpponentToTwoBattleDestinyWithDarkJediInBattle() {
        assertEquals(4, darkDestiniesAtSite(false, "vader", null));
        assertEquals(2, darkDestiniesAtSite(true, "vader", null));
    }

    @Test
    public void AnotherPatheticLifeformVDoesNotLimitWithOnlyUniqueAliens() {
        assertEquals(4, darkDestiniesAtSite(true, "giran", null));
    }

    @Test
    public void AnotherPatheticLifeformVDoesNotCountYourOwnNonUniqueAlien() {
        assertEquals(4, darkDestiniesAtSite(true, null, "jawa"));
    }

    /** Bossk in Hound's Tooth: one battle destiny from ability with the others, one from its text; Jango adds one with the opponent's [Maintenance] Falcon. */
    private int darkDestiniesAtSystem(boolean withShield, String jangosShip) {
        var scn = started(withShield);
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("bossk"), scn.GetDSCard(jangosShip), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetDSCard(jangosShip), scn.GetDSCard("jango"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        return Math.min(scn.GetDSBattleDestinyCount(), scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void AnotherPatheticLifeformVLimitsOpponentWithNonUniqueStarfighterInBattle() {
        assertEquals(3, darkDestiniesAtSystem(false, "tieScout"));
        assertEquals(2, darkDestiniesAtSystem(true, "tieScout"));
    }

    @Test
    public void AnotherPatheticLifeformVDoesNotLimitWithUniqueStarfighters() {
        assertEquals(3, darkDestiniesAtSystem(true, "black3"));
    }

    @Test
    public void AnotherPatheticLifeformVCancelsMiiyoomOnithsGameText() {
        for (boolean withShield : new boolean[]{true, false}) {
            var scn = started(withShield);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("onith"));
            scn.MoveCardsToLSHand(scn.GetLSCard("jawa"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!withShield, scn.DSCardActionAvailable(scn.GetDSCard("onith")));
        }
    }

    private VirtualTableScenario brangusExchanges(boolean withShield, String brangus, String text) {
        var scn = started(withShield);
        var lost = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(brangus));
        scn.MoveCardsToTopOfDSLostPile(lost);
        scn.MoveCardsToDSHand(scn.GetDSCard("bay"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard(brangus), text);
        scn.PassAllResponses();
        assertInHand(lost);
        return scn;
    }

    @Test
    public void AnotherPatheticLifeformVPlacesDockingBayExchangedByBrangusGleeOutOfPlay() {
        var scn = brangusExchanges(true, "brangus", "Exchange docking bay");
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("bay"));
    }

    @Test
    public void DockingBayExchangedByBrangusGleeStaysInLostPileWithoutAnotherPatheticLifeformV() {
        var scn = brangusExchanges(false, "brangus", "Exchange docking bay");
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("bay")));
    }

    @Test
    public void AnotherPatheticLifeformVPlacesDockingBayExchangedAnywhereInLostPileOutOfPlay() {
        var scn = started(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("brangusV"));
        // The bay swaps with a random card, so it need not end up on top of the Lost Pile
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.MoveCardsToDSHand(scn.GetDSCard("bay"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("brangusV"), "Exchange hand card");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("bay"));
        assertEquals(4, scn.GetDSLostPileCount());
    }

    @Test
    public void AnotherPatheticLifeformVLeavesOtherExchangedCardInLostPile() {
        var scn = started(true);
        var trooper = scn.GetDSCard("st1");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("brangusV"));
        // A docking bay already in the Lost Pile was not exchanged
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("bay"), scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("brangusV"), "Exchange hand card");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(trooper));
        assertTrue(scn.GetDSCard("bay").getZone() != Zone.OUT_OF_PLAY);
    }
}
