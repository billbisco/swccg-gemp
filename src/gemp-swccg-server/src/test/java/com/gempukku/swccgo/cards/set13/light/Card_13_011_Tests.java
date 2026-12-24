package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_13_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("colo", "13_11");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("stacked", "1_70");
                    put("second", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("opee", "13_80");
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
    public void ColoClawFishStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("colo").getBlueprint();

        assertEquals("Colo Claw Fish", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ColoClawFishPlacesOneCardFromHandHere() {
        var scn = GetScenario();
        var colo = scn.GetLSCard("colo");
        var stacked = scn.GetLSCard("stacked");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(colo);
        scn.MoveCardsToLSHand(stacked, scn.GetLSCard("second"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(colo);
        scn.LSChooseCard(stacked);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(colo, stacked));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(colo));
    }

    @Test
    public void ColoClawFishExchangesJustDrawnBattleDestinyForCardHereOncePerDraw() {
        var scn = GetScenario();
        //test1: destiny 1 is exchanged for A Few Maneuvers, which counts as the draw
        //test2: the exchange is not offered again for the same draw
        var colo = scn.GetLSCard("colo");
        var stacked = scn.GetLSCard("stacked");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(colo);
        scn.StackCardsOn(colo, stacked);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(1);
        var drawn = scn.GetTopOfLSReserveDeck();
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
        int exchanges = 0;
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(colo);
            if (offeredNow) {
                scn.LSUseCardAction(colo);
                exchanges++;
            }
            else
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(1, exchanges); //test2
        assertEquals(6, scn.GetLSTotalDestiny()); //test1
        assertTrue(scn.IsStackedOn(colo, drawn));
    }

    @Test
    public void ColoClawFishCancelsOpeeSeaKiller() {
        var scn = GetScenario();
        var opee = scn.GetDSCard("opee");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("colo"));
        scn.MoveCardsToDSHand(opee);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(opee);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(opee));
    }
}
