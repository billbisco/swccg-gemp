package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Frostbite */
public class Card_3_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("frostbite", "3_36");
                    put("hoth", "3_55"); // Hoth
                    put("perimeter", "3_56"); // Defensive Perimeter
                    put("trooper", "1_28"); // Rebel Trooper
                    put("night", "1_56"); // Nightfall
                }},
                new HashMap<>() {{
                    put("sunsdown", "1_230"); // Sunsdown
                    put("storm", "1_194"); // Stormtrooper
                    put("storm2", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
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
        var card = scn.GetLSCard("frostbite").getBlueprint();
        
        assertEquals("Frostbite", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void FrostbiteDeploysOnHothSystem() {
        var scn = GetScenario();
        var frostbite = scn.GetLSCard("frostbite");
        var hoth = scn.GetLSCard("hoth");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLSHand(frostbite);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(frostbite);
        assertTrue(scn.LSHasCardChoiceAvailable(hoth));
        assertTrue(scn.LSHasCardChoicesNotAvailable(lstart, dstart));
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hoth, frostbite));
    }

    /** Frostbite is on Hoth; the 3rd marker is under 'nighttime conditions' if asked. Skips to the end of Dark Side's turn. */
    private void EndDarkSidesTurn(VirtualTableScenario scn, boolean night) {
        var frostbite = scn.GetLSCard("frostbite");
        var hoth = scn.GetLSCard("hoth");
        var perimeter = scn.GetLSCard("perimeter");
        var sunsdown = scn.GetDSCard("sunsdown");
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
        scn.AttachCardsTo(hoth, frostbite);
        if (night) {
            scn.AttachCardsTo(hoth, sunsdown);
            assertTrue(scn.IsNighttimeAt(perimeter));
        }
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
    }

    @Test
    public void FrostbitePlayerLosesOneForceForEachCharacterPresentAtAMarkerSiteAtNightAtEndOfTheirTurn() {
        var scn = GetScenario();
        //test1: Dark Side's two characters, not Light Side's, not one at another site
        var perimeter = scn.GetLSCard("perimeter");
        var trooper = scn.GetLSCard("trooper");
        var storm = scn.GetDSCard("storm");
        var storm2 = scn.GetDSCard("storm2");
        var motti = scn.GetDSCard("motti");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, storm, storm2, trooper);
        scn.MoveCardsToLocation(dstart, motti);
        EndDarkSidesTurn(scn, true);
        assertTrue(scn.AwaitingDSForceLossPayment()); //test1
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void FrostbiteMissingCharacterCostsTwoForce() {
        var scn = GetScenario();
        var perimeter = scn.GetLSCard("perimeter");
        var storm = scn.GetDSCard("storm");
        var storm2 = scn.GetDSCard("storm2");
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, storm, storm2);
        scn.MakeCardGoMissing(storm);
        EndDarkSidesTurn(scn, true);
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2 + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void FrostbiteDoesNothingInDaylight() {
        var scn = GetScenario();
        var perimeter = scn.GetLSCard("perimeter");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, storm);
        EndDarkSidesTurn(scn, false);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(scn.LS, scn.GetCurrentPlayer());
    }
}
