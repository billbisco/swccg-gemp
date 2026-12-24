package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "11_14");
                    put("shmi", "11_12");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void ThreepioWithHisPartsShowingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("threepio").getBlueprint();

        assertEquals("Threepio With His Parts Showing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.C3PO); }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.PROTOCOL); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Battle(VirtualTableScenario scn, PhysicalCardImpl companion) {
        var threepio = scn.GetLSCard("threepio");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), threepio, companion, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertTrue(scn.GetLSUsedPileCount() > 0);
    }

    @Test
    public void ThreepioWithHisPartsShowingPlacesTopCardOfUsedPileOnReserveDeckOncePerBattleWithShmi() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var shmi = scn.GetLSCard("shmi");

        Battle(scn, shmi);
        var top = scn.GetTopOfLSUsedPile();
        scn.LSUseCardAction(threepio, "Place top card of Used Pile");
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfLSReserveDeck());
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(threepio, "Place top card of Used Pile"));
    }

    @Test
    public void ThreepioWithHisPartsShowingCannotPlaceTopCardOfUsedPileWithoutShmi() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var luke = scn.GetLSCard("luke");

        Battle(scn, luke);
        assertFalse(scn.LSCardActionAvailable(threepio, "Place top card of Used Pile"));
    }

    @Test
    public void ThreepioWithHisPartsShowingPlacesCardFromHandOnUsedPileToDrawTopCardOfReserveDeckOncePerTurn() {
        var scn = GetScenario();
        //test1: the chosen card is used, the top card is drawn
        //test2: once per turn, but again in the opponent's turn
        var threepio = scn.GetLSCard("threepio");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), threepio);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(han, luke);
        scn.MoveCardsToTopOfLSReserveDeck(leia);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(threepio, "Place card from hand");
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, han); //test1
        assertInHand(leia, luke);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(threepio)); //test2
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(threepio, "Place card from hand"));
    }
}
