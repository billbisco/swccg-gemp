package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ascension Guns (V) original version text of 1261_90 (plays the same as its neighbouring version). */
public class Card_2261_090_Tests {
    @Test
    public void IdentityAndVersionInfo() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_90", "current", "1261_90")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_90", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 8, 21),
                "USED: If opponent occupies your site, peek at the top two cards of Reserve Deck and take one into hand. \nLOST: During any move phase, lose 2 Force to relocate up to 3 of your characters from an interior Theed Palace site to a related Throne Room (or vice versa).");
    }

    private VirtualTableScenario GetPalaceScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guns", "2261_90");
                    put("throneRoom", "12_83");
                    put("generator", "13_31");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("trooper4", "1_28");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tie", "1_304");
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

    private VirtualTableScenario startAtMovePhaseWithTroopersAt(String site) {
        var scn = GetPalaceScenario();

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throneRoom"));
        scn.MoveLocationToTable(scn.GetLSCard("generator"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper3"), scn.GetLSCard("trooper4"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guns"));
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    private void relocateThreeTroopers(VirtualTableScenario scn, String from, String to) {
        var guns = scn.GetLSCard("guns");
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        int lifeForce = scn.GetLSLifeForceRemaining();

        assertTrue(scn.LSCardPlayAvailable(guns, "Relocate characters"));
        scn.LSPlayCard(guns, "Relocate characters");
        scn.LSChooseCard(scn.GetLSCard(from));
        scn.LSChooseCard(scn.GetLSCard(to));
        assertEquals(3, scn.LSGetChoiceMax());
        scn.LSChooseCards(trooper1, trooper2, trooper3);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(lifeForce - 2, scn.GetLSLifeForceRemaining());
        assertAtLocation(scn.GetLSCard(to), trooper1, trooper2, trooper3);
        assertAtLocation(scn.GetLSCard(from), scn.GetLSCard("trooper4"));
        assertInZone(Zone.LOST_PILE, guns);
    }

    @Test
    public void AscensionGunsRelocatesUpToThreeCharactersFromAnInteriorTheedPalaceSiteToTheThroneRoom() {
        relocateThreeTroopers(startAtMovePhaseWithTroopersAt("generator"), "generator", "throneRoom");
    }

    @Test
    public void AscensionGunsRelocatesUpToThreeCharactersFromTheThroneRoomToAnInteriorTheedPalaceSite() {
        relocateThreeTroopers(startAtMovePhaseWithTroopersAt("throneRoom"), "throneRoom", "generator");
    }

    @Test
    public void AscensionGunsMayRelocateDuringOpponentsMovePhaseButNotInAnotherPhase() {
        var scn = startAtMovePhaseWithTroopersAt("generator");
        var guns = scn.GetLSCard("guns");

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(guns, "Relocate characters"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(guns, "Relocate characters"));
    }

    @Test
    public void AscensionGunsPeeksAtTopTwoCardsAndTakesOneWhileOpponentOccupiesYourSite() {
        var scn = GetPalaceScenario();
        var guns = scn.GetLSCard("guns");
        var generator = scn.GetLSCard("generator");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(guns);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(generator, xwing);

        assertTrue(scn.LSCardPlayAvailable(guns, "Peek at top two cards of Reserve Deck"));
        scn.LSPlayCard(guns, "Peek at top two cards of Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(generator);
        scn.PassAllResponses();
        assertInHand(generator);
        assertInZone(Zone.RESERVE_DECK, xwing);
        assertInZone(Zone.USED_PILE, guns);
    }

    @Test
    public void AscensionGunsMayNotPeekWhileOpponentOccupiesOnlyYourSystem() {
        var scn = GetPalaceScenario();
        var guns = scn.GetLSCard("guns");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(guns);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardPlayAvailable(guns));
    }

    @Test
    public void AscensionGunsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetPalaceScenario();
        var card = scn.GetLSCard("guns").getBlueprint();

        assertEquals("Ascension Guns", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.LEGACY_BLOCK_6);
        }});
    }

}
