package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** You Do Have Your Moments */
public class Card_204_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("card", "204_23"); // You Do Have Your Moments
                }},
                new HashMap<>() {{
                    put("djas", "1_171"); // Djas Puhr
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
    public void YouDoHaveYourMomentsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("You Do Have Your Moments", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario BattleDestinyDrawn(boolean byOpponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("djas"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        if (byOpponent) {
            scn.LSChooseNo();
            scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
            scn.DSChooseYes();
        }
        else scn.LSChooseYes();
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }
    @Test
    public void YouDoHaveYourMomentsCancelsAndRedrawsOpponentsDestiny() {
        var scn = BattleDestinyDrawn(true);
        scn.LSPlayCard(scn.GetLSCard("card"), "ancel");
        scn.PassAllResponses();
        assertEquals(1, scn.GetUnpaidLSAttrition());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }
    @Test
    public void YouDoHaveYourMomentsAddsThreeToBattleDestinyJustDrawn() {
        var scn = BattleDestinyDrawn(false);
        scn.LSPlayCard(scn.GetLSCard("card"), "3");
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(4 + 3, scn.GetUnpaidDSAttrition());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }
}
