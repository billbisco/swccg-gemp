package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_292_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("swamp", "7_292");
                    put("bubo", "6_138");
                    put("vader", "1_168");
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
    public void SwampStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("swamp").getBlueprint();

        assertEquals("Swamp", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SWAMP);
        }});
    }

    @Test
    public void SwampMayNotDeployToBespinCoruscantHothKesselOrTatooine() {
        var scn = GetScenario();
        var card = scn.GetDSCard("swamp").getBlueprint();

        for (String system : new String[]{"Bespin", "Coruscant", "Hoth", "Kessel", "Tatooine"}) {
            assertTrue(card.mayNotBePartOfSystem(scn.game(), system));
        }
        assertFalse(card.mayNotBePartOfSystem(scn.game(), "Dantooine"));
    }

    @Test
    public void SwampDeploysCreatureFromReserveDeckOnceDuringEachOfDarkSidesDeployPhases() {
        var scn = GetScenario();
        var swamp = scn.GetDSCard("swamp");
        var bubo = scn.GetDSCard("bubo");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToBottomOfDSReserveDeck(bubo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(swamp, "creature");
        scn.DSChooseCard(bubo);
        scn.PassAllResponses();
        assertAtLocation(swamp, bubo);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(swamp, "creature"));
    }

    @Test
    public void SwampMakesLightSideUseThreeMoreForceToInitiateBattleHere() {
        var scn = GetScenario();
        var swamp = scn.GetDSCard("swamp");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, luke, vader);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(swamp);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }
}
