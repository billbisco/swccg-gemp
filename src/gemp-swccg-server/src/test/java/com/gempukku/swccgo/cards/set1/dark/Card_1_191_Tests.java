package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_191_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("prophetess", "1_191");
                    put("vader", "1_168");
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
    public void ProphetessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prophetess").getBlueprint();

        assertEquals("Prophetess", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void ProphetessRetrievesOneForceWhenWinnerIsPredicted() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var prophetess = scn.GetDSCard("prophetess");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, prophetess, vader, rebel);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), prophetess), scn.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsSite);
        scn.DSChooseOption("Dark side");
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ProphetessLosesOneForceWhenPredictionIsWrong() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var prophetess = scn.GetDSCard("prophetess");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, prophetess, vader, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsSite);
        scn.DSChooseOption("Light side");
        int lost = scn.GetDSLostPileCount();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void ProphetessDoesNotPredictWhenOpponentInitiatesBattle() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var prophetess = scn.GetDSCard("prophetess");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, prophetess, vader, rebel);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ProphetessDoesNotPredictWhenNotPresentAtBattle() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var prophetess = scn.GetDSCard("prophetess");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, prophetess);
        scn.MoveCardsToLocation(lsSite, vader, rebel);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
