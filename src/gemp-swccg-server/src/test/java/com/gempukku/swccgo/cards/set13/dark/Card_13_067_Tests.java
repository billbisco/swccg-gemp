package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("core", "13_32");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
                    put("walls", "13_67");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("tarkin", "1_179");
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
    public void EnergyWallsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("walls").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EnergyWallsDeploysOnGeneratorCoreInYourControlPhaseOnly() {
        var scn = GetScenario();
        var core = scn.GetLSCard("core");
        var hallway = scn.GetLSCard("hallway");
        var walls = scn.GetDSCard("walls");

        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToDSHand(walls);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSDeployCard(walls);
        assertFalse(scn.DSHasCardChoiceAvailable(hallway));
        scn.DSChooseCard(core);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(core, walls));
    }

    @Test
    public void EnergyWallsCannotDeployInYourDeployPhaseOrOpponentsControlPhase() {
        var scn = GetScenario();
        var core = scn.GetLSCard("core");
        var walls = scn.GetDSCard("walls");

        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveCardsToDSHand(walls);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(walls));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardPlayAvailable(walls));
    }

    private void WallsOnCore(VirtualTableScenario scn) {
        var core = scn.GetLSCard("core");
        var hallway = scn.GetLSCard("hallway");
        var walls = scn.GetDSCard("walls");
        scn.MoveLocationToTable(hallway);
        scn.MoveLocationToTable(core);
        scn.AttachCardsTo(core, walls);
    }

    @Test
    public void EnergyWallsAllowsOnlyOneCharacterToDeployHereEachTurn() {
        var scn = GetScenario();
        //test1: after the first one neither player may deploy a character here, but may elsewhere
        //test2: next turn one more
        var core = scn.GetLSCard("core");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        WallsOnCore(scn);
        scn.MoveCardsToLocation(site, tarkin);
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToDSHand(vader, stormtrooper);
        scn.MoveCardsToLSHand(trooper);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(vader, core);
        scn.LSPass();
        scn.DSDeployCard(stormtrooper);
        assertTrue(scn.DSHasCardChoiceAvailable(site));
        assertFalse(scn.DSHasCardChoiceAvailable(core)); //test1
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(core); //test2
        scn.PassAllResponses();
        assertAtLocation(core, trooper);
    }

    @Test
    public void EnergyWallsKeepsCharactersFromMovingToOrFromHere() {
        var scn = GetScenario();
        //test1: from here, to here
        //test2: elsewhere they still move
        var core = scn.GetLSCard("core");
        var hallway = scn.GetLSCard("hallway");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        WallsOnCore(scn);
        scn.MoveCardsToLocation(core, vader);
        scn.MoveCardsToLocation(hallway, tarkin);
        assertTrue(scn.IsAdjacentTo(core, hallway));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(vader)); //test1
        assertFalse(scn.DSMoveAvailable(tarkin));
    }

    @Test
    public void EnergyWallsIsLostAtEndOfOpponentsTurn() {
        var scn = GetScenario();
        //test1: still there at the end of your turn
        var core = scn.GetLSCard("core");
        var walls = scn.GetDSCard("walls");

        scn.StartGame();
        WallsOnCore(scn);
        scn.SkipToLSTurn();
        assertTrue(scn.IsAttachedTo(core, walls)); //test1
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, walls);
    }

    @Test
    public void EnergyWallsLetsCharactersMoveAgainOnceLost() {
        var scn = GetScenario();
        var core = scn.GetLSCard("core");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        WallsOnCore(scn);
        scn.MoveCardsToLocation(core, vader);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(vader));
    }
}
