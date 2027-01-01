package com.gempukku.swccgo.cards.set11.light;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: City Outskirts */
public class Card_11_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_42"); // Tatooine: City Outskirts
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CityOutskirtsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: City Outskirts", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.TATOOINE);
        }});
        assertEquals(List.of(1, 2), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CityOutskirtsDeploysJediHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Jedi");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("obiwan"));
        assertEquals(force - 5, scn.GetLSForcePileCount());
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToNextTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    private int GetForceUsedToMove(String mover, boolean toOutskirts) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("card"), scn.GetDSStartingLocation()));
        var to = toOutskirts ? scn.GetLSCard("card") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(toOutskirts ? scn.GetDSStartingLocation() : scn.GetLSCard("card"), scn.GetDSCard(mover));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(mover), to);
        scn.PassAllResponses();
        assertAtLocation(to, scn.GetDSCard(mover));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CityOutskirtsLetsMaulMoveHereForFree() {
        assertEquals(0, GetForceUsedToMove("maul", true));
        assertEquals(1, GetForceUsedToMove("vader", true));
        assertEquals(1, GetForceUsedToMove("maul", false));
    }
}
