package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Mara Jade */
public class Card_217_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_40"); // Mara Jade
                    put("luke", "1_19"); // Luke Skywalker
                    put("karrde", "10_24"); // Talon Karrde
                    put("saber", "3_71"); // Anakin's Lightsaber
                    put("falcon", "1_143"); // Millennium Falcon
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289"); // Tatooine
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
    public void MaraJadeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mara Jade", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_17);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SMUGGLER);
        }});
        assertTrue(card.hasPersona(Persona.MARA_JADE));
    }

    @Test
    public void MaraJadeIsPowerPlusOneAndMovesForFreeWhileLukeOnTable() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var mosEisley = scn.GetLSCard("mosEisley");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(4, scn.GetPower(card));
        assertEquals(4, Immunity(scn, card), scn.epsilon);
        scn.MoveCardsToLocation(lsSite, luke);
        assertEquals(4 + 1, scn.GetPower(card));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(card, mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, card);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void MaraJadeIsPowerPlusOneWhileTalonKarrdeOnTableButPaysToMoveWithoutEither() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var karrde = scn.GetLSCard("karrde");
        var mosEisley = scn.GetLSCard("mosEisley");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, card);
        scn.MoveCardsToLocation(lsSite, karrde);
        assertEquals(4 + 1, scn.GetPower(card));
        scn.MoveOutOfPlay(karrde);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(card, mosEisley);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void MaraJadeAddsTwoToPowerOfStarshipShePilots() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 2, scn.GetPower(falcon));
    }

    @Test
    public void MaraJadeCarriesAnakinsLightsaber() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var saber = scn.GetLSCard("saber");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.MoveCardsToLSHand(saber);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(saber);
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(card, saber));
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl character) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), character);
    }
}
