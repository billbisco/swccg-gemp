package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_18");
                    put("core", "13_32");
                    put("hallway", "14_51");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                }},
                15, 15,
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
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EnergyWallsDeploysOnGeneratorCoreInYourControlPhaseOnly() {
        var scn = GetScenario();
        //test1: not in the opponent's control phase or your deploy phase
        //test2: not on another Theed Palace site
        var walls = scn.GetLSCard("card");
        var core = scn.GetLSCard("core");
        var hallway = scn.GetLSCard("hallway");

        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLSHand(walls);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardPlayAvailable(walls)); //test1
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(walls)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSDeployCard(walls);
        assertFalse(scn.LSHasCardChoiceAvailable(hallway)); //test2
        scn.LSChooseCard(core);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(core, walls));
    }

    private void WallsOnCore(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveLocationToTable(scn.GetLSCard("core"));
        scn.AttachCardsTo(scn.GetLSCard("core"), scn.GetLSCard("card"));
    }

    @Test
    public void EnergyWallsLetsOneCharacterButNotASecondDeployHereEachTurn() {
        var scn = GetScenario();
        //test1: the first one of the turn may deploy here
        //test2: a second one may not, though it may deploy elsewhere
        //test3: on the next turn the opponent may deploy one here
        var core = scn.GetLSCard("core");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.SkipToLSTurn(Phase.CONTROL);
        WallsOnCore(scn);
        scn.MoveCardsToLSHand(trooper, luke);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(core); //test1
        scn.PassAllResponses();
        assertAtLocation(core, luke);
        scn.DSPass();
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoiceAvailable(site));
        assertFalse(scn.LSHasCardChoiceAvailable(core)); //test2
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        assertTrue(scn.DSHasCardChoiceAvailable(core)); //test3
    }

    @Test
    public void EnergyWallsKeepsCharactersFromMovingToOrFromHere() {
        var scn = GetScenario();
        //test1: from here
        //test2: to here
        var core = scn.GetLSCard("core");
        var hallway = scn.GetLSCard("hallway");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        WallsOnCore(scn);
        scn.MoveCardsToLocation(core, luke);
        scn.MoveCardsToLocation(hallway, han);
        assertTrue(scn.IsAdjacentTo(core, hallway));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(luke)); //test1
        assertFalse(scn.LSMoveAvailable(han)); //test2
    }

    @Test
    public void EnergyWallsIsLostAtEndOfOpponentsTurnAndThenCharactersMoveAgain() {
        var scn = GetScenario();
        //test1: still there through the opponent's turn
        var core = scn.GetLSCard("core");
        var walls = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        WallsOnCore(scn);
        scn.MoveCardsToLocation(core, luke);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.IsAttachedTo(core, walls)); //test1
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, walls);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke));
    }
}
