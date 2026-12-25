package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chances", "1_77");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("overestimate", "1_279");
                }},
                25,
                25,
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
    public void DontUnderestimateOurChancesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chances").getBlueprint();

        assertEquals("Don't Underestimate Our Chances", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DontUnderestimateOurChancesTriplesBattleDamageForEventualLoser() {
        var scn = GetScenario();
        var chances = scn.GetLSCard("chances");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: (6 - 3) x 3
        scn.MoveCardsToLocation(dsSite, luke, vader);
        scn.MoveCardsToLSHand(chances);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(dsSite, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 30 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(chances)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(chances);
        scn.PassAllResponses();
        int difference = scn.GetDSTotalPower() - scn.GetLSTotalPower();
        scn.SkipToDamageSegment(false);
        assertEquals(3 * difference, scn.GetUnpaidLSBattleDamage()); //test1
    }

    @Test
    public void DontUnderestimateOurChancesMayNotBePlayedWhenYouInitiateBattle() {
        var scn = GetScenario();
        var chances = scn.GetLSCard("chances");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke, vader);
        scn.MoveCardsToLSHand(chances);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(dsSite, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(chances));
    }

    @Test
    public void DontUnderestimateOurChancesTriplesResultOfYouOverestimateTheirChances() {
        var scn = GetScenario();
        var chances = scn.GetLSCard("chances");
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var overestimate = scn.GetDSCard("overestimate");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, chewie, vader);
        scn.MoveCardsToLSHand(chances);
        scn.MoveCardsToDSHand(overestimate);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(lsSite, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(overestimate)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(overestimate);
        scn.LSPlayCard(chances, "Triple");
        scn.PassAllResponses();
        int difference = scn.GetLSTotalPower() - scn.GetDSTotalPower();
        scn.SkipToDamageSegment(false);
        assertEquals(9 * difference, scn.GetUnpaidDSBattleDamage());
    }
}
