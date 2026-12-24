package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
                    put("rhymer", "9_115");
                    put("scimitar1", "9_166");
                    put("scimitar2", "9_167");
                    put("system", "1_289");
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
    public void MajorRhymerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rhymer").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.SCIMITAR_SQUADRON);
        }});
    }

    private void CheckDeployCost(VirtualTableScenario scn, PhysicalCardImpl starship, int cost) {
        var rhymer = scn.GetDSCard("rhymer");
        var scimitar1 = scn.GetDSCard("scimitar1");
        var scimitar2 = scn.GetDSCard("scimitar2");
        var system = scn.GetDSCard("system");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scimitar1, scimitar2);
        scn.MoveCardsToDSHand(rhymer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rhymer);
        scn.DSChooseCard(starship);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(starship, rhymer));
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void MajorRhymerDeploysFreeAboardScimitar1() {
        var scn = GetScenario();
        var scimitar1 = scn.GetDSCard("scimitar1");

        scn.StartGame();
        CheckDeployCost(scn, scimitar1, 0);
    }

    @Test
    public void MajorRhymerDeploysForTwoForceAboardOtherStarship() {
        var scn = GetScenario();
        var scimitar2 = scn.GetDSCard("scimitar2");

        scn.StartGame();
        CheckDeployCost(scn, scimitar2, 2);
    }

    @Test
    public void MajorRhymerAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var rhymer = scn.GetDSCard("rhymer");
        var scimitar2 = scn.GetDSCard("scimitar2");
        var system = scn.GetDSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scimitar2);
        scn.BoardAsPilot(scimitar2, rhymer);
        assertEquals(1 + 2, scn.GetPower(scimitar2));
    }

    /** Rhymer pilots Scimitar 1 at Marketplace, Luke is there and a Rebel trooper at Dune Sea. */
    private void BomberAtMarketplace(VirtualTableScenario scn, boolean bombingRun) {
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var dune = scn.GetLSCard("dune");
        var rhymer = scn.GetDSCard("rhymer");
        var scimitar1 = scn.GetDSCard("scimitar1");
        var system = scn.GetDSCard("system");
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(dune);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scimitar1, luke);
        scn.MoveCardsToLocation(dune, trooper);
        scn.BoardAsPilot(scimitar1, rhymer);
        scimitar1.setMakingBombingRun(bombingRun);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
    }

    @Test
    public void MajorRhymerStopsOpponentsCharactersAtSameSiteFromUsingLandspeedDuringBombingRun() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        BomberAtMarketplace(scn, true);
        assertTrue(scn.LSMoveAvailable(trooper));
        assertFalse(scn.LSMoveAvailable(luke));
    }

    @Test
    public void MajorRhymerDoesNotStopLandspeedWithoutBombingRun() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        BomberAtMarketplace(scn, false);
        assertTrue(scn.LSMoveAvailable(luke));
    }
}
