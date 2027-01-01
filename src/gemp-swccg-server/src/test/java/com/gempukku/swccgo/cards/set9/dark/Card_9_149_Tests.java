package com.gempukku.swccgo.cards.set9.dark;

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
import static org.junit.Assert.assertTrue;

/** Mon Calamari (Dark) */
public class Card_9_149_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cruiser", "9_76"); // Liberty
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                }},
                40, 40,
                StartingSetup.LSStartingLocation("6_87"), StartingSetup.DSStartingLocation("9_149"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MonCalamariDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starting-location").getBlueprint();

        assertEquals("Mon Calamari", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(6, card.getParsec());
    }

    @Test
    public void MonCalamariDarkHasTheseForceIcons() {
        var scn = GetScenario();
        var location = scn.GetDSCard("starting-location");
        scn.StartGame();
        assertEquals(1, scn.GetLSIconsOnLocation(location));
        assertEquals(2, scn.GetDSIconsOnLocation(location));
    }

    /** The Force used to deploy this starship at Mon Calamari or Tibrin, while Mon Calamari is occupied with this other starship. */
    private int GetForceUsed(boolean light, String starship, String occupier, boolean toMonCalamari) {
        var scn = GetDeployScenario(light, starship, occupier);
        var location = toMonCalamari ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        int force = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) {
            scn.LSDeployCard(scn.GetLSCard(starship));
            scn.LSChooseCard(location);
        } else {
            scn.DSDeployCard(scn.GetDSCard(starship));
            scn.DSChooseCard(location);
        }
        scn.PassAllResponses();
        assertAtLocation(location, light ? scn.GetLSCard(starship) : scn.GetDSCard(starship));
        return force - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    private VirtualTableScenario GetDeployScenario(boolean light, String starship, String occupier) {
        var scn = GetScenario();
        scn.StartGame();
        if (occupier != null)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), light ? scn.GetDSCard(occupier) : scn.GetLSCard(occupier));
        if (light) {
            scn.MoveCardsToLSHand(scn.GetLSCard(starship));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(12);
        } else {
            scn.MoveCardsToDSHand(scn.GetDSCard(starship));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(12);
        }
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void MonCalamariDarkSideOccupiedWithStarDestroyerOpponentsStarCruisersDeployPlusTwoAndNotHere() {
        int cost = GetForceUsed(true, "cruiser", null, false);
        assertEquals(cost, GetForceUsed(true, "cruiser", "tie", false));
        assertEquals(cost + 2, GetForceUsed(true, "cruiser", "destroyer", false));
        var scn = GetDeployScenario(true, "cruiser", "destroyer");
        scn.LSDeployCard(scn.GetLSCard("cruiser"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        assertEquals(2, GetForceUsed(true, "xwing", "destroyer", true)); // not a Star Cruiser
    }

    @Test
    public void MonCalamariLightSideOccupiedWithStarCruiserOpponentsStarDestroyersDeployPlusTwoHereOnly() {
        int cost = GetForceUsed(false, "destroyer", null, true);
        assertEquals(cost, GetForceUsed(false, "destroyer", "xwing", true));
        assertEquals(cost + 2, GetForceUsed(false, "destroyer", "cruiser", true));
        assertEquals(cost, GetForceUsed(false, "destroyer", "cruiser", false));
    }

    @Test
    public void MonCalamariLightSideForceDrainMinusOne() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(system);
        scn.PassForceDrainStartResponses();
        assertEquals(2 - 1, scn.GetForceDrainTotal());

        var dark = GetScenario();
        dark.StartGame();
        dark.MoveCardsToLocation(dark.GetDSStartingLocation(), dark.GetDSCard("destroyer"));
        dark.SkipToDSTurn(Phase.CONTROL);
        dark.DSForceDrainAt(dark.GetDSStartingLocation());
        dark.PassForceDrainStartResponses();
        assertEquals(1, dark.GetForceDrainTotal());
    }
}
