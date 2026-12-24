package com.gempukku.swccgo.cards.set8.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Endor: Ewok Village (Dark) */
public class Card_8_163_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("wicket", "8_32"); // Wicket
                    put("xwing", "1_146"); // X-wing
                    put("speeder", "8_83"); // Speeder Bike
                    put("forest", "8_72"); // Endor: Dense Forest
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("bike", "8_169"); // Speeder Bike
                    put("bay", "8_166"); // Endor: Landing Platform (Docking Bay)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_163"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorEwokVillageDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starting-location").getBlueprint();

        assertEquals("Endor: Ewok Village", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EndorEwokVillageDarkHasTheseForceIcons() {
        var scn = GetScenario();
        var location = scn.GetDSCard("starting-location");
        scn.StartGame();
        assertEquals(1, scn.GetLSIconsOnLocation(location));
        assertEquals(1, scn.GetDSIconsOnLocation(location));
    }

    private int GetForceDrain(boolean dark, String drainer, String ewokAt) {
        var scn = GetScenario();
        var village = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        if (dark)
            scn.MoveCardsToLocation(village, scn.GetDSCard(drainer));
        else
            scn.MoveCardsToLocation(village, scn.GetLSCard(drainer));
        if (ewokAt != null)
            scn.MoveCardsToLocation(ewokAt.equals("village") ? village : scn.GetLSCard("forest"), scn.GetLSCard("wicket"));
        if (dark) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(village);
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(village);
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void EwokVillageDarkSideForceDrainPlusOneIfNoEwoksOnEndor() {
        assertEquals(1 + 1, GetForceDrain(true, "vader", null));
        assertEquals(1, GetForceDrain(true, "vader", "elsewhere"));
    }

    @Test
    public void EwokVillageLightSideForceDrainPlusOneIfYourEwokIsPresent() {
        assertEquals(1, GetForceDrain(false, "han", null));
        assertEquals(1, GetForceDrain(false, "han", "elsewhere"));
        assertEquals(1 + 1, GetForceDrain(false, "han", "village"));
    }

    @Test
    public void EwokVillageStarshipsAndVehiclesMayNotDeployThere() {
        var scn = GetScenario();
        var village = scn.GetDSStartingLocation();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(village, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(forest, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("bike"));
        scn.MoveCardsToLSHand(scn.GetLSCard("speeder"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.DSDeployCard(scn.GetDSCard("bike"));
        assertTrue(scn.DSHasCardChoiceAvailable(forest));
        assertTrue(scn.DSHasCardChoiceNotAvailable(village));
        scn.DSChooseCard(forest);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(scn.GetLSCard("speeder"));
        assertTrue(scn.LSHasCardChoiceAvailable(forest));
        assertTrue(scn.LSHasCardChoiceNotAvailable(village));
    }

    @Test
    public void EwokVillageVehiclesMayNotMoveThere() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(forest, bike, scn.GetDSCard("vader"));
        scn.BoardAsPilot(bike, scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(4);
        assertTrue(scn.IsAdjacentTo(forest, scn.GetDSStartingLocation()));
        scn.DSUseCardAction(scn.GetDSCard("vader"), "Move");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }
}
