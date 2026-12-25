package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Colo Claw Fish */
public class Card_13_060o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("killer", "13_36");
                    put("foe", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "13_60o");
                    put("hero", "1_171");
                    put("six", "3_135");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ColoClawFishPrintedDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Colo Claw Fish", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ColoClawFishPrintedDarkCancelsOpeeSeaKiller() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("killer"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("killer"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("killer")));
    }

    @Test
    public void ColoClawFishPrintedDarkStacksOneCardFromHandAndMayExchangeItForBattleDestinyJustDrawn() {
        //test1: only one card at a time is placed there; test2: battle destiny 1 is exchanged for the stacked 6
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("six"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hero"), scn.GetLSCard("foe"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("six"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("six")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test1
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        scn.DSChooseYes();
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Exchange");
        scn.PassAllResponses();
        assertEquals(6, scn.GetDSTotalDestiny()); //test2
        assertEquals(1, scn.GetStackedCards(scn.GetDSCard("card")).size());
        assertFalse(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("six")));
    }
}
