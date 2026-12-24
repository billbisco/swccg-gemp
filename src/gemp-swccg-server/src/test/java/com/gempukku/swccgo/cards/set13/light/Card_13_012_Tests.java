package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Darth Maul's Demise */
public class Card_13_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("darthMaulsDemise", "13_12");
                    put("mace", "12_13"); // Mace Windu
                    put("luke", "1_19"); // Luke Skywalker
                    put("oldben", "108_4"); // Obi-Wan With Lightsaber
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("hallway", "14_51"); // Theed Palace Hallway
                    put("a", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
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
    public void DarthMaulsDemiseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("darthMaulsDemise").getBlueprint();
        
        assertEquals("Darth Maul's Demise", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** At Last We Will Have Revenge is on table and the Dark Jedi loses lightsaber combat against the Jedi; Light Side holds the Interrupt and has the destiny on Reserve Deck. */
    private void DarkJediLoses(VirtualTableScenario scn, PhysicalCardImpl dark, PhysicalCardImpl jedi, int destiny) {
        var darthMaulsDemise = scn.GetLSCard("darthMaulsDemise");
        var hallway = scn.GetLSCard("hallway");
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, jedi, dark);
        scn.MoveCardsToLSHand(darthMaulsDemise);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(dark);
        scn.DSChooseCard(jedi);
    }

    @Test
    public void DarthMaulsDemisePlacesDefeatedMaulOutOfPlayIfDestinyIsMoreThanSixAndMayTakeACardFromLostPile() {
        var scn = GetScenario();
        //test1: 7 > 6
        //test2: any one card
        var darthMaulsDemise = scn.GetLSCard("darthMaulsDemise");
        var mace = scn.GetLSCard("mace");
        var luke = scn.GetLSCard("luke");
        var a = scn.GetLSCard("a");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveCardsToTopOfLSLostPile(a, luke);
        DarkJediLoses(scn, maul, mace, 7);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(darthMaulsDemise)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(darthMaulsDemise);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, maul); //test1
        scn.LSExpectDecision("Take any card into hand from Lost Pile?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(a, luke)); //test2
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke);
        assertInZone(Zone.USED_PILE, darthMaulsDemise);
    }

    @Test
    public void DarthMaulsDemiseDoesNothingIfDestinyIsSix() {
        var scn = GetScenario();
        var darthMaulsDemise = scn.GetLSCard("darthMaulsDemise");
        var mace = scn.GetLSCard("mace");
        var hallway = scn.GetLSCard("hallway");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        DarkJediLoses(scn, maul, mace, 6);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(darthMaulsDemise)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(darthMaulsDemise);
        scn.PassAllResponses();
        assertAtLocation(hallway, maul);
        assertInZone(Zone.USED_PILE, darthMaulsDemise);
    }

    @Test
    public void DarthMaulsDemiseAddsTwoIfQuiGonIsOutOfPlayAndLostPileMayBeLeftAlone() {
        var scn = GetScenario();
        //test1: 5 + 2 > 6
        var darthMaulsDemise = scn.GetLSCard("darthMaulsDemise");
        var mace = scn.GetLSCard("mace");
        var quigon = scn.GetLSCard("quigon");
        var a = scn.GetLSCard("a");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveOutOfPlay(quigon);
        scn.MoveCardsToTopOfLSLostPile(a);
        DarkJediLoses(scn, maul, mace, 5);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(darthMaulsDemise)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(darthMaulsDemise);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, maul); //test1
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, a);
    }

    @Test
    public void DarthMaulsDemiseMayNotBePlayedWhenAnotherDarkJediIsDefeated() {
        var scn = GetScenario();
        var darthMaulsDemise = scn.GetLSCard("darthMaulsDemise");
        var mace = scn.GetLSCard("mace");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        DarkJediLoses(scn, vader, mace, 7);
        while (!(scn.DSDecisionAvailable("Choose Force to lose"))) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(darthMaulsDemise));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(darthMaulsDemise);
    }

    @Test
    public void DarthMaulsDemiseMayNotBePlayedWhenAJediWithoutEpisodeOneIconDefeatsMaul() {
        var scn = GetScenario();
        var darthMaulsDemise = scn.GetLSCard("darthMaulsDemise");
        var oldben = scn.GetLSCard("oldben");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        DarkJediLoses(scn, maul, oldben, 7);
        while (!(scn.DSDecisionAvailable("Choose Force to lose"))) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(darthMaulsDemise));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(darthMaulsDemise);
    }
}
