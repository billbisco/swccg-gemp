package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yjungle", "1_137");
                    put("luke", "1_19");
                    put("op1", "7_39");
                    put("op2", "7_39");
                    put("op3", "7_39");
                }},
                new HashMap<>() {{
                    put("sarkli", "9_102");
                    put("destroyer", "2_155");
                    put("alderaan", "1_281");
                    put("trooper", "1_194");
                }},
                20, 20,
                new StartingSetup() { public HashMap<String, String> Cards() { return new HashMap<>() {{ put("objective", "7_137"); put("ralltiir", "2_65"); put("desert", "7_119"); put("forest", "7_121"); put("swamp", "7_128"); }}; } public void Setup(VirtualTableScenario scn) { scn.LSChooseCard(scn.GetLSCard("desert")); } },
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CaptainSarkliStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sarkli").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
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
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainSarkliAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var ralltiir = scn.GetLSCard("ralltiir");
        var sarkli = scn.GetDSCard("sarkli");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(ralltiir, destroyer);
        assertEquals(6, scn.GetPower(destroyer));
        scn.BoardAsPilot(destroyer, sarkli);
        assertEquals(6 + 2, scn.GetPower(destroyer));
    }

    private float LSForceGeneratedAt(VirtualTableScenario scn, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, scn.LS);
    }

    @Test
    public void CaptainSarkliStopsOpponentGeneratingForceAtOpponentsNonBattlegroundLocationHeControls() {
        var scn = GetScenario();
        //test1: Light Side generates 1 Force there before he comes
        //test2: another Imperial controlling it changes nothing
        //test3: none while Sarkli controls it
        //test4: 1 again when he no longer controls it
        var yjungle = scn.GetLSCard("yjungle");
        var luke = scn.GetLSCard("luke");
        var sarkli = scn.GetDSCard("sarkli");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(yjungle);
        assertEquals(1, LSForceGeneratedAt(scn, yjungle), scn.epsilon); //test1
        scn.MoveCardsToLocation(yjungle, trooper);
        assertEquals(1, LSForceGeneratedAt(scn, yjungle), scn.epsilon); //test2
        scn.MoveCardsToLocation(yjungle, sarkli);
        assertEquals(0, LSForceGeneratedAt(scn, yjungle), scn.epsilon); //test3
        scn.MoveCardsToLocation(yjungle, luke);
        assertEquals(1, LSForceGeneratedAt(scn, yjungle), scn.epsilon); //test4
    }

    @Test
    public void CaptainSarkliDoesNotStopForceGenerationAtBattleground() {
        var scn = GetScenario();
        var desert = scn.GetLSCard("desert");
        var sarkli = scn.GetDSCard("sarkli");

        scn.StartGame();
        scn.MoveCardsToLocation(desert, sarkli);
        assertEquals(1, LSForceGeneratedAt(scn, desert), scn.epsilon);
    }

    @Test
    public void CaptainSarkliDoesNotStopForceGenerationAtYourOwnNonBattlegroundLocation() {
        var scn = GetScenario();
        var sarkli = scn.GetDSCard("sarkli");
        var destroyer = scn.GetDSCard("destroyer");
        var alderaan = scn.GetDSCard("alderaan");

        scn.StartGame();
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, destroyer);
        scn.BoardAsPilot(destroyer, sarkli);
        assertEquals(1, LSForceGeneratedAt(scn, alderaan), scn.epsilon);
    }

    /** Everything Local Uprising needs to flip. */
    private void ControlThreeSitesWithOperatives(VirtualTableScenario scn) {
        var desert = scn.GetLSCard("desert");
        var forest = scn.GetLSCard("forest");
        var swamp = scn.GetLSCard("swamp");
        var op1 = scn.GetLSCard("op1");
        var op2 = scn.GetLSCard("op2");
        var op3 = scn.GetLSCard("op3");
        int i = 1;
        for (var site : new PhysicalCardImpl[]{forest, swamp}) {
            scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Ralltiir", null).getFirst());
        }
        scn.MoveCardsToLocation(desert, op1, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(forest, op2, scn.GetLSFiller(2));
        scn.MoveCardsToLocation(swamp, op3, scn.GetLSFiller(3));
    }

    @Test
    public void CaptainSarkliFlipsLiberationWhenHeOccupiesSubjugatedSystemAndLocalUprisingStaysUp() {
        var scn = GetScenario();
        //test1: the objective is Liberation
        //test2: Sarkli arrives at Ralltiir: it is flipped back to Local Uprising
        //test3: it does not flip again although its own conditions are still met
        var objective = scn.GetLSCard("objective");
        var ralltiir = scn.GetLSCard("ralltiir");
        var sarkli = scn.GetDSCard("sarkli");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        ControlThreeSitesWithOperatives(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(ralltiir, destroyer);
        scn.BoardAsPilot(destroyer, sarkli);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(objective.isFlipped()); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test3
    }

    @Test
    public void CaptainSarkliDoesNothingToLiberationWhenAnotherStarshipOccupiesSubjugatedSystem() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var ralltiir = scn.GetLSCard("ralltiir");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        ControlThreeSitesWithOperatives(scn);
        scn.MoveCardsToLocation(ralltiir, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void CaptainSarkliDoesNothingToLiberationFromASiteOfSubjugatedPlanet() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var desert = scn.GetLSCard("desert");
        var sarkli = scn.GetDSCard("sarkli");

        scn.StartGame();
        ControlThreeSitesWithOperatives(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        scn.MoveCardsToLocation(desert, sarkli);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
    }
}
