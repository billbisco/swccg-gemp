package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("watto", "11_66");
                    put("cube", "11_90");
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
    public void WattoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("watto").getBlueprint();

        assertEquals("Watto", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.TOYDARIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.WATTO));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
    }

    @Test
    public void WattoMayFlyWithLandspeedTwo() {
        var scn = GetScenario();
        var watto = scn.GetDSCard("watto");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), watto);
        assertEquals(2, scn.GetLandspeed(watto));
    }

    @Test
    public void WattoTakesWattosChanceCubeIntoHandOnceDuringEachOfYourTurns() {
        var scn = GetScenario();
        var watto = scn.GetDSCard("watto");
        var cube = scn.GetDSCard("cube");
        var vader = scn.GetDSCard("vader");
        //test1: only that card
        //test2: once per turn, any phase
        //test3: not during the opponent's turn
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), watto);
        scn.MoveCardsToBottomOfDSReserveDeck(cube, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(watto, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.DS, cube));
        assertFalse(Selectable(scn, VirtualTableScenario.DS, vader)); //test1
        scn.DSChooseCard(cube);
        scn.PassAllResponses();
        assertInHand(cube);
        scn.MoveCardsToBottomOfDSReserveDeck(cube);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(watto)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(watto)); //test3
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(watto, "Take card into hand from Reserve Deck"));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
