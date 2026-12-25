package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_079_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_2");
                    put("luke", "1_19");
                    put("swamp", "4_87");
                    put("bog", "4_85");
                    put("jungle", "4_86");
                    put("domain", "4_76");
                    put("han", "1_11");
                    put("hut", "4_89");
                    put("training", "4_88");
                    put("test", "4_79");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                }},
                30, 30,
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
    public void SizeMattersNotStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("test").getBlueprint();

        assertEquals("Size Matters Not", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.JEDI_TEST);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.JEDI_TEST);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>() {{
            add(Keyword.JEDI_TEST_4);
        }});
    }

    private void SetUpTests(VirtualTableScenario scn) {
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var swamp = scn.GetLSCard("swamp");
        var jungle = scn.GetLSCard("jungle");
        var domain = scn.GetLSCard("domain");
        var hut = scn.GetLSCard("hut");
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(swamp);
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, yoda);
        scn.MoveCardsToLocation(swamp, luke);
        scn.AttachCardsTo(luke, domain);
        domain.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        domain.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        domain.setJediTestStatus(JediTestStatus.COMPLETED);
    }

    @Test
    public void SizeMattersNotDeploysAtSwampTargetingMentorAndApprenticeWhoCompletedJediTestThree() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var swamp = scn.GetLSCard("swamp");
        var test = scn.GetLSCard("test");

        scn.StartGame();
        //test1: only the Swamp may be chosen here
        SetUpTests(scn);
        scn.MoveCardsToLSHand(test);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(test);
        scn.LSChooseCard(swamp);
        scn.LSChooseCard(yoda);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(swamp, test));
    }

    private void Attempt(VirtualTableScenario scn, PhysicalCardImpl test, int destiny, PhysicalCardImpl... moreSites) {
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var swamp = scn.GetLSCard("swamp");
        SetUpTests(scn);
        for (var site : moreSites) {
            scn.MoveLocationToTable(site);
        }
        scn.AttachCardsTo(swamp, test);
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        scn.SkipToLSTurn();
        scn.LSActivateMaxForceAndPass();
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(test, "Attempt Jedi Test #4");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSChooseAction("Add 1 to destiny");
        scn.PassAllResponses();
    }

    @Test
    public void SizeMattersNotIsCompletedAndPlacedOnApprenticeWhenDestinyPlusAbilityIsMoreThanFifteen() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var bog = scn.GetLSCard("bog");
        var training = scn.GetLSCard("training");
        var test = scn.GetLSCard("test");

        scn.StartGame();
        //test1: 7 + 5 Dagobah sites + ability 4 = 16; test2: placed on the apprentice
        Attempt(scn, test, 7, bog, training);
        assertEquals(JediTestStatus.COMPLETED, test.getJediTestStatus()); //test1
        assertTrue(scn.IsAttachedTo(luke, test)); //test2
    }

    @Test
    public void SizeMattersNotLetsYouUseTwoForceOnceEachControlPhaseToTakeAnyCardOnceCompleted() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var swamp = scn.GetLSCard("swamp");
        var han = scn.GetLSCard("han");
        var test = scn.GetLSCard("test");

        scn.StartGame();
        //test1: uses 2 Force; test2: any test may be taken into hand; test3: once per control phase; test4: apprentice is immune to attrition < 3
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, han);
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, han, Filters.sameCardId(han));
        scn.AttachCardsTo(han, test);
        assertFalse(scn.IsImmuneToAttrition(han));
        test.setJediTestStatus(JediTestStatus.COMPLETED);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon); //test4
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(yoda);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(test, "Take card into hand");
        scn.PassForceUseResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        scn.LSChooseCard(yoda);
        scn.PassAllResponses();
        assertInHand(yoda); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(test)); //test3
    }

    @Test
    public void SizeMattersNotIsNotCompletedWhenDestinyPlusAbilityIsFifteen() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");
        var bog = scn.GetLSCard("bog");
        var test = scn.GetLSCard("test");

        scn.StartGame();
        //test1: 6 + 4 Dagobah sites + 1 (Yoda) + ability 4 = 15
        Attempt(scn, test, 6, bog);
        assertNotEquals(JediTestStatus.COMPLETED, test.getJediTestStatus()); //test1
        assertTrue(scn.IsAttachedTo(swamp, test));
    }
}
