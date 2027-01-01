package com.gempukku.swccgo.cards.set4.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Rogue Asteroid */
public class Card_4_035o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue", "4_35o");
                    put("kessel", "1_126");
                    put("field", "4_81");
                    put("field2", "4_81");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("darkRogue", "4_130");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RogueAsteroidPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rogue").getBlueprint();

        assertEquals("Rogue Asteroid", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.MOBILE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /**
     * Light Side draws asteroid destiny 1 against a TIE Fighter (maneuver 3) at one of two related asteroid sectors: the total
     * is 2, and 4 with a Rogue Asteroid there. The other Rogue Asteroid, which came on table first, is at the other sector.
     */
    private VirtualTableScenario DrawAsteroidDestiny(boolean rogueAsteroidWithTie) {
        var scn = GetScenario();
        var field = scn.GetLSCard("field");
        var field2 = scn.GetLSCard("field2");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(field);
        scn.MoveLocationToTable(field2);
        scn.MoveCardsToLocation(field, tie, scn.GetLSCard("corvette"));
        scn.AttachCardsTo(field2, scn.GetDSCard("darkRogue"));
        if (rogueAsteroidWithTie) scn.AttachCardsTo(field, scn.GetLSCard("rogue"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(tie, "asteroid");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void RogueAsteroidPrintedAddsTwoToAsteroidDestinyWherePresentEvenIfAnotherIsAtAnotherSector() {
        var scn = DrawAsteroidDestiny(true);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie"));
    }

    @Test
    public void RogueAsteroidPrintedDoesNotAddToAsteroidDestinyAtAnotherSector() {
        var scn = DrawAsteroidDestiny(false);
        assertAtLocation(scn.GetLSCard("field"), scn.GetDSCard("tie"));
    }
}
