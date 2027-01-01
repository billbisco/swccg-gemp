package com.gempukku.swccgo.cards.set4.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Anger, Fear, Aggression */
public class Card_4_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_16"); // Anger, Fear, Aggression
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AngerFearAggressionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Anger, Fear, Aggression", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side inserts the card, which is then revealed; the game advances to Dark Side's next battle phase. */
    private VirtualTableScenario GetRevealed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(Zone.RESERVE_DECK, scn.GetLSCard("card").getZone());
        while (scn.GetLSCard("card").getZone() != Zone.TOP_OF_RESERVE_DECK) scn.MoveCardsToBottomOfDSReserveDeck(scn.GetTopOfDSReserveDeck());
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        return scn;
    }

    @Test
    public void AngerFearAggressionMakesOpponentLoseFourForceWithoutInitiatingBattle() {
        var scn = GetRevealed();
        scn.PassBattleActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 4, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void AngerFearAggressionCostsNothingWhenOpponentInitiatesBattle() {
        var scn = GetRevealed();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.PassBattleActions();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
    }
}
