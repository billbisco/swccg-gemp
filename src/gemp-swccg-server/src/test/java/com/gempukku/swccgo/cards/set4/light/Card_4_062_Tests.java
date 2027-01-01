package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** This Is More Like It */
public class Card_4_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                    put("card", "4_62"); // This Is More Like It
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("wrong", "3_112"); // This Is Just Wrong
                    put("storm", "1_194"); // Stormtrooper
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
    public void ThisIsMoreLikeItStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("This Is More Like It", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario AttritionFrom(String opponent, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard(opponent));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.SkipToEndOfPowerSegment(true);
        scn.DSPass();
        return scn;
    }
    @Test
    public void ThisIsMoreLikeItLosesForceToReduceOwnAttritionBySameAmount() {
        var scn = AttritionFrom("vader", 4);
        assertEquals(5, scn.GetUnpaidLSAttrition());
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertEquals("5", scn.LSGetFirstADParam("max"));
        scn.LSDecided(3);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetUnpaidLSAttrition());
        assertEquals(lost + 3, scn.GetLSLostPileCount());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }
    @Test
    public void ThisIsMoreLikeItIsNotOfferedWithoutAttritionAgainstYou() {
        var scn = AttritionFrom("storm", 0);
        scn.LSExpectDecision("esponses");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void ThisIsMoreLikeItMayBeDeclined() {
        var scn = AttritionFrom("vader", 4);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.PassAllResponses();
        assertEquals(5, scn.GetUnpaidLSAttrition());
        assertInHand(scn.GetLSCard("card"));
    }
    private VirtualTableScenario OpponentDeploysThisIsJustWrong() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wrong"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("wrong"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        return scn;
    }
    @Test
    public void ThisIsMoreLikeItCancelsThisIsJustWrongBeingDeployed() {
        var scn = OpponentDeploysThisIsJustWrong();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("wrong")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
    }
    @Test
    public void ThisIsMoreLikeItCancelsThisIsJustWrongOnTable() {
        var scn = OpponentDeploysThisIsJustWrong();
        scn.PassAllResponses();
        assertEquals(1, scn.GetPower(scn.GetLSCard("leia")));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("wrong"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("wrong")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
    }
}
