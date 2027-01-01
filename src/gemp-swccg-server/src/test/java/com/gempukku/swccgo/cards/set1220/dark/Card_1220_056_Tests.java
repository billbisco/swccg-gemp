package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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

public class Card_1220_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cantina", "1_128");
                    put("lsespa", "11_43");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("warroom", "1_287");
                    put("cave", "3_150");
                    put("tatooine", "1_289");
                    put("camp", "1_292");
                    put("hoth", "3_143");
                    put("espa", "11_93");
                    put("comscan", "1220_56");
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
    public void ComScanDetectionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("comscan").getBlueprint();

        assertEquals("ComScan Detection", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void ComScanDetectionPeeksAtTopOfOpponentsForcePile() {
        var scn = GetScenario();
        var comscan = scn.GetDSCard("comscan");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToDSHand(comscan);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSForcePile(luke);

        assertTrue(scn.DSCardPlayAvailable(comscan, "Peek at top of opponent's Force Pile"));
        scn.DSPlayCard(comscan, "Peek at top of opponent's Force Pile");
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Top card") || scn.DSHasCardChoiceAvailable(luke));
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, comscan);
        assertInZone(Zone.FORCE_PILE, luke);
    }

    private static boolean mayChoose(VirtualTableScenario scn, String key) {
        return DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard(key));
    }

    @Test
    public void ComScanDetectionDeploysALocationRelatedToAPlanetSiteOpponentJustDeployed() {
        var scn = GetScenario();
        var comscan = scn.GetDSCard("comscan");
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveCardsToDSHand(comscan);
        scn.MoveCardsToLSHand(cantina);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tatooine"), scn.GetDSCard("camp"), scn.GetDSCard("hoth"));
        scn.LSDeployCard(cantina);
        scn.LSChoose("Left");
        for (int i = 0; i < 10 && !(scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(comscan)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(comscan, "Deploy a related location");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(mayChoose(scn, "tatooine"));
        assertTrue(mayChoose(scn, "camp"));
        assertFalse(mayChoose(scn, "hoth"));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("tatooine"));
    }

    @Test
    public void ComScanDetectionDeploysWarRoomOnlyOncePerGame() {
        var scn = GetScenario();
        var comscan = scn.GetDSCard("comscan");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveCardsToDSHand(comscan);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("warroom"), scn.GetDSCard("cave"), scn.GetDSCard("camp"));
        scn.DSPlayCard(comscan, "Deploy War Room");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(mayChoose(scn, "warroom"));
        assertTrue(mayChoose(scn, "cave"));
        assertFalse(mayChoose(scn, "camp"));
        scn.DSChooseCard(scn.GetDSCard("warroom"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("warroom"));
        scn.MoveCardsToDSHand(comscan);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(comscan, "Deploy War Room"));
        assertTrue(scn.DSCardPlayAvailable(comscan, "Peek"));
    }

    @Test
    public void ComScanDetectionRaisesYourConvertedMosEspaToTheTop() {
        var scn = GetScenario();
        var comscan = scn.GetDSCard("comscan");
        var espa = scn.GetDSCard("espa");
        var lsespa = scn.GetLSCard("lsespa");
        scn.StartGame();
        scn.MoveLocationToTable(espa);
        scn.MoveCardsToDSHand(comscan);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(comscan, "Raise"));
        scn.MoveCardsToLSHand(lsespa);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(lsespa);
        scn.PassAllResponses();
        assertInZone(Zone.CONVERTED_LOCATIONS, espa);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(comscan, "Raise");
        scn.DSChooseCard(lsespa);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, espa);
        assertInZone(Zone.CONVERTED_LOCATIONS, lsespa);
    }
}
