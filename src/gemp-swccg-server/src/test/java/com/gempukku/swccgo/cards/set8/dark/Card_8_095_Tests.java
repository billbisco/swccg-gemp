package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Corporal Avarik */
public class Card_8_095_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "8_95");
                    put("bike", "8_169");
                    put("scout", "3_156");
                    put("backdoor", "8_159");
                    put("cantina", "1_290");
                    put("trouble", "1_256");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorporalAvarikStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Corporal Avarik", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    @Test
    public void CorporalAvarikAddsThreeToPowerOfSpeederBikeOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("backdoor"));
        scn.MoveCardsToLocation(scn.GetDSCard("backdoor"), scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("card"));
        assertEquals(1 + 3, scn.GetPower(scn.GetDSCard("bike")));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("scout")));
    }

    /** Dark Side draws battle destiny 3 in a battle with Corporal Avarik on a speeder bike or on foot. */
    private int GetTotalDestiny(boolean onBike) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("backdoor"));
        scn.MoveCardsToLocation(scn.GetDSCard("backdoor"), scn.GetDSCard("bike"), scn.GetDSCard("card"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetLSCard("trooper"));
        if (onBike)
            scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("backdoor"));
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void CorporalAvarikAddsOneToTotalBattleDestinyWhenPilotingSpeederBike() {
        assertEquals(3 + 1, GetTotalDestiny(true));
        assertEquals(3, GetTotalDestiny(false));
    }

    @Test
    public void CorporalAvarikAddsOneDestinyToTotalPowerInLocalTroubleBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("card"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trouble"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCard(scn.GetDSCard("trouble"));
        scn.DSChooseCards(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.game().getGameState(), scn.DS, false, true));
    }
}
