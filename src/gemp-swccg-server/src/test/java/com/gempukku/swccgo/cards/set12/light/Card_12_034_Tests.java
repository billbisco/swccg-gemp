package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yarua", "12_34");
                    put("senate", "12_75");
                    put("naboo", "12_78");
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                    put("spare", "1_28");
                    put("spare2", "1_28");
                }},
                new HashMap<>() {{
                    put("tikkes", "12_122");
                    put("taa", "12_113");
                    put("lott", "12_110");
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
    public void YaruaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yarua").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    @Test
    public void YaruaAgendasAreJusticeAndTaxation() {
        var scn = GetScenario();
        var yarua = scn.GetLSCard("yarua");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, yarua);
        assertTrue(q.hasAgenda(scn.gameState(), yarua, Agenda.JUSTICE));
        assertTrue(q.hasAgenda(scn.gameState(), yarua, Agenda.TAXATION));
        assertFalse(q.hasAgenda(scn.gameState(), yarua, Agenda.WEALTH));
    }

    /** An X-wing or Yarua drains there; one card waits in Light Side's Lost Pile. */
    private void LSDrainsAt(VirtualTableScenario scn, PhysicalCardImpl location, int retrieved) {
        var spare = scn.GetLSCard("spare");
        var spare2 = scn.GetLSCard("spare2");
        scn.MoveCardsToTopOfLSLostPile(spare, spare2);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSForceDrainAt(location);
        scn.PassAllResponsesUntil("Force to lose");
        assertEquals(lost - retrieved, scn.GetLSLostPileCount());
    }

    @Test
    public void YaruaRetrievesOneForceForForceDrainAtBattlegroundSystemWhileInSenateMajority() {
        var scn = GetScenario();
        var yarua = scn.GetLSCard("yarua");
        var senate = scn.GetLSCard("senate");
        var naboo = scn.GetLSCard("naboo");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(senate, yarua);
        scn.MoveCardsToLocation(naboo, xwing);
        LSDrainsAt(scn, naboo, 1);
    }

    @Test
    public void YaruaRetrievesNothingForForceDrainAtSite() {
        var scn = GetScenario();
        var yarua = scn.GetLSCard("yarua");
        var senate = scn.GetLSCard("senate");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, yarua);
        scn.MoveCardsToLocation(site, rebel);
        LSDrainsAt(scn, site, 0);
    }

    @Test
    public void YaruaRetrievesNothingWithoutSenateMajority() {
        var scn = GetScenario();
        //test1: Orn Free Taa and Tikkes have more politics together
        var yarua = scn.GetLSCard("yarua");
        var senate = scn.GetLSCard("senate");
        var naboo = scn.GetLSCard("naboo");
        var xwing = scn.GetLSCard("xwing");
        var tikkes = scn.GetDSCard("tikkes");
        var taa = scn.GetDSCard("taa");

        scn.StartGame();
        var q = scn.game().getModifiersQuerying();
        scn.MoveLocationToTable(senate);
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(senate, yarua, taa, tikkes);
        scn.MoveCardsToLocation(naboo, xwing);
        assertTrue(q.getPolitics(scn.gameState(), taa) + q.getPolitics(scn.gameState(), tikkes) > 2); //test1
        LSDrainsAt(scn, naboo, 0);
    }

    @Test
    public void YaruaMakesPresentSenatorWithWealthAgendaPoliticsMinusTwoForTurn() {
        var scn = GetScenario();
        //test1: Lott Dod has no wealth agenda
        //test2: once per turn
        //test3: normal again in the next turn
        var yarua = scn.GetLSCard("yarua");
        var tikkes = scn.GetDSCard("tikkes");
        var taa = scn.GetDSCard("taa");
        var lott = scn.GetDSCard("lott");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, yarua, taa, lott);
        scn.MoveCardsToLocation(chasm, tikkes);
        scn.SkipToLSTurn(Phase.CONTROL);
        float politics = q.getPolitics(scn.gameState(), taa);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(yarua);
        assertTrue(scn.LSHasCardChoiceAvailable(taa));
        assertTrue(scn.LSHasCardChoicesNotAvailable(lott, tikkes, yarua)); //test1
        scn.LSChooseCard(taa);
        scn.PassAllResponsesUntil("");
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(politics - 2, q.getPolitics(scn.gameState(), taa), scn.epsilon);
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardActionAvailable(yarua)); //test2
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(politics - 2, q.getPolitics(scn.gameState(), taa), scn.epsilon);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(politics, q.getPolitics(scn.gameState(), taa), scn.epsilon); //test3
    }
}
