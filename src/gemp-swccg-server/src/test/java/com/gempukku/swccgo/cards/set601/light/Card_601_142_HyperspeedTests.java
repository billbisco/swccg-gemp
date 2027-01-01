package com.gempukku.swccgo.cards.set601.light;

import java.util.ArrayList;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_601_142_HyperspeedTests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "601_142");
                    put("han", "1_11");
                    put("tatooine", "1_127");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario falconAtTatooine() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        return scn;
    }

    /** Moves the Falcon toward Kessel with the given card as the hyperspeed destiny. */
    private VirtualTableScenario hyperspeedToKessel(int destiny) {
        var scn = falconAtTatooine();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.LSMoveCard(scn.GetLSCard("falcon"), scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MillenniumFalconVHyperspeedIsZeroThisTurnWhenDestinyIsTwo() {
        var scn = hyperspeedToKessel(2);
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("falcon")));
        scn.SkipToDSTurn();
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void MillenniumFalconVMovesUsingHyperspeedWhenDestinyIsThree() {
        var scn = hyperspeedToKessel(3);
        assertAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void MillenniumFalconVHyperspeedIsZeroThisTurnWhenDestinyDrawFails() {
        var scn = falconAtTatooine();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.LSMoveCard(scn.GetLSCard("falcon"), scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void MillenniumFalconVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("falcon").getBlueprint();

        assertEquals("Millennium Falcon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
}
