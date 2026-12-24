package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("mace", "12_14");
                }},
                new HashMap<>() {{
                    put("stap", "14_123");
                    put("droid", "14_74");
                    put("droid2", "14_74");
                    put("pilot", "1_180");
                    put("trooper1", "1_194");
                    put("mosespa", "11_93");
                    put("officer", "8_91");
                    put("officer2", "8_91");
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
    public void SingleTrooperAerialPlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stap").getBlueprint();

        assertEquals("Single Trooper Aerial Platform", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.STAP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void SingleTrooperAerialPlatformMayAddOnlyOnePilot() {
        var scn = GetScenario();
        var stap = scn.GetDSCard("stap");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stap);
        scn.MoveCardsToDSHand(droid, droid2);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(droid);
        assertTrue(scn.DSHasCardChoiceAvailable(stap));
        scn.DSChooseCard(stap);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(stap, droid));
        scn.LSPass();
        scn.DSDeployCard(droid2);
        assertFalse(scn.DSHasCardChoiceAvailable(stap));
    }

    @Test
    public void SingleTrooperAerialPlatformMayMoveAsReact() {
        var scn = GetScenario();
        //test1: the STAP and its pilot move from Mos Espa to the battle at Marketplace
        var luke = scn.GetLSCard("luke");
        var stap = scn.GetDSCard("stap");
        var droid = scn.GetDSCard("droid");
        var trooper1 = scn.GetDSCard("trooper1");
        var mosespa = scn.GetDSCard("mosespa");

        scn.StartGame();
        scn.MoveLocationToTable(mosespa);
        scn.MoveCardsToLocation(mosespa, stap);
        scn.BoardAsPilot(stap, droid);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper1, luke);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(stap, "react");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), stap); //test1
        assertTrue(scn.IsParticipatingInBattle(stap));
    }

    @Test
    public void SingleTrooperAerialPlatformVehicleAndPilotAreImmuneToAttritionLessThanFourWhenPilotedByBattleDroid() {
        var scn = GetScenario();
        var stap = scn.GetDSCard("stap");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stap);
        scn.BoardAsPilot(stap, droid);
        assertEquals(4, ImmuneToAttritionLessThan(scn, stap), scn.epsilon);
        assertEquals(4, ImmuneToAttritionLessThan(scn, droid), scn.epsilon);
    }

    @Test
    public void SingleTrooperAerialPlatformIsNotImmuneToAttritionWhenPilotedByAnotherCharacter() {
        var scn = GetScenario();
        var stap = scn.GetDSCard("stap");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stap);
        scn.BoardAsPilot(stap, pilot);
        assertEquals(0, ImmuneToAttritionLessThan(scn, stap), scn.epsilon);
        assertEquals(0, ImmuneToAttritionLessThan(scn, pilot), scn.epsilon);
    }

    @Test
    public void SingleTrooperAerialPlatformPilotsPowerIsZero() {
        var scn = GetScenario();
        //test1: AT-ST Pilot, power 1, piloting
        //test2: at the same site but not aboard
        var stap = scn.GetDSCard("stap");
        var officer = scn.GetDSCard("officer");
        var officer2 = scn.GetDSCard("officer2");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stap, officer2);
        scn.BoardAsPilot(stap, officer);
        assertEquals(0, scn.GetPower(officer)); //test1
        assertEquals(1, scn.GetPower(officer2)); //test2
    }

    /** The piloted STAP is forfeited to battle damage. */
    private void ForfeitStap(VirtualTableScenario scn) {
        var stap = scn.GetDSCard("stap");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, stap, scn.GetLSCard("luke"), scn.GetLSCard("mace"));
        scn.BoardAsPilot(stap, scn.GetDSCard("droid"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment();
        scn.DSChooseCard(stap);
    }

    @Test
    public void SingleTrooperAerialPlatformLetsCharacterAboardJumpOffIfLost() {
        var scn = GetScenario();
        var stap = scn.GetDSCard("stap");
        var droid = scn.GetDSCard("droid");

        ForfeitStap(scn);
        scn.DSChooseAction("Jump off");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), droid);
        assertTrue(scn.GetDSLostPile().contains(stap));
    }

    @Test
    public void SingleTrooperAerialPlatformCharacterAboardMayDeclineToJumpOff() {
        var scn = GetScenario();
        var stap = scn.GetDSCard("stap");
        var droid = scn.GetDSCard("droid");

        ForfeitStap(scn);
        assertTrue(scn.DSActionAvailable("Jump off"));
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSChooseCard(stap);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(stap));
        assertTrue(scn.GetDSLostPile().contains(droid));
    }
}
