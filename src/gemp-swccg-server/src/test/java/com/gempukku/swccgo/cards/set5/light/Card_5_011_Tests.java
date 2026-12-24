package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Wiorkettle */
public class Card_5_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wiorkettle", "5_11");
                    put("zutton", "2_24"); // Zutton
                    put("field", "4_81"); // Asteroid Field
                    put("cantina", "1_128"); // Cantina
                    put("yavin", "1_135"); // Yavin 4
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void WiorkettleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wiorkettle").getBlueprint();
        
        assertEquals("Wiorkettle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SNIVVIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void WiorkettlePowerPlusOneWithZutton() {
        var scn = GetScenario();
        var wiorkettle = scn.GetLSCard("wiorkettle");
        var zutton = scn.GetLSCard("zutton");
        var luke = scn.GetLSCard("luke");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, wiorkettle, luke);
        assertEquals(1, scn.GetPower(wiorkettle));
        scn.MoveCardsToLocation(lstart, zutton);
        assertEquals(1, scn.GetPower(wiorkettle));
        scn.MoveCardsToLocation(dstart, zutton);
        assertEquals(1 + 1, scn.GetPower(wiorkettle));
    }

    @Test
    public void WiorkettlePlacesAsteroidSectorFromHandInUsedPileToTakeASiteIntoHandForOneForce() {
        var scn = GetScenario();
        //test1: sites only, not a system
        //test2: once per control phase
        var wiorkettle = scn.GetLSCard("wiorkettle");
        var field = scn.GetLSCard("field");
        var cantina = scn.GetLSCard("cantina");
        var yavin = scn.GetLSCard("yavin");
        var luke = scn.GetLSCard("luke");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, wiorkettle);
        scn.MoveCardsToLSHand(field);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.MoveCardsToTopOfLSReserveDeck(cantina, yavin, luke);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(wiorkettle);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(cantina)); //test1
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();
        assertInHand(cantina);
        assertInZone(Zone.USED_PILE, field);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wiorkettle)); //test2
    }

    @Test
    public void WiorkettleNeedsAnAsteroidSectorInHand() {
        var scn = GetScenario();
        var wiorkettle = scn.GetLSCard("wiorkettle");
        var yavin = scn.GetLSCard("yavin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, wiorkettle);
        scn.MoveCardsToLSHand(yavin);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(wiorkettle));
    }
}
