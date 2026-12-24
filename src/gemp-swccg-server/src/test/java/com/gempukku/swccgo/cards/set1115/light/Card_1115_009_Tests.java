package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("operations", "1115_9");
                    put("leia", "1_17");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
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
    public void OperationsCenterStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("operations").getBlueprint();
        assertEquals("Dantooine: Base - Operations Center", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Title.Dantooine, card.getSystemName());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Revolution));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.INTERIOR_SITE,
                Icon.PLANET, Icon.SCOMP_LINK, Icon.SPECIAL_EDITION)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void AssertLightDeployCost(String key, boolean here, int cost) {
        var scn = GetScenario();
        var character = scn.GetLSCard(key);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("operations"));
        PhysicalCardImpl site = here ? scn.GetLSCard("operations") : scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(character);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(character);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, character);
        assertEquals(cost, force - scn.GetLSForcePileCount());
    }

    @Test
    public void OperationsCenterRebelDeploysMinusOneHereOnly() {
        AssertLightDeployCost("chewie", true, 3);
        AssertLightDeployCost("chewie", false, 4);
    }

    @Test
    public void OperationsCenterRebelLeaderDeploysMinusTwoHereOnly() {
        AssertLightDeployCost("leia", true, 1);
        AssertLightDeployCost("leia", false, 3);
    }

    @Test
    public void OperationsCenterDarkSideCharacterDeploysPlusOneHereOnly() {
        for (boolean here : List.of(true, false)) {
            var scn = GetScenario();
            var stormtrooper = scn.GetDSCard("stormtrooper");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("operations"));
            PhysicalCardImpl site = here ? scn.GetLSCard("operations") : scn.GetDSStartingLocation();
            scn.MoveCardsToDSHand(stormtrooper);
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.EnsureDSForcePile(8);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(stormtrooper);
            scn.DSChooseCard(site);
            scn.PassAllResponses();
            assertAtLocation(site, stormtrooper);
            assertEquals(here ? 2 : 1, force - scn.GetDSForcePileCount());
        }
    }
}
