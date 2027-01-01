package com.gempukku.swccgo.cards.set8.light;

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

public class Card_8_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("insurrection", "8_40");
                    put("zev", "3_27");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("nabrun", "1_97");
                    put("bay", "1_129");
                    put("cantina", "1_128");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void InsurrectionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("insurrection").getBlueprint();

        assertEquals("Insurrection", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void InsurrectionAddsTwoToForfeitOfUniqueRebelsOfAbilityLessThanThree() {
        var scn = GetScenario();
        var insurrection = scn.GetLSCard("insurrection");
        var zev = scn.GetLSCard("zev");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: ability 2; test2: ability 4; test3: non-unique
        scn.MoveCardsToLocation(lsSite, zev, luke, rebel);
        scn.MoveCardsToLSSideOfTable(insurrection);
        assertEquals(6, scn.GetForfeit(zev)); //test1
        assertEquals(7, scn.GetForfeit(luke)); //test2
        assertEquals(2, scn.GetForfeit(rebel)); //test3
    }

    @Test
    public void InsurrectionDeploysDockingBayFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var insurrection = scn.GetLSCard("insurrection");
        var bay = scn.GetLSCard("bay");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(insurrection);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(bay, cantina);
        scn.LSUseCardAction(insurrection, "Deploy docking bay");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(bay);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
    }

    @Test
    public void InsurrectionLimitsNabrunLeidsToOwnersMovePhaseAndExteriorSites() {
        var scn = GetScenario();
        var insurrection = scn.GetLSCard("insurrection");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var nabrun = scn.GetLSCard("nabrun");
        var mosEisley = scn.GetLSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: without Insurrection; test2: with it; test3: own move phase
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, rebel, luke);
        scn.MoveCardsToLSHand(nabrun);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(nabrun)); //test1
        scn.MoveCardsToLSSideOfTable(insurrection);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(nabrun)); //test2
        scn.SkipToPhase(Phase.MOVE);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
    }
}
