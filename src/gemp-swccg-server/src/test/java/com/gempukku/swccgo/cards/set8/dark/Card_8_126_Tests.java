package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_8_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("nabrun", "1_97");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("arrest", "8_126");
                    put("tanbris", "1_185");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("elis", "1_243");
                    put("bay", "1_291");
                    put("cantina", "1_290");
                }},
                20,
                20,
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
    public void ImperialArrestOrderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("arrest").getBlueprint();

        assertEquals("Imperial Arrest Order", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void ImperialArrestOrderAddsTwoToForfeitOfUniqueImperialsOfAbilityLessThanThree() {
        var scn = GetScenario();
        var arrest = scn.GetDSCard("arrest");
        var tanbris = scn.GetDSCard("tanbris");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: ability 2; test2: ability 6; test3: non-unique
        scn.MoveCardsToLocation(dsSite, tanbris, vader, trooper);
        int forfeit = scn.GetForfeit(trooper);
        scn.MoveCardsToDSSideOfTable(arrest);
        assertEquals(5, scn.GetForfeit(tanbris)); //test1
        assertEquals(8, scn.GetForfeit(vader)); //test2
        assertEquals(forfeit, scn.GetForfeit(trooper)); //test3
    }

    @Test
    public void ImperialArrestOrderDeploysDockingBayFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var arrest = scn.GetDSCard("arrest");
        var bay = scn.GetDSCard("bay");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(arrest);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(bay, cantina);
        scn.DSUseCardAction(arrest, "Deploy docking bay");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(bay);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
    }

    @Test
    public void ImperialArrestOrderLimitsElisHelrotToOwnersMovePhase() {
        var scn = GetScenario();
        var arrest = scn.GetDSCard("arrest");
        var tanbris = scn.GetDSCard("tanbris");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var elis = scn.GetDSCard("elis");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: without Imperial Arrest Order in opponent's control phase; test2: with it; test3: own move phase
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, trooper, vader);
        scn.MoveCardsToLocation(cantina, tanbris);
        scn.MoveCardsToDSHand(elis);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(elis)); //test1
        scn.MoveCardsToDSSideOfTable(arrest);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(elis)); //test2
        scn.SkipToPhase(Phase.MOVE);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
    }
}
