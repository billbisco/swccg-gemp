package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("rebellion", "9_127");
                    put("throne", "9_147");
                    put("vader", "1_168");
                    put("emperor", "9_109");
                    put("trooper", "1_194");
                }},
                15,
                15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void InsignificantRebellionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rebellion").getBlueprint();

        assertEquals("Insignificant Rebellion", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void InsignificantRebellionCostsTwoForceToDeploy() {
        var scn = GetScenario();
        var rebellion = scn.GetDSCard("rebellion");

        scn.StartGame();
        scn.MoveCardsToDSHand(rebellion);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rebellion);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, rebellion);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void InsignificantRebellionMakesOpponentLoseOneForceAndStackItWhenYouWinBattle() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var rebellion = scn.GetDSCard("rebellion");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, vader, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsSite);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponsesUntil("Choose Force to lose");
        var top = scn.GetTopOfLSReserveDeck();
        scn.LSPayForceLossFromReserveDeck();
        assertTrue(scn.IsStackedOn(rebellion, top));
        assertEquals(1, scn.GetStackedCards(rebellion).size());
    }

    @Test
    public void InsignificantRebellionDoesNothingWhenYouLoseBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rebellion = scn.GetDSCard("rebellion");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, trooper, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        assertTrue(scn.GetStackedCards(rebellion).isEmpty());
    }

    private VirtualTableScenario LukeWinsDuelWithCardsStacked(int cards) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rebellion = scn.GetDSCard("rebellion");
        var throne = scn.GetDSCard("throne");
        var vader = scn.GetDSCard("vader");
        var emperor = scn.GetDSCard("emperor");
        scn.StartGame();
        scn.StackCardsFaceDownOn(rebellion, scn.GetLSFillerRange(cards));
        scn.MoveCardsToLocation(throne, vader, emperor);
        scn.MoveCardsToLocation(throne, luke);
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.DSChooseAction("Initiate a Luke/Vader duel");
        return scn;
    }

    @Test
    public void InsignificantRebellionAddsThreeForEachCardStackedToCrossOverAttempt() {
        //test1: Stormtrooper destiny of 1 + 12 is more than 12
        var scn = LukeWinsDuelWithCardsStacked(4);
        scn.PassAllResponsesUntilGameEnds();
        assertTrue(scn.DSWonGame()); //test1
    }

    @Test
    public void InsignificantRebellionDoesNotCrossLukeOverWithThreeCardsStacked() {
        //test1: Stormtrooper destiny of 1 + 9 is not more than 12
        var scn = LukeWinsDuelWithCardsStacked(3);
        scn.PassAllResponsesUntil("Choose Control action"); //test1
    }
}
