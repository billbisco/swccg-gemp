package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Ounee Ta */
public class Card_13_037_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_37"); // Ounee Ta
                    put("han", "1_11"); // Han Solo
                    put("wolfman", "1_30"); // Shistavanen Wolfman
                    put("forest", "7_121"); // Forest
                }},
                new HashMap<>() {{
                    put("street", "7_291"); // Spaceport Street
                    put("endor", "8_157"); // Endor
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
    public void OuneeTaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ounee Ta", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OuneeTaLowersDeployCostOfRebelsByTwoAtOpponentsGenericSites() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var han = scn.GetLSCard("han");
        var wolfman = scn.GetLSCard("wolfman");
        var street = scn.GetDSCard("street");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(street);
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLSHand(han);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3 - 2, Cost(scn, han, street), scn.epsilon);
        assertEquals(3, Cost(scn, han, dsSite), scn.epsilon);
        assertEquals(3, Cost(scn, wolfman, street), scn.epsilon);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(han, street);
        assertAtLocation(street, han);
        assertEquals(force - (3 - 2), scn.GetLSForcePileCount());
    }

    @Test
    public void OuneeTaDoesNothingAtOwnGenericSite() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var han = scn.GetLSCard("han");
        var forest = scn.GetLSCard("forest");
        var endor = scn.GetDSCard("endor");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLSHand(han);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3, Cost(scn, han, forest), scn.epsilon);
        assertEquals(1, Generation(scn, forest, VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void OuneeTaAddsOneToForceGenerationAtOpponentsGenericSiteForItsPlayerOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var street = scn.GetDSCard("street");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(street);
        assertEquals(1, Generation(scn, street, VirtualTableScenario.LS), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(card);
        assertEquals(1 + 1, Generation(scn, street, VirtualTableScenario.LS), scn.epsilon);
        assertEquals(1, Generation(scn, street, VirtualTableScenario.DS), scn.epsilon);
        assertEquals(scn.GetLSIconsOnLocation(dsSite), Generation(scn, dsSite, VirtualTableScenario.LS), scn.epsilon);
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site, false, null, false, 0, null, false);
    }

    private float Generation(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, player);
    }
}
