package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wicket", "8_32");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("forest", "8_162");
                    put("vader", "1_168");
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
    public void WicketStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wicket").getBlueprint();

        assertEquals("Wicket", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void WicketDeploysOnlyOnEndor() {
        var scn = GetScenario();
        var ewok = scn.GetLSCard("wicket");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLSHand(ewok);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(ewok);
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("forest"), ewok);
    }

    @Test
    public void WicketAddsPowerAndForfeitForLightSideIconsOnlyAtEndorSite() {
        var scn = GetScenario();
        var ewok = scn.GetLSCard("wicket");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, ewok);
        var query = scn.game().getModifiersQuerying();
        int icons = scn.GetLSIconsOnLocation(forest);
        assertTrue(icons > 0);
        assertEquals(1 + icons, query.getPower(scn.gameState(), ewok), scn.epsilon);
        assertEquals(2 + icons, query.getForfeit(scn.gameState(), ewok), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ewok);
        assertTrue(scn.GetLSIconsOnLocation(scn.GetDSStartingLocation()) > 0);
        assertEquals(1, query.getPower(scn.gameState(), ewok), scn.epsilon);
        assertEquals(2, query.getForfeit(scn.gameState(), ewok), scn.epsilon);
    }

    @Test
    public void WicketExcludesOpponentsCharacterOnlyIfDestinyGreaterThanAbility() {
        for (int destiny : new int[]{2, 1}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            var wicket = scn.GetLSCard("wicket");
            var stormtrooper = scn.GetDSCard("stormtrooper");
            scn.StartGame();
            scn.MoveCardsToLocation(site, wicket, scn.GetLSCard("luke"), stormtrooper, scn.GetDSCard("vader"));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(wicket);
            //test1: opponent's characters only
            //test2: destiny 2 beats ability 1, destiny 1 does not
            //test3: once per battle
            assertEquals(2, scn.LSGetCardChoiceCount()); //test1
            scn.LSChooseCard(stormtrooper);
            scn.PassAllResponses();
            assertEquals(destiny == 1, scn.IsParticipatingInBattle(stormtrooper)); //test2
            assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
            scn.DSPass();
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
            assertFalse(scn.LSCardActionAvailable(wicket)); //test3
        }
    }
}
