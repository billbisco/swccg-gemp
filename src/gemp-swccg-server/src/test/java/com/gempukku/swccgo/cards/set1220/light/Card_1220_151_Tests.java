package com.gempukku.swccgo.cards.set1220.light;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scan", "1220_151");
                    put("throne", "1_138");
                    put("warroom", "1_139");
                    put("yavin", "1_135");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("conflict", "5_139");
                    put("blaster", "1_317");
                    put("bluffs", "2_150");
                    put("bluff", "1_194");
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
    public void PerimeterScanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scan").getBlueprint();

        assertEquals("Perimeter Scan", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void PerimeterScanDeploysRelatedSystemWhenTwoRelatedUniqueSitesAreOnTable() {
        var scn = GetScenario();
        var scan = scn.GetLSCard("scan");
        var throne = scn.GetLSCard("throne");
        var warroom = scn.GetLSCard("warroom");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLSHand(scan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(yavin);

        assertTrue(scn.LSCardPlayAvailable(scan, "Deploy related system from Reserve Deck"));
        scn.LSPlayCard(scan, "Deploy related system from Reserve Deck");
        for (int i = 0; i < 20; i++) {
            if (yavin.getZone() == Zone.LOCATIONS
                    && (scan.getZone() == Zone.USED_PILE || scan.getZone() == Zone.TOP_OF_USED_PILE)) {
                break;
            }
            if (scn.LSHasCardChoiceAvailable(yavin)) {
                scn.LSChooseCard(yavin);
                continue;
            }
            if (scn.LSDecisionAvailable("which side") || scn.LSDecisionAvailable("On which side")) {
                scn.LSChoose("Left");
                continue;
            }
            scn.PassAllResponses();
        }
        assertEquals(Zone.LOCATIONS, yavin.getZone());
        assertInZone(Zone.USED_PILE, scan);
    }

    /** End This Destructive Conflict makes Luke (power 3) power -4 in a battle, up to Light's chance to respond. */
    private VirtualTableScenario lukesPowerIsReduced() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("conflict"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scan"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPlayCard(scn.GetDSCard("conflict"));
        System.out.println("DBGC " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + scn.DSGetMultipleChoices());
        for (int i = 0; i < 20 && !(scn.LSDecisionAvailable("response") && scn.LSCardPlayAvailable(scn.GetLSCard("scan"), "Reset power")); i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) {
                scn.DSChooseCard(scn.GetLSCard("luke"));
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        return scn;
    }

    @Test
    public void PerimeterScanResetsAJustReducedPowerToThePrintedPowerForTheTurn() {
        var scn = lukesPowerIsReduced();
        var luke = scn.GetLSCard("luke");
        assertEquals(0, scn.GetPower(luke));
        scn.LSPlayCard(scn.GetLSCard("scan"), "Reset power");
        scn.PassAllResponses();
        assertEquals(3, scn.GetPower(luke));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("scan")));
    }

    @Test
    public void PerimeterScanIsNotPlayableWithOneUniqueSiteAndNoFaceDownCard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("scan")));
    }

    @Test
    public void PerimeterScanPeeksAtAFaceDownCard() {
        var scn = GetScenario();
        var bluffs = scn.GetDSCard("bluffs");
        scn.StartGame();
        scn.MoveLocationToTable(bluffs);
        scn.StackCardsFaceDownOn(bluffs, scn.GetDSCard("bluff"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("scan"), "Peek at face-down card");
        scn.PassAllResponses();
        System.out.println("DBGP " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + scn.LSGetBPChoices());
    }
}
