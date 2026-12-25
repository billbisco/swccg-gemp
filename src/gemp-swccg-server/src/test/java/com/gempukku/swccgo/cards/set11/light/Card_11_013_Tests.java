package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Threepio With His Parts Showing */
public class Card_11_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_13");
                    put("shmi", "11_12");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("djas", "1_171");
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
    public void ThreepioWithHisPartsShowingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Threepio With His Parts Showing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.C3PO);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.PROTOCOL);
        }});
    }

    @Test
    public void ThreepioWithHisPartsShowingMayPlaceTopCardOfUsedPileOnReserveDeckOncePerBattleOnlyWithShmi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("shmi"), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reserve Deck");
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("trooper"), scn.GetTopOfLSReserveDeck());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reserve Deck"));
        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.GetLSUsedPileCount() > 0);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reserve Deck"));
    }

    @Test
    public void ThreepioWithHisPartsShowingMayPlaceCardFromHandOnUsedPileToDrawTopCardOfReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("shmi"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Used Pile");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("luke")));
        assertInHand(scn.GetLSCard("trooper"), scn.GetLSCard("shmi"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
