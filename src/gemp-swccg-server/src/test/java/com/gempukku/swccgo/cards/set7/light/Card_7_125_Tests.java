package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Spaceport City */
public class Card_7_125_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_125"); // Spaceport City
                    put("commander", "2_17"); // Rebel Commander
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("hoth", "3_55"); // Hoth
                }},
                new HashMap<>() {{
                    put("reegesk", "2_102"); // Reegesk
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SpaceportCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Spaceport City", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
        }});
    }

    @Test
    public void SpaceportCityMayDeployToTatooineButNotToBespinOrHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals("Tatooine", scn.GetLSCard("card").getPartOfSystem());
    }

    private int GetDrain(String player, String drainer, String helper) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (player.equals(VirtualTableScenario.DS)) {
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard(drainer));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetLSCard("card"));
        }
        else {
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard(drainer));
            if (helper != null)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(helper));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(scn.GetLSCard("card"));
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SpaceportCityAddsOneToLightSideForceDrainWithNonUniqueRebelLeaderAtSameOrRelatedSite() {
        assertEquals(1, GetDrain(VirtualTableScenario.LS, "trooper", null));
        assertEquals(1, GetDrain(VirtualTableScenario.LS, "trooper", "leia"));
        assertEquals(2, GetDrain(VirtualTableScenario.LS, "trooper", "commander"));
        assertEquals(2, GetDrain(VirtualTableScenario.LS, "commander", null));
    }

    @Test
    public void SpaceportCityAddsOneToDarkSideForceDrainWithThiefPresent() {
        assertEquals(1, GetDrain(VirtualTableScenario.DS, "stormtrooper", null));
        assertEquals(2, GetDrain(VirtualTableScenario.DS, "reegesk", null));
    }
}
