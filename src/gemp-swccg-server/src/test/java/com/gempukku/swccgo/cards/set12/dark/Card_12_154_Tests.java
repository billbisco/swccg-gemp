package com.gempukku.swccgo.cards.set12.dark;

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

public class Card_12_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("advisor", "12_154");
                    put("cantina", "1_290");
                    put("arrest", "8_126");
                    put("trooper", "1_194");
                    put("battlePlains", "12_170");
                    put("tatooine", "1_289");
                    put("palace", "6_164");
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
    public void NeimoidianAdvisorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("advisor").getBlueprint();

        assertEquals("Neimoidian Advisor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NeimoidianAdvisorDeploysUniqueBattlegroundFromReserveDeckForTwoForce() {
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");
        var cantina = scn.GetDSCard("cantina");
        var arrest = scn.GetDSCard("arrest");
        var palace = scn.GetDSCard("palace");

        scn.StartGame();
        //test1: only a unique battleground which is not on table
        scn.MoveCardsToDSHand(advisor);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(cantina, palace, arrest);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(advisor, "battleground");
        scn.PassAllResponses();
        assertEquals("false", scn.DSGetADParam("selectable")[scn.DSGetBPChoices().indexOf("6_164")]); //test1
        assertEquals("true", scn.DSGetADParam("selectable")[scn.DSGetBPChoices().indexOf("1_290")]); //test1
        scn.DSChooseCard(cantina);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
    }

    @Test
    public void NeimoidianAdvisorMayNotBePlayedWithOneForce() {
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");

        scn.StartGame();
        scn.MoveCardsToDSHand(advisor);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(advisor));
    }
}
