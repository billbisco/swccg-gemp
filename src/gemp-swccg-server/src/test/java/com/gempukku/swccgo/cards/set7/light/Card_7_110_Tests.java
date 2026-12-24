package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_110_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bothawui", "7_110");
                    put("leia", "1_17");
                    put("r2", "2_14");
                    put("rebel", "1_28");
                    put("undercover", "2_40");
                    put("xwing", "1_146");
                    put("bay", "7_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("smooch", "6_155");
                    put("trooper", "1_194");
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
    public void BothawuiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bothawui").getBlueprint();

        assertEquals("Bothawui", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertArrayEquals(new int[]{1, 2}, new int[]{card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int ForceUsedToDeploy(String name, boolean related) {
        var scn = GetScenario();
        var bothawui = scn.GetLSCard("bothawui");
        var card = scn.GetLSCard(name);
        scn.StartGame();
        scn.MoveLocationToTable(bothawui);
        if (related) {
            scn.MoveCardsToLSHand(scn.GetLSCard("bay"));
        }
        scn.MoveCardsToHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        var site = scn.GetDSStartingLocation();
        if (related) {
            site = scn.GetLSCard("bay");
            scn.LSDeployLocation(site);
            scn.LSChooseCard(bothawui);
            scn.PassAllResponses();
            scn.DSPass();
        }
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, site);
        assertAtLocation(site, card);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BothawuiYourSpiesDeployMinusOneAtRelatedSites() {
        //test1: spy at a Bothawui site; test2: spy elsewhere; test3: not a spy
        assertEquals(3 - 1, ForceUsedToDeploy("r2", true)); //test1
        assertEquals(3, ForceUsedToDeploy("r2", false)); //test2
        assertEquals(1, ForceUsedToDeploy("rebel", true)); //test3
    }

    @Test
    public void BothawuiDarkSideForceDrainIsMinusOneForEachSpyOpponentHasOnTable() {
        var scn = GetScenario();
        //test1: Dark Side drains for 2 light icons without spies
        //test2: minus 1 for one spy; test3: an undercover spy counts too
        var bothawui = scn.GetLSCard("bothawui");
        var query = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(bothawui);
        scn.MoveCardsToLocation(bothawui, scn.GetDSCard("tie"));
        assertEquals(2, query.getForceDrainAmount(scn.gameState(), bothawui, VirtualTableScenario.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2"));
        assertEquals(2 - 1, query.getForceDrainAmount(scn.gameState(), bothawui, VirtualTableScenario.DS), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        assertEquals(0, query.getForceDrainAmount(scn.gameState(), bothawui, VirtualTableScenario.DS), scn.epsilon); //test3
    }

    @Test
    public void BothawuiIfYouControlCharactersWithUndercoverAreImmuneToHuttSmooch() {
        //test1: Light Side controls Bothawui; test2: it does not
        for (boolean control : new boolean[]{true, false}) {
            var scn = GetScenario();
            var leia = scn.GetLSCard("leia");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("bothawui"));
            if (control)
            scn.MoveCardsToLocation(scn.GetLSCard("bothawui"), scn.GetLSCard("xwing"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia, scn.GetDSCard("trooper"));
            scn.MakeCardGoUndercover(leia);
            scn.AttachCardsTo(leia, scn.GetLSCard("undercover"));
            scn.MoveCardsToDSHand(scn.GetDSCard("smooch"));
            scn.SkipToPhase(Phase.CONTROL);
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertEquals(!control, scn.DSCardPlayAvailable(scn.GetDSCard("smooch"))); //test1 test2
        }
    }
}
