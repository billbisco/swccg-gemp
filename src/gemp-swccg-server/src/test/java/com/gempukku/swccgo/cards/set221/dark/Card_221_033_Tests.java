package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

/** Tatooine: Cantina (V) */
public class Card_221_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("eisley", "1_131"); // Tatooine: Jawa Camp
                }},
                new HashMap<>() {{
                    put("card", "221_33"); // Tatooine: Cantina
                    put("djas", "1_171"); // Djas Puhr
                    put("wuher", "223_2"); // Wuher
                    put("sisters", "1_195"); // Tonnika Sisters
                    put("printedWuher", "1_198"); // Wuher
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineCantinaVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Cantina", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TatooineCantinaVDeploysNamedAlienHereFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("djas"), scn.GetDSCard("wuher"), scn.GetDSCard("sisters"), scn.GetDSCard("printedWuher"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy card here");
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("djas"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("djas"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Deploy card here"));
    }

    @Test
    public void TatooineCantinaVKeepsLightSideFromMovingHereInControlPhaseUnlessObiWanHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().mayNotMoveFromLocationToLocationUsingLandspeed(scn.gameState(), scn.GetLSCard("luke"), scn.GetDSStartingLocation(), scn.GetDSCard("card"), false));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("obiwan"));
        assertFalse(scn.game().getModifiersQuerying().mayNotMoveFromLocationToLocationUsingLandspeed(scn.gameState(), scn.GetLSCard("luke"), scn.GetDSStartingLocation(), scn.GetDSCard("card"), false));
    }
}
