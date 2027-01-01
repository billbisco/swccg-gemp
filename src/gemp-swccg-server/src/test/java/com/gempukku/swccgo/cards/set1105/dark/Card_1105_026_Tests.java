package com.gempukku.swccgo.cards.set1105.dark;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1105_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("alert", "1105_26");
                    put("chimaera", "9_154");
                    put("thrawn", "10_40");
                    put("judicator", "9_158");
                    put("tatooine", "1_289");
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
    public void AlertMyStarDestroyerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("alert").getBlueprint();

        assertEquals("Alert My Star Destroyer!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AlertMyStarDestroyerDeploysOnTable() {
        var scn = GetScenario();
        var alert = scn.GetDSCard("alert");

        scn.StartGame();
        scn.MoveCardsToDSHand(alert);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(alert));
        scn.DSDeployCard(alert);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, alert);
    }

    private VirtualTableScenario Ready(String inHand, String inReserveDeck) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("alert"));
        scn.MoveCardsToDSHand(scn.GetDSCard(inHand));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(15);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(inReserveDeck), scn.GetDSCard("vader"), scn.GetDSCard("judicator"));
        return scn;
    }

    private void CheckDeploys(String inHand, String inReserveDeck) {
        var scn = Ready(inHand, inReserveDeck);
        var alert = scn.GetDSCard("alert");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(alert, "Reveal");
        scn.DSChooseCard(scn.GetDSCard(inHand));
        scn.PassAllResponses();
        // the search shows the whole Reserve Deck, but only the match may be chosen
        assertEquals(List.of(scn.GetDSCard(inReserveDeck).getBlueprintId(true)), Selectable(scn));
        scn.DSChooseCard(scn.GetDSCard(inReserveDeck));
        scn.DSChooseOption("Pilot");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("chimaera"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("chimaera"), scn.GetDSCard("thrawn")));
        // Chimaera 9 and Thrawn 4
        assertEquals(force - 13, scn.GetDSForcePileCount());
    }

    @Test
    public void AlertMyStarDestroyerDeploysRevealedCapitalStarshipWithItsMatchingPilot() {
        CheckDeploys("chimaera", "thrawn");
    }

    @Test
    public void AlertMyStarDestroyerDeploysRevealedPilotWithTheMatchingCapitalStarship() {
        CheckDeploys("thrawn", "chimaera");
    }

    @Test
    public void AlertMyStarDestroyerIsOncePerDeployPhaseAndOnlyYours() {
        var scn = Ready("chimaera", "thrawn");
        var alert = scn.GetDSCard("alert");
        assertTrue(scn.DSCardActionAvailable(alert, "Reveal"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(alert, "Reveal"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(alert, "Reveal"));
    }

    @Test
    public void AlertMyStarDestroyerNeedsACapitalStarshipOrPilotInHand() {
        var scn = Ready("trooper", "thrawn");
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("alert"), "Reveal"));
    }

    private List<String> Selectable(VirtualTableScenario scn) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        List<String> result = new ArrayList<>();
        for (int i = 0; i < shown.size(); i++) {
            if (Boolean.parseBoolean(selectable.get(i))) {
                result.add(shown.get(i));
            }
        }
        return result;
    }
}
