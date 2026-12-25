package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tatooine: Lars' Moisture Farm */
public class Card_205_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "205_6"); // Lars Moisture Farm
                    put("owen", "1_22"); // Owen Lars
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("bast", "1_165"); // Chief Bast
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineLarsMoistureFarmStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Lars' Moisture Farm", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FARM);
        }});
    }

    private int GetForceUsedToMove(String character, boolean toFarm) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("card"), scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(toFarm ? scn.GetDSStartingLocation() : scn.GetLSCard("card"), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(character), toFarm ? scn.GetLSCard("card") : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(toFarm ? scn.GetLSCard("card") : scn.GetDSStartingLocation(), scn.GetLSCard(character));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void TatooineLarsMoistureFarmOwenMovesToOrFromHereForFreeUsingLandspeed() {
        assertEquals(0, GetForceUsedToMove("owen", true));
        assertEquals(0, GetForceUsedToMove("owen", false));
        assertEquals(1, GetForceUsedToMove("luke", true));
    }

    @Test
    public void TatooineLarsMoistureFarmDarkSideForceDrainIsMinusOneUnlessVaderOrTrooperHereAndPlusOneIfBothHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("bast"));
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(2 - 1, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), VirtualTableScenario.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        assertEquals(2, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), VirtualTableScenario.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        assertEquals(2 + 1, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), VirtualTableScenario.DS), scn.epsilon);
    }
}
