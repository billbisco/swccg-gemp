package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lars", "10_18");
                    put("farm", "1_132");
                    put("harvest", "7_90");
                    put("luke", "1_19");
                    put("spare", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void OwenLarsAndBeruLarsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lars").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.OWEN);
        }});
    }

    private void LSDeploysLarses(VirtualTableScenario scn, PhysicalCardImpl where, int cost) {
        var lars = scn.GetLSCard("lars");
        var farm = scn.GetLSCard("farm");
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLSHand(lars);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(lars, where);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void OwenLarsAndBeruLarsDeploysFreeToLarsMoistureFarm() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        LSDeploysLarses(scn, farm, 0);
    }

    @Test
    public void OwenLarsAndBeruLarsDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        LSDeploysLarses(scn, site, 3);
    }

    private void LSBattleDestinies(VirtualTableScenario scn, int expected) {
        var site = scn.GetDSStartingLocation();
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PassWeaponsSegmentActions();
        assertEquals(expected, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void OwenLarsAndBeruLarsDrawsOneBattleDestinyIfNotAbleToOtherwise() {
        var scn = GetScenario();
        //test1: ability 3 alone would draw none
        var lars = scn.GetLSCard("lars");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lars, vader);
        LSBattleDestinies(scn, 1); //test1
    }

    @Test
    public void OwenLarsAndBeruLarsDrawsNoExtraBattleDestinyWhenAbleToOtherwise() {
        var scn = GetScenario();
        var lars = scn.GetLSCard("lars");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lars, luke, vader);
        LSBattleDestinies(scn, 1);
    }

    private void LSControlPhaseWithHarvest(VirtualTableScenario scn) {
        var harvest = scn.GetLSCard("harvest");
        var spare = scn.GetLSCard("spare");
        scn.MoveCardsToLSHand(harvest);
        scn.MoveCardsToTopOfLSLostPile(spare);
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    @Test
    public void OwenLarsAndBeruLarsYouMayNotPlayHarvestWhileOpponentHasStormtrooperAtTatooineSite() {
        var scn = GetScenario();
        var lars = scn.GetLSCard("lars");
        var farm = scn.GetLSCard("farm");
        var harvest = scn.GetLSCard("harvest");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lars);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, trooper);
        LSControlPhaseWithHarvest(scn);
        assertFalse(scn.LSCardPlayAvailable(harvest));
    }

    @Test
    public void OwenLarsAndBeruLarsYouMayPlayHarvestWhileOpponentsStormtrooperIsElsewhere() {
        var scn = GetScenario();
        //test1: another Imperial at a Tatooine site does not matter
        var lars = scn.GetLSCard("lars");
        var farm = scn.GetLSCard("farm");
        var harvest = scn.GetLSCard("harvest");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, lars);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, vader); //test1
        scn.MoveCardsToLocation(chasm, trooper);
        LSControlPhaseWithHarvest(scn);
        assertTrue(scn.LSCardPlayAvailable(harvest));
    }

    /** The Larses (power 4) alone lose a battle against Vader and are forfeited. */
    private void LarsesAreLostInBattle(VirtualTableScenario scn) {
        var lars = scn.GetLSCard("lars");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLocation(site, lars, vader);
        scn.SkipToPhase(Phase.BATTLE);
        if (scn.GetCurrentPlayer().equals(scn.LS))
        scn.LSInitiateBattle(site);
        else
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(lars);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, lars);
    }

    @Test
    public void OwenLarsAndBeruLarsLukeIsPowerPlusSixUntilEndOfYourNextTurnWhenLostDuringOpponentsTurn() {
        var scn = GetScenario();
        //test1: still in your next turn
        //test2: over in the opponent's next turn
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LarsesAreLostInBattle(scn);
        assertEquals(9, scn.GetPower(luke));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(9, scn.GetPower(luke)); //test1
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(9, scn.GetPower(luke));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetPower(luke)); //test2
    }

    @Test
    public void OwenLarsAndBeruLarsLukeGainsNothingWhenLostDuringYourTurn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        LarsesAreLostInBattle(scn);
        assertEquals(3, scn.GetPower(luke));
    }
}
