package com.gempukku.swccgo.cards.set101.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Luke */
public class Card_101_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "101_2");
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("c3po", "1_5"); // C-3PO (See-Threepio)
                    put("cantina", "1_128"); // Cantina
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
                    put("storm2", "1_194"); // Stormtrooper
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
    public void LukePremiereIntroTwoPlayerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();
        
        assertEquals("Luke", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKE);
        }});
    }

    @Test
    public void LukePremiereIntroTwoPlayerMustDeployOnTatooine() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        assertTrue(scn.LSHasCardChoiceAvailable(dstart));
        assertTrue(scn.LSHasCardChoiceNotAvailable(lstart));
    }

    private boolean MayDeploy(String... darkCharacters) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(luke);
        for (String character : darkCharacters) {
            scn.MoveCardsToLocation(lstart, scn.GetDSCard(character));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.LSDeployAvailable(luke);
    }

    @Test
    public void LukePremiereIntroTwoPlayerMayNotDeployIfTwoOrMoreOfOpponentsUniqueCharactersOnTable() {
        var scn = GetScenario();
        //test1: one unique, two non-unique
        //test2: two unique
        assertTrue(MayDeploy("vader", "storm", "storm2")); //test1
        assertFalse(MayDeploy("vader", "motti")); //test2
    }

    @Test
    public void LukePremiereIntroTwoPlayerYourWarriorsAtSameOrAdjacentSitesAreForfeitPlusOne() {
        var scn = GetScenario();
        //test1: same site
        //test2: adjacent site
        //test3: not a non-warrior, not opponent's warrior, not a warrior two sites away
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var c3po = scn.GetLSCard("c3po");
        var cantina = scn.GetLSCard("cantina");
        var storm = scn.GetDSCard("storm");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        assertTrue(scn.IsAdjacentTo(cantina, dstart));
        int droid = scn.GetForfeit(c3po);
        scn.MoveCardsToLocation(dstart, luke, trooper, c3po, storm);
        scn.MoveCardsToLocation(cantina, trooper2);
        assertEquals(2 + 1, scn.GetForfeit(trooper)); //test1
        assertEquals(2 + 1, scn.GetForfeit(trooper2)); //test2
        assertEquals(droid, scn.GetForfeit(c3po)); //test3
        assertEquals(2, scn.GetForfeit(storm));
        scn.MoveCardsToLocation(lstart, trooper2);
        assertEquals(2, scn.GetForfeit(trooper2));
    }
}
