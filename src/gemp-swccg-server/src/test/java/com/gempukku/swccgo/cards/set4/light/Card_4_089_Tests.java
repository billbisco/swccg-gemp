package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Dagobah: Yoda's Hut */
public class Card_4_089_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_89"); // Yodas Hut
                    put("yoda", "4_2"); // Yoda
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YodasHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dagobah: Yoda's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetAttritionCalculated(boolean yodaHere, boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (yodaHere)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("yoda"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    @Test
    public void YodasHutMaySubtractTwoFromAttritionAgainstYouAtAnotherLocationIfYodaHere() {
        var scn = GetAttritionCalculated(true, false);
        assertEquals(4 + 1, scn.GetUnpaidLSAttrition());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reduce attrition");
        scn.PassAllResponses();
        assertEquals(4 + 1 - 2, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void YodasHutDoesNothingWithoutYodaOrWhenOpponentOccupies() {
        var scn = GetAttritionCalculated(false, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn = GetAttritionCalculated(true, true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
