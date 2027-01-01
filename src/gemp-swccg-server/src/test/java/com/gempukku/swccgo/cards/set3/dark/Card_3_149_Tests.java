package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_3_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("ridge", "3_149");
                    put("walker", "3_154");
                    put("pilot", "1_164");
                    put("perimeter", "3_144");
                    put("other", "3_156");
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
    public void HothNorthRidgeDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ridge").getBlueprint();

        assertEquals("Hoth: North Ridge (4th Marker)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_4);
        }});
    }

    @Test
    public void HothNorthRidgeDarkYourAtAtsMoveHereForFree() {
        for (boolean toRidge : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("ridge"));
            scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
            scn.MoveCardsToLocation(toRidge ? scn.GetDSCard("perimeter") : scn.GetDSCard("ridge"), scn.GetDSCard("walker"));
            scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("pilot"));
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSMoveCard(scn.GetDSCard("walker"), toRidge ? scn.GetDSCard("ridge") : scn.GetDSCard("perimeter"));
            scn.PassAllResponses();
            assertAtLocation(toRidge ? scn.GetDSCard("ridge") : scn.GetDSCard("perimeter"), scn.GetDSCard("walker"));
            assertEquals(force - (toRidge ? 0 : 1), scn.GetDSForcePileCount());
        }
    }

    @Test
    public void HothNorthRidgeDarkOtherVehiclesPayToMoveHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("other"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("other"), scn.GetDSCard("ridge"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("ridge"), scn.GetDSCard("other"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
