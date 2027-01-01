package com.gempukku.swccgo.cards.set224.dark;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ord Mantell */
public class Card_224_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("z95", "106_9"); // Z-95 Headhunter
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "224_5"); // Ord Mantell
                    put("virago", "10_54"); // Virago
                    put("tie", "1_304"); // TIE Fighter
                    put("other", "1_282"); // Dantooine
                    put("mark", "3_99"); // Death Mark
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OrdMantellStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ord Mantell", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_24);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OrdMantellReducesDeployCostOfLightSidesIndependentStarshipHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("z95"), scn.GetLSCard("xwing"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("z95"));
        scn.LSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - (scn.GetLSCard("z95").getBlueprint().getDeployCost() - 1), scn.GetLSForcePileCount(), scn.epsilon);
        scn.DSPass();
        force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("xwing"));
        scn.LSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void OrdMantellLetsDarkSideTakeDeathMarkIntoHandOncePerGameWhileControlling() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tie"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("mark"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take Death Mark");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("mark"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("mark"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take Death Mark"));
    }

    @Test
    public void OrdMantellLetsDarkSidesIndependentStarshipMoveHereAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("other"));
        scn.MoveCardsToLocation(scn.GetDSCard("other"), scn.GetDSCard("virago"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSCard("card"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Move starship as a 'react'");
        scn.DSChooseCard(scn.GetDSCard("virago"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("virago"));
    }
}
