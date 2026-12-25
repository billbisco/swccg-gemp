package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** TIE Scout */
public class Card_1_305_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_305");
                    put("dengar", "4_100");
                    put("arnet", "8_101");
                    put("yavin", "1_296");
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
    public void TIEScoutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("TIE Scout", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPilotOrPassengerCapacity());
        assertEquals(1, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_SR);
        }});
    }

    @Test
    public void TIEScoutPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSCard("yavin")));
    }

    @Test
    public void TIEScoutMayAddOnePilotAndOnePassenger() {
        //test1: a second pilot does not fit; test2: one more passenger does, and then nobody
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"));
        assertTrue(Filters.hasAvailablePilotCapacity(scn.GetDSCard("arnet")).accepts(scn.game(), scn.GetDSCard("card")));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("arnet"));
        assertFalse(Filters.hasAvailablePilotCapacity(scn.GetDSCard("dengar")).accepts(scn.game(), scn.GetDSCard("card"))); //test1
        assertTrue(Filters.hasAvailablePassengerCapacity(scn.GetDSCard("dengar")).accepts(scn.game(), scn.GetDSCard("card"))); //test2
        scn.BoardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("dengar"));
        assertFalse(Filters.hasAvailablePassengerCapacity(scn.GetDSFiller(1)).accepts(scn.game(), scn.GetDSCard("card")));
    }
}
