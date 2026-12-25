package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ubrikkian 9000 Z001 */
public class Card_1_310_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_310"); // Ubrikkian 9000 Z001
                    put("pilot", "1_180"); // Imperial Pilot
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("camp", "1_292"); // Jawa Camp
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Ubrikkian9000Z001StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ubrikkian 9000 Z001", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(6, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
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
        assertEquals(1, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
    }

    private VirtualTableScenario GetBattleAtAdjacentSite(boolean driven) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("card"));
        if (driven)
            scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("pilot"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void Ubrikkian9000Z001MayMoveAsReactWithDriver() {
        var scn = GetBattleAtAdjacentSite(true);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
    }

    @Test
    public void Ubrikkian9000Z001MayNotMoveAsReactWithoutDriver() {
        var scn = GetBattleAtAdjacentSite(false);
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("react"));
    }
}
