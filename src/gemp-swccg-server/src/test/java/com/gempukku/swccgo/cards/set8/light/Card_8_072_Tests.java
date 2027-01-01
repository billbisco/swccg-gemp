package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_8_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_72");
                    put("ronto", "7_155");
                    put("speeder", "1_151");
                    put("glider", "8_82");
                }},
                new HashMap<>() {{
                    put("bike", "8_169");
                    put("tempest", "8_171");
                    put("landspeeder", "1_310");
                    put("trooper", "1_194");
                }},
                60, 60,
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
    public void DenseForestStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor: Dense Forest", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void DenseForestForceIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        assertEquals(2, scn.GetLSIconsOnLocation(card));
        assertEquals(1, scn.GetDSIconsOnLocation(card));
    }

    @Test
    public void DenseForestAllowsOnlyTheNamedVehiclesFromDarkSide() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var bike = scn.GetDSCard("bike");
        var tempest = scn.GetDSCard("tempest");
        var landspeeder = scn.GetDSCard("landspeeder");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToDSHand(bike, tempest, landspeeder);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(landspeeder);
        assertTrue(scn.DSHasCardChoiceAvailable(dsite));
        assertFalse(scn.DSHasCardChoiceAvailable(card));
        scn.DSChooseCard(dsite);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(bike, card);
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(tempest, card);
        assertAtLocation(card, bike, tempest);
    }

    @Test
    public void DenseForestAllowsOnlyTheNamedVehiclesFromLightSide() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var ronto = scn.GetLSCard("ronto");
        var glider = scn.GetLSCard("glider");
        var speeder = scn.GetLSCard("speeder");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLSHand(ronto, glider, speeder);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(speeder);
        assertTrue(scn.LSHasCardChoiceAvailable(dsite));
        assertFalse(scn.LSHasCardChoiceAvailable(card));
        scn.LSChooseCard(dsite);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(ronto, card);
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(glider, card);
        assertAtLocation(card, ronto, glider);
    }
}
