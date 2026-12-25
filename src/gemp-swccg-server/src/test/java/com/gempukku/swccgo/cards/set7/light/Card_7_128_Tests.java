package com.gempukku.swccgo.cards.set7.light;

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

public class Card_7_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("swamp", "7_128");
                    put("nudj", "4_5");
                    put("luke", "1_19");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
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
        var card = scn.GetLSCard("swamp").getBlueprint();

        assertEquals("Swamp", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        var card = scn.GetLSCard("swamp").getBlueprint();

        for (String system : new String[]{"Bespin", "Coruscant", "Hoth", "Kessel", "Tatooine"}) {
            assertTrue(card.mayNotBePartOfSystem(scn.game(), system));
        }
        assertFalse(card.mayNotBePartOfSystem(scn.game(), "Dantooine"));
    }

    @Test
    public void SwampDeploysCreatureFromReserveDeckOnceDuringEachOfLightSidesDeployPhases() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");
        var nudj = scn.GetLSCard("nudj");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToBottomOfLSReserveDeck(nudj);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(swamp, "creature");
        scn.LSChooseCard(nudj);
        scn.PassAllResponses();
        assertAtLocation(swamp, nudj);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(swamp, "creature"));
    }

    @Test
    public void SwampMakesDarkSideUseThreeMoreForceToInitiateBattleHere() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");
        var luke = scn.GetLSCard("luke");
        var dantooine = scn.GetLSCard("dantooine");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, luke, vader);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(swamp);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }
}
