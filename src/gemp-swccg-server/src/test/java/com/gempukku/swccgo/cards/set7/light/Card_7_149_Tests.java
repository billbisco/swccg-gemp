package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spiral", "7_149");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SpiralStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("spiral").getBlueprint();

        assertEquals("Spiral", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
        assertEquals(1, card.getVehicleCapacity());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void SpiralPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var spiral = scn.GetLSCard("spiral");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), spiral);
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
        assertEquals(5, scn.GetPower(spiral));
    }

    @Test
    public void SpiralDeploysAsReactForThreeLess() {
        var scn = GetScenario();
        var spiral = scn.GetLSCard("spiral");
        var xwing = scn.GetLSCard("xwing");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer, xwing);
        scn.MoveCardsToLSHand(spiral);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(2);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPlayCard(spiral);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), spiral);
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(spiral));
    }
}
