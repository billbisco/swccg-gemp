package com.gempukku.swccgo.cards.set4.dark;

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

public class Card_4_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("chief", "4_94");
                    put("destroyer", "1_302");
                    put("walker", "3_157");
                    put("tatooine", "1_289");
                    put("yavin", "1_296");
                    put("eisley", "1_295");
                }},
                20,
                20,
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
    public void CommChiefStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("chief").getBlueprint();

        assertEquals("Comm Chief", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int HyperspeedMoveCost(boolean withChief) {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), destroyer);
        if (withChief) {
            scn.BoardAsPilot(destroyer, scn.GetDSCard("chief"));
        }
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(destroyer, scn.GetDSCard("yavin"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("yavin"), destroyer);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CommChiefStarshipPilotedMovesForFree() {
        assertEquals(1, HyperspeedMoveCost(false));
        assertEquals(0, HyperspeedMoveCost(true));
    }

    @Test
    public void CommChiefAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var chief = scn.GetDSCard("chief");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        assertEquals(8, scn.GetPower(destroyer));
        scn.BoardAsPilot(destroyer, chief);
        assertEquals(10, scn.GetPower(destroyer));
    }

    @Test
    public void CommChiefVehiclePilotedMovesForFree() {
        var scn = GetScenario();
        var chief = scn.GetDSCard("chief");
        var walker = scn.GetDSCard("walker");
        var eisley = scn.GetDSCard("eisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(dsSite, walker);
        scn.BoardAsPilot(walker, chief);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(walker, eisley);
        scn.PassAllResponses();
        assertAtLocation(eisley, walker);
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
