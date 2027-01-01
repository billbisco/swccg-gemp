package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Coruscant: 500 Republica */
public class Card_211_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "211_17"); //  500 Republica
                    put("platform", "211_18"); // Private Platform
                    put("grievous", "203_27"); // General Grievous
                    put("vader", "1_168"); // Darth Vader
                    put("sewer", "209_51"); // Sewer
                    put("bay", "12_166"); // Coruscant: Docking Bay
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Coruscant500RepublicaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coruscant: 500 Republica", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceUsedToMove(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(character), scn.GetDSCard("platform"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("platform"), scn.GetDSCard(character));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void Coruscant500RepublicaGrievousMovesFromHereForFree() {
        assertEquals(0, GetForceUsedToMove("grievous"));
        assertEquals(1, GetForceUsedToMove("vader"));
    }

    @Test
    public void Coruscant500RepublicaMayNotBeSeparatedFromPrivatePlatform() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveLocationToTable(scn.GetDSCard("sewer"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("card"), scn.GetDSCard("platform")));
    }
}
