package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Starkiller Base: Docking Bay */
public class Card_208_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("fo", "204_40"); // First Order Stormtrooper
                    put("card", "208_52"); // Starkiller Base: Docking Bay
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
    public void StarkillerBaseDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Starkiller Base: Docking Bay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }
    @Test
    public void StarkillerBaseDockingBayDarkSideTransitCostsOneForceOrIsFreeWithFirstOrderCharacterPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("storm"));
        assertEquals(1, Transit(scn, scn.GetDSCard("storm")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("fo"));
        assertEquals(0, Transit(scn, scn.GetDSCard("storm")), scn.epsilon);
    }

    @Test
    public void StarkillerBaseDockingBayLightSideTransitCostsThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("fo"));
        assertEquals(3, Transit(scn, scn.GetLSCard("luke")), scn.epsilon);
    }
    private float Transit(VirtualTableScenario scn, PhysicalCardImpl character) {
        return scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), character, scn.GetDSCard("card"), scn.GetLSCard("bay"), 0);
    }
}
