package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eye", "1106_3");
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                    put("outrider", "10_17");
                    put("dash", "10_6");
                    put("yt", "8_80");
                    put("rayc", "1105_17");
                    put("bespin", "5_76");
                    put("skate", "10_20");
                }},
                new HashMap<>() {{
                    put("hunter", "4_170");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                objectiveOutsideDeck("109_4"),
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BeldonsEyeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("eye").getBlueprint();

        assertEquals("Beldon's Eye", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BeldonsEyeDeploysOnTable() {
        var scn = GetScenario();
        var eye = scn.GetLSCard("eye");

        scn.StartGame();
        scn.MoveCardsToLSHand(eye);
        scn.SkipToLSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(eye));
        scn.LSPlayCard(eye);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, eye);
    }

    @Test
    public void BeldonsEyeYourIndependentStarshipsAreDefenseValuePlusTwoAtBespinLocations() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");
        var bespin = scn.GetLSCard("bespin");
        var tibrin = scn.GetLSCard("tibrin");
        var hunter = scn.GetDSCard("hunter");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(bespin, outrider, hunter, scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard("skate"));
        scn.BoardAsPilot(outrider, scn.GetLSCard("dash"));
        int yours = scn.GetDefense(outrider);
        int opponents = scn.GetDefense(hunter);
        int notIndependent = scn.GetDefense(scn.GetLSCard("xwing"));
        int elsewhere = scn.GetDefense(scn.GetLSCard("skate"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("eye"));
        scn.SkipToLSTurn();
        assertEquals(yours + 2, scn.GetDefense(outrider));
        assertEquals(opponents, scn.GetDefense(hunter));
        assertEquals(notIndependent, scn.GetDefense(scn.GetLSCard("xwing")));
        assertEquals(elsewhere, scn.GetDefense(scn.GetLSCard("skate")));
    }

    private void deployPhaseWithColony(VirtualTableScenario scn, boolean withColony, PhysicalCardImpl... hand) {
        scn.StartGame();
        if (withColony) {
            placeObjective(scn, scn.GetLSCard("objective"));
        }
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("eye"));
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveCardsToLSHand(hand);
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String key : new String[]{"outrider", "dash", "yt", "rayc"}) {
            if (scn.GetLSCard(key).getZone() != Zone.HAND) {
                scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(key));
            }
        }
        for (int i = 1; i <= 6; i++) {
            scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(i));
        }
        scn.DrainLSForcePileTo(4);
    }

    @Test
    public void BeldonsEyeDeploysStarfighterAndMatchingPilotFromReserveDeckForOneLessEach() {
        var scn = GetScenario();
        var eye = scn.GetLSCard("eye");
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        deployPhaseWithColony(scn, true);
        scn.LSUseCardAction(eye, "Deploy starfighter and pilot");
        scn.PassAllResponses();
        scn.LSChooseCard(outrider);
        scn.LSChooseCards(outrider, dash);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bespin"), outrider);
        assertTrue(scn.IsAboardAsPilot(outrider, dash));
        assertEquals(4 - 1 - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(eye, "Deploy starfighter"));
    }

    @Test
    public void BeldonsEyeDeploysStarfighterAndPilotFromHandWithoutSearching() {
        var scn = GetScenario();
        var eye = scn.GetLSCard("eye");
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        deployPhaseWithColony(scn, true, outrider, dash);
        scn.LSUseCardAction(eye, "Deploy starfighter and pilot");
        scn.LSChooseNo();
        scn.LSChooseCard(outrider);
        scn.LSChooseCard(dash);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(outrider, dash));
        assertEquals(4 - 1 - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void BeldonsEyeStarfighterMustBeUnique() {
        var scn = GetScenario();
        var eye = scn.GetLSCard("eye");
        var yt = scn.GetLSCard("yt");
        deployPhaseWithColony(scn, true, yt, scn.GetLSCard("rayc"));
        scn.LSUseCardAction(eye, "Deploy starfighter and pilot");
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.LS, yt));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("outrider")));
    }

    @Test
    public void BeldonsEyeNeedsQuietMiningColonyToDeployThem() {
        var scn = GetScenario();
        deployPhaseWithColony(scn, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("eye"), "Deploy starfighter"));
    }

    /** The Objective starts outside the deck, so that the game starts as usual; placeObjective puts it on table. */
    private static StartingSetup objectiveOutsideDeck(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", id);
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private void placeObjective(VirtualTableScenario scn, PhysicalCardImpl objective) {
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }
}
