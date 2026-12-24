package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_3_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tigran", "3_22");
                    put("luke", "1_19");
                    put("jungle", "1_137");
                    put("warroom", "1_139");
                    put("dune", "1_130");
                    put("command", "3_57");
                    put("corridor", "3_58");
                    put("defensive", "3_56");
                    put("trench", "3_63");
                }},
                new HashMap<>() {{
                    put("chevin", "6_99");
                    put("mouse", "1_188");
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
    public void TigranJamiroStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tigran").getBlueprint();

        assertEquals("Tigran Jamiro", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.TIGRAN);
        }});
    }

    @Test
    public void TigranJamiroDeploysOnlyOnYavin4OrHoth() {
        var scn = GetScenario();
        //test1: Yavin 4 and Hoth
        //test2: not Tatooine or Bespin
        var tigran = scn.GetLSCard("tigran");
        var jungle = scn.GetLSCard("jungle");
        var command = scn.GetLSCard("command");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(command);
        scn.MoveCardsToLSHand(tigran);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(tigran);
        assertTrue(scn.LSHasCardChoicesAvailable(jungle, command)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(lsLocation)); //test2
        assertFalse(scn.LSHasCardChoiceAvailable(dsLocation));
    }

    @Test
    public void TigranJamiroMayMoveElsewhere() {
        var scn = GetScenario();
        var tigran = scn.GetLSCard("tigran");
        var dune = scn.GetLSCard("dune");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, tigran);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(tigran));
    }

    @Test
    public void TigranJamiroOpponentsAliensAndImperialsMayNotMoveFromSameSiteToEchoSite() {
        var scn = GetScenario();
        //test1: an Imperial and an alien may not, a droid may
        var tigran = scn.GetLSCard("tigran");
        var command = scn.GetLSCard("command");
        var corridor = scn.GetLSCard("corridor");
        var chevin = scn.GetDSCard("chevin");
        var mouse = scn.GetDSCard("mouse");

        scn.StartGame();
        scn.MoveLocationToTable(command);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, tigran, scn.GetDSFiller(1), chevin, mouse);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSFiller(1))); //test1
        assertFalse(scn.DSMoveAvailable(chevin));
        assertTrue(scn.DSMoveAvailable(mouse));
    }

    @Test
    public void TigranJamiroOpponentsImperialMayMoveToEchoSiteWhenTigranIsNotThere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var command = scn.GetLSCard("command");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(command);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetDSFiller(1), luke);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(scn.GetDSFiller(1)));
    }

    @Test
    public void TigranJamiroOpponentsImperialMayMoveFromSameSiteToSiteThatIsNotEcho() {
        var scn = GetScenario();
        var tigran = scn.GetLSCard("tigran");
        var defensive = scn.GetLSCard("defensive");
        var trench = scn.GetLSCard("trench");

        scn.StartGame();
        scn.MoveLocationToTable(defensive);
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(trench, scn.GetDSFiller(1), tigran);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(scn.GetDSFiller(1)));
    }

    @Test
    public void TigranJamiroOpponentsImperialMayNotMoveFromSameSiteToInteriorYavin4Site() {
        var scn = GetScenario();
        var tigran = scn.GetLSCard("tigran");
        var jungle = scn.GetLSCard("jungle");
        var warroom = scn.GetLSCard("warroom");
        var mouse = scn.GetDSCard("mouse");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(jungle, scn.GetDSFiller(1), mouse, tigran);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSFiller(1)));
        assertTrue(scn.DSMoveAvailable(mouse));
    }

    @Test
    public void TigranJamiroYourRebelsMayMoveToEchoSite() {
        var scn = GetScenario();
        var tigran = scn.GetLSCard("tigran");
        var luke = scn.GetLSCard("luke");
        var command = scn.GetLSCard("command");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(command);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, tigran, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke));
    }
}
