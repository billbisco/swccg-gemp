package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "1_151");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("walker", "1_194");
                    put("mosEisley", "1_295");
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
    public void SoroSuubV35LandspeederStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("speeder").getBlueprint();

        assertEquals("SoroSuub V-35 Landspeeder", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(3, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.LANDSPEEDER);
        }});
    }

    private int GetMoveCost(String driver) {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
        scn.BoardAsPilot(speeder, scn.GetLSCard(driver));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(speeder, scn.GetDSCard("mosEisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mosEisley"), speeder);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SoroSuubV35LandspeederMovesFreeOnlyWithALarsOrLukeAboard() {
        assertEquals(1, GetMoveCost("trooper"));
        assertEquals(0, GetMoveCost("luke"));
    }

    @Test
    public void SoroSuubV35LandspeederMovesAsReactToOpponentsForceDrain() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var trooper = scn.GetLSCard("trooper");
        var walker = scn.GetDSCard("walker");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, speeder);
        scn.BoardAsPilot(speeder, trooper);
        scn.MoveCardsToLocation(dsSite, walker);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.LSUseCardAction(speeder, "react");
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, speeder);
    }
}
