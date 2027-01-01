package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Frostbite */
public class Card_3_101_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nightfall", "1_56"); // Nightfall
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "3_101"); // Frostbite
                    put("hoth", "3_143"); // Hoth
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("bay", "3_147"); // Hoth: Echo Docking Bay
                    put("trooper", "1_194"); // Stormtrooper
                    put("missing", "3_91"); // Snowtrooper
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
    public void FrostbiteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Frostbite", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void FrostbiteDeploysOnlyOnHothSystem() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoiceNotAvailable(perimeter));
        scn.DSChooseCard(hoth);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hoth, card));
    }

    @Test
    public void FrostbiteCostsEachPlayerOneForcePerCharacterAndTwoPerMissingCharacterAtEndOfOwnTurn() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var nightfall = scn.GetLSCard("nightfall");
        var luke = scn.GetLSCard("luke");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");
        var trooper = scn.GetDSCard("trooper");
        var missing = scn.GetDSCard("missing");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
        scn.AttachCardsTo(hoth, card, nightfall);
        assertTrue(scn.IsNighttimeAt(perimeter));
        scn.MoveCardsToLocation(perimeter, trooper, missing, luke);
        scn.MakeCardGoMissing(missing);
        scn.SkipToPhase(Phase.DRAW);
        int dsLost = scn.GetDSLostPileCount();
        int lsLost = scn.GetLSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(dsLost + 1 + 2, scn.GetDSLostPileCount());
        assertEquals(lsLost, scn.GetLSLostPileCount());
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lsLost + 1, scn.GetLSLostPileCount());
        assertEquals(dsLost + 1 + 2, scn.GetDSLostPileCount());
    }

    @Test
    public void FrostbiteIgnoresMarkerSitesWithoutNighttimeConditionsAndSitesThatAreNotMarkerSites() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var nightfall = scn.GetLSCard("nightfall");
        var rebel = scn.GetLSCard("rebel");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");
        var bay = scn.GetDSCard("bay");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(bay);
        scn.AttachCardsTo(hoth, card);
        scn.MoveCardsToLocation(perimeter, trooper);
        scn.SkipToPhase(Phase.DRAW);
        int dsLost = scn.GetDSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLocation(bay, rebel);
        scn.AttachCardsTo(hoth, nightfall);
        scn.SkipToPhase(Phase.DRAW);
        int lsLost = scn.GetLSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(dsLost, scn.GetDSLostPileCount());
        assertEquals(lsLost, scn.GetLSLostPileCount());
    }
}
