package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

/** Dathomir: Maul's Chambers */
public class Card_213_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jarjar", "11_4");
                    put("leia", "1_17");
                    put("ezra", "210_14");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "213_23");
                    put("maul", "213_10");
                    put("oldmaul", "11_54");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DathomirMaulsChambersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dathomir: Maul's Chambers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DathomirMaulsChambersDeploysSetThirteenMaulHereFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("maul"), scn.GetDSCard("oldmaul"), scn.GetDSCard("vader"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("maul"), scn.GetDSCard("oldmaul"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose")) {
            assertEquals(1, scn.DSGetSelectableCount());
            scn.DSChooseCard(scn.GetDSCard("maul"));
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("maul"));
    }

    @Test
    public void DathomirMaulsChambersLightSideMayNotDeployJarJarOrSpiesHereExceptEzra() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        for (String character : new String[]{"jarjar", "leia", "ezra", "luke"}) {
            boolean mayDeploy = !character.equals("jarjar") && !character.equals("leia");
            assertEquals(mayDeploy, !scn.game().getModifiersQuerying().isProhibitedFromDeployingTo(scn.game().getGameState(), scn.GetLSCard(character), scn.GetDSCard("card"), null));
        }
    }

    @Test
    public void DathomirMaulsChambersDarkSideMayNotForceDrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("oldmaul"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSStartingLocation(), "Force drain"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Force drain"));
    }
}
