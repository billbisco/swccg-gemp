package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Kazak */
public class Card_8_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_17"); // Kazak
                    put("wicket", "8_32"); // Wicket
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("darkForest", "8_161"); // Endor: Dark Forest
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_159"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KazakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kazak", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.EWOK, card.getSpecies());
    }

    @Test
    public void KazakDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("darkForest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("darkForest")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void KazakPowerAndForfeitArePlusOneForEachLightSideIconAtSameEndorSite() {
        var scn = GetScenario();
        var kazak = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("darkForest"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kazak); // 2 Light Side icons
        assertEquals(0 + 2, scn.GetPower(kazak));
        assertEquals(1 + 2, scn.GetForfeit(kazak));
        scn.MoveCardsToLocation(scn.GetDSCard("darkForest"), kazak); // 1 Light Side icon, 2 Dark Side icons
        assertEquals(0 + 1, scn.GetPower(kazak));
        assertEquals(1 + 1, scn.GetForfeit(kazak));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kazak);
        assertEquals(0, scn.GetPower(kazak));
        assertEquals(1, scn.GetForfeit(kazak));
    }

    /** The Force drain at this site by this character, with Kazak at Back Door, at Chasm Walkway or not on table. */
    private int GetForceDrain(boolean atBackDoor, String drainer, PlaceOfKazak place) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("darkForest"));
        var site = atBackDoor ? scn.GetDSStartingLocation() : scn.GetDSCard("darkForest");
        scn.MoveCardsToLocation(site, scn.GetLSCard(drainer));
        if (place == PlaceOfKazak.BACK_DOOR)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        if (place == PlaceOfKazak.CHASM_WALKWAY)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    private enum PlaceOfKazak { BACK_DOOR, CHASM_WALKWAY, NOWHERE }

    @Test
    public void KazakAddsOneToYourForceDrainsAtEndorSitesWithAnotherOfYourEwoks() {
        assertEquals(1 + GetForceDrain(false, "wicket", PlaceOfKazak.NOWHERE), GetForceDrain(false, "wicket", PlaceOfKazak.BACK_DOOR));
        assertEquals(1 + GetForceDrain(true, "wicket", PlaceOfKazak.NOWHERE), GetForceDrain(true, "wicket", PlaceOfKazak.BACK_DOOR));
    }

    @Test
    public void KazakDoesNotAddToForceDrainsWithoutAnotherEwok() {
        assertEquals(GetForceDrain(false, "luke", PlaceOfKazak.NOWHERE), GetForceDrain(false, "luke", PlaceOfKazak.BACK_DOOR));
        assertEquals(GetForceDrain(true, "luke", PlaceOfKazak.NOWHERE), GetForceDrain(true, "luke", PlaceOfKazak.BACK_DOOR));
    }

    @Test
    public void KazakDoesNotAddToForceDrainsWhenNotAtAnEndorSite() {
        assertEquals(GetForceDrain(false, "wicket", PlaceOfKazak.NOWHERE), GetForceDrain(false, "wicket", PlaceOfKazak.CHASM_WALKWAY));
    }

    @Test
    public void KazakDoesNotAddToForceDrainsOutsideEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wicket"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
