package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cliegg Lars */
public class Card_217_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_32"); // Cliegg Lars
                    put("shmi", "11_12"); // Shmi Skywalker
                    put("vaporator", "1_41"); // Vaporator
                    put("owen", "1_22"); // Owen Lars
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ClieggLarsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cliegg Lars", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ClieggLarsKeepsVaderFromFiringWeaponsWhilePresentWithShmi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("shmi"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Fire"));
    }

    @Test
    public void ClieggLarsLetsVaderFireWithoutShmi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Fire"));
    }

    @Test
    public void ClieggLarsAddsOneToForceDrainWithShmiOrVaporator() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("vaporator"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS), VirtualTableScenario.epsilon);
    }

    @Test
    public void ClieggLarsDeploysOwenHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("owen"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy Owen or a device here");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("owen"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("owen"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
