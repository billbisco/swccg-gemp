package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Watto's Box */
public class Card_11_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("race", "11_24"); // Boonta Eve Podrace
                    put("podracer", "11_47"); // Anakin's Podracer
                }},
                new HashMap<>() {{
                    put("sebulba", "11_97"); // Sebulba's Podracer
                    put("card", "11_75"); // Watto's Box
                }},
                40, 40,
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
    public void WattosBoxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Watto's Box", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void WattosBoxDeploysOnTableOnlyIfYourRaceTotalsAreZero() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("race"), scn.GetDSCard("sebulba"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("card")));
        scn.StackCardsOn(scn.GetDSCard("sebulba"), scn.GetDSDestiny(1));
        scn.GetDSDestiny(1).setRaceDestinyForPlayer(scn.DS);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void WattosBoxAddsFiveToForceRetrievedByWinnerAndLostByLoser() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("race"), scn.GetLSCard("podracer"), scn.GetDSCard("sebulba"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(20));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetLSCard("race"), "Initiate a Podrace");
        scn.PassAllResponses();
        for (int destiny = 3; destiny <= 7; destiny++) {
            scn.StackCardsOn(scn.GetLSCard("podracer"), scn.GetLSDestiny(destiny));
            scn.GetLSDestiny(destiny).setRaceDestinyForPlayer(scn.LS);
        }
        int lost = scn.GetLSLostPileCount();
        int life = scn.GetDSLifeForceRemaining();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - (6 + 5), scn.GetDSLifeForceRemaining());
        assertEquals(lost - (6 + 5), scn.GetLSLostPileCount());
    }
}
