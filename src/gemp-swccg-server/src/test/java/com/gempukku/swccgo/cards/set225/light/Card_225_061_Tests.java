package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Let's Keep A Little Optimism Here */
public class Card_225_061_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "225_61");
                    put("luke", "1_19");
                    put("operative", "7_24");
                }},
                new HashMap<>() {{
                    put("code", "12_131");
                    put("motti", "1_164");
                    put("vader", "1_168");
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
    public void LetsKeepALittleOptimismHereVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Let's Keep A Little Optimism Here", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LetsKeepALittleOptimismHereVMakesOperativesForfeitZeroWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.gameState().setRenegadePlanet(Title.Tatooine);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("operative")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("operative")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    @Test
    public void LetsKeepALittleOptimismHereVKeepsYourForceDrainsFromBeingReducedWhileYouOccupyRenegadePlanetLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.gameState().setRenegadePlanet(Title.Tatooine);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertFalse(scn.game().getModifiersQuerying().cantReduceForceDrainAtLocation(scn.game().getGameState(), scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.DS, scn.LS));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertTrue(scn.game().getModifiersQuerying().cantReduceForceDrainAtLocation(scn.game().getGameState(), scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.DS, scn.LS));
    }

    @Test
    public void LetsKeepALittleOptimismHereVKeepsDoTheyHaveACodeClearanceFromModifyingForfeit() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("code"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        int forfeit = scn.GetForfeit(scn.GetDSCard("motti"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertEquals(forfeit - 3, scn.GetForfeit(scn.GetDSCard("motti")));
    }
}
