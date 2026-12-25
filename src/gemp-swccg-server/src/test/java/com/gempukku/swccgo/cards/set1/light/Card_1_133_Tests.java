package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Mos Eisley */
public class Card_1_133_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_133"); // Tatooine: Mos Eisley
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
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
    public void TatooineMosEisleyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Mos Eisley", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TatooineMosEisleyLightSideMovesForFreeBetweenHereAndCantinaDuringOwnControlPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(card, luke);
        scn.MoveCardsToLocation(cantina, han);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Move from here to Cantina");
        scn.LSChooseCard(card);
        scn.LSChooseCard(cantina);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(cantina, luke);
        scn.DSPass();
        scn.LSUseCardAction(card, "Move from Cantina to here");
        scn.LSChooseCard(cantina);
        scn.LSChooseCard(card);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertAtLocation(card, han);
        assertEquals(force, scn.GetLSForcePileCount());
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void TatooineMosEisleyDoesNotMoveDarkSideCharacters() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cantina = scn.GetLSCard("cantina");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(card, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Move"));
    }
}
