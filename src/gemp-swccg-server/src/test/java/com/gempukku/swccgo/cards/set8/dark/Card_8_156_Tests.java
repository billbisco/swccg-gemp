package com.gempukku.swccgo.cards.set8.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Carida */
public class Card_8_156_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("rebel", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "8_156"); // Carida
                    put("tie", "1_304"); // TIE Fighter
                    put("trooper", "3_91"); // Snowtrooper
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
    public void CaridaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Carida", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CaridaDarkSideLosesOneForceToRetrieveTrooperIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var tie = scn.GetDSCard("tie");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, tie);
        scn.MoveCardsToTopOfDSLostPile(trooper, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(card, "Retrieve");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); // the trooper and the Stormtrooper just lost, not Vader
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInHand(trooper);
        assertEquals(lost + 1 - 1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Retrieve"));
    }

    @Test
    public void CaridaDarkSideMustOccupyToRetrieve() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToTopOfDSLostPile(trooper);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Retrieve"));
    }

    @Test
    public void CaridaLowersForfeitOfLightSideTroopersUnlessLightSideOccupies() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(lsSite, rebel, luke, trooper);
        assertEquals(2 - 1, scn.GetForfeit(rebel));
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals(3, scn.GetForfeit(trooper));
        scn.MoveCardsToLocation(card, xwing);
        assertEquals(2, scn.GetForfeit(rebel));
    }

    @Test
    public void CaridaLowersLightSideForceDrainByOne() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(2 - 1, scn.GetForceDrainTotal());
    }
}
