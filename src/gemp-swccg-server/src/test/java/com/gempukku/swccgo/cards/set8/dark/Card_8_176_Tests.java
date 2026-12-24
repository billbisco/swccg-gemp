package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_176_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("scout5", "8_176");
                    put("scout", "8_171");
                    put("walker", "3_157");
                    put("blizzard2", "3_155");
                    put("pilot", "1_180");
                    put("pilot2", "1_172");
                    put("forest", "8_161");
                    put("dense", "8_162");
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
    public void TempestScout5StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scout5").getBlueprint();

        assertEquals("Tempest Scout 5", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AT_ST);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void TempestScout5HasPermanentPilotWithAbilityOfOneAndRoomForOnePilotOrPassenger() {
        var scn = GetScenario();
        //test1: ability 1
        //test2: room for one more, not two
        var scout5 = scn.GetDSCard("scout5");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scout5);
        assertEquals(1, scn.GetDSAbilityAtLocation(dsLocation)); //test1
        scn.MoveCardsToDSHand(pilot, pilot2);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot);
        assertTrue(scn.DSHasCardChoiceAvailable(scout5)); //test2
        scn.DSChooseCard(scout5);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(pilot2);
        assertFalse(scn.DSHasCardChoiceAvailable(scout5));
    }

    @Test
    public void TempestScout5MayMoveAsReact() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var scout5 = scn.GetDSCard("scout5");
        var scout = scn.GetDSCard("scout");
        var forest = scn.GetDSCard("forest");
        var dense = scn.GetDSCard("dense");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(dense);
        scn.MoveCardsToLocation(forest, scout5);
        scn.MoveCardsToLocation(dense, scout, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(dense, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scout5);
        scn.DSChooseCard(dense);
        scn.PassAllResponses();
        assertAtLocation(dense, scout5);
        assertTrue(scn.IsParticipatingInBattle(scout5));
    }

    @Test
    public void TempestScout5AddsOneToTotalPowerForEachOfYourOtherPilotedCombatVehiclesPresent() {
        var scn = GetScenario();
        //two others piloted; an unpiloted AT-AT and opponent's vehicle do not count
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var scout5 = scn.GetDSCard("scout5");
        var scout = scn.GetDSCard("scout");
        var walker = scn.GetDSCard("walker");
        var blizzard2 = scn.GetDSCard("blizzard2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scout5, scout, blizzard2, walker, luke, speeder);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        assertEquals(scn.GetPower(scout5) + scn.GetPower(scout) + scn.GetPower(blizzard2) + 2, scn.GetDSTotalPower());
    }

    @Test
    public void TempestScout5DoesNotAddToTotalPowerAlone() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var scout5 = scn.GetDSCard("scout5");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scout5, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        assertEquals(3, scn.GetDSTotalPower());
    }
}
