package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_152_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("accuser", "9_152");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AccuserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("accuser").getBlueprint();

        assertEquals("Accuser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.IMPERIAL_CLASS_STAR_DESTROYER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
    }

    @Test
    public void AccuserHasPermanentPilotWithAbilityOfOne() {
        var scn = GetScenario();
        var accuser = scn.GetDSCard("accuser");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, accuser);
        assertEquals(1, scn.GetDSAbilityAtLocation(dsLocation));
    }

    @Test
    public void AccuserMayDeployAsReactForThreeLess() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var accuser = scn.GetDSCard("accuser");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(accuser);
        scn.MoveCardsToLocation(dsLocation, tie, corvette);
        scn.EnsureDSForcePile(10);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(accuser, "react");
        scn.DSChooseCard(dsLocation);
        scn.PassAllResponses();
        assertAtLocation(dsLocation, accuser);
        assertEquals(force - 5, scn.GetDSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(accuser));
    }

    @Test
    public void AccuserCostsEightWhenNotReacting() {
        var scn = GetScenario();
        var accuser = scn.GetDSCard("accuser");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(accuser);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(accuser);
        scn.DSChooseCard(dsLocation);
        scn.PassAllResponses();
        assertAtLocation(dsLocation, accuser);
        assertEquals(force - 8, scn.GetDSForcePileCount());
    }
}
