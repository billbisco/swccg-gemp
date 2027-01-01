package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** It Is The Future You See */
public class Card_4_078_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dagobah", "4_84"); // Dagobah
                    put("jungle", "4_86"); // Dagobah: Jungle
                    put("bog", "4_85"); // Dagobah: Bog Clearing
                    put("yoda", "4_2"); // Yoda
                    put("luke", "4_1"); // Son Of Skywalker
                    put("before", "4_79"); // Size Matters Not
                    put("seven", "5_12"); // Bionic Hand
                    put("other", "1_28"); // Rebel Trooper
                    put("card", "4_78"); // It Is The Future You See
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ItIsTheFutureYouSeeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("It Is The Future You See", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.JEDI_TEST);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_TEST_5);
        }});
    }

    private void Target(PhysicalCardImpl test, PhysicalCardImpl mentor, PhysicalCardImpl apprentice) {
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, mentor, Filters.sameCardId(mentor));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, apprentice, Filters.sameCardId(apprentice));
    }

    /** Yoda (mentor) and Luke (apprentice, the test before this one completed) are at the Dagobah jungle. */
    private VirtualTableScenario GetDagobah() {
        var scn = GetScenario();
        scn.StartGame();
        for (String place : new String[]{"dagobah", "jungle", "bog"})
            scn.MoveLocationToTable(scn.GetLSCard(place));
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), luke, scn.GetLSCard("yoda"));
        scn.AttachCardsTo(luke, scn.GetLSCard("before"));
        Target(scn.GetLSCard("before"), scn.GetLSCard("yoda"), luke);
        scn.GetLSCard("before").setJediTestStatus(JediTestStatus.COMPLETED);
        return scn;
    }

    /** The test is on the jungle and targets Yoda and Luke; your control phase starts. */
    private VirtualTableScenario Attempt(int destiny) {
        var scn = GetDagobah();
        scn.AttachCardsTo(scn.GetLSCard("jungle"), scn.GetLSCard("card"));
        Target(scn.GetLSCard("card"), scn.GetLSCard("yoda"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.LSActivateMaxForceAndPass();
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        if (destiny >= 0)
            scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void ItIsTheFutureYouSeeTurnsTheApprenticeUpsideDownUntilTheEndOfYourNextTurn() {
        var scn = Attempt(-1);
        var luke = scn.GetLSCard("luke");
        scn.PassAllResponses();
        assertEquals(JediTestStatus.ATTEMPTING, scn.GetLSCard("card").getJediTestStatus());
        assertEquals(0, scn.GetPower(luke));
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), luke));
        scn.SkipToDSTurn();
        assertEquals(0, scn.GetPower(luke));
        scn.SkipToLSTurn(Phase.DRAW);
        assertEquals(0, scn.GetPower(luke));
        scn.LSPass();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("other"), scn.GetLSCard("seven"));
        scn.DSPass();
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.LSDecided("temp" + scn.LSGetBPChoices().indexOf("5_12"));
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, scn.GetLSCard("card").getJediTestStatus());
        assertTrue(scn.GetPower(luke) > 0);
        assertTrue(scn.IsStackedOn(luke, scn.GetLSCard("seven")));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), VirtualTableScenario.epsilon);
    }

    /** The card under Luke (destiny 7) replaces a battle destiny draw and stays there. */
    @Test
    public void ItIsTheFutureYouSeeMayUseTheCardUnderTheApprenticeInsteadOfADestinyDraw() {
        var scn = GetDagobah();
        var luke = scn.GetLSCard("luke");
        var card = scn.GetLSCard("card");
        var seven = scn.GetLSCard("seven");
        scn.AttachCardsTo(luke, card);
        Target(card, scn.GetLSCard("yoda"), luke);
        card.setJediTestStatus(JediTestStatus.COMPLETED);
        scn.gameState().removeCardsFromZone(java.util.Collections.singleton(seven));
        scn.gameState().stackCard(seven, luke, false, false, true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSChooseYes();
        ResponseSteps.passUntilOffered(scn, card);
        scn.LSUseCardAction(card);
        scn.PassAllResponses();
        assertEquals(7, Math.round(scn.GetLSTotalDestiny()));
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertTrue(scn.IsStackedOn(luke, seven));
    }
}
