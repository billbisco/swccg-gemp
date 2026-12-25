package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Enter The Bureaucrat */
public class Card_12_133_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                }},
                new HashMap<>() {{
                    put("card", "12_133"); // Enter The Bureaucrat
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
    public void EnterTheBureaucratStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Enter The Bureaucrat", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EnterTheBureaucratDeploysAfterLosingThreeForceToForceDrainAndLimitsLaterDrainHereToOne() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var cantina = scn.GetLSCard("cantina");
        var obi = scn.GetLSCard("obi");
        var saber = scn.GetLSCard("saber");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, obi);
        scn.AttachCardsTo(obi, saber);
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        Drain(scn);
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassResponses("FORCE_LOSS");
        scn.DSDeployCard(card);
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(cantina, card));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        Drain(scn);
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void EnterTheBureaucratMayBePlacedInUsedPileToDrawTwoCards() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.AttachCardsTo(cantina, card);
        scn.SkipToPhase(Phase.DEPLOY);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(card, "Place in Used Pile");
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetDSHandCount());
        assertInZone(Zone.TOP_OF_USED_PILE, card);
    }

    private void Drain(VirtualTableScenario scn) {
        scn.LSForceDrainAt(scn.GetLSCard("cantina"));
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponses();
    }
}
