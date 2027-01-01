package com.gempukku.swccgo.cards.set9.dark;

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
import static org.junit.Assert.assertFalse;

/** Sim Aloo */
public class Card_9_120_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("top", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("card", "9_120"); // Sim Aloo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SimAlooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sim Aloo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.IMPERIAL_COUNCIL_MEMBER);
        }});
    }

    @Test
    public void SimAlooDeploysForThreeLessToTheEmperorsSite() {
        for (boolean withEmperor : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            if (withEmperor)
                scn.MoveCardsToLocation(site, scn.GetDSCard("emperor"));
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), site);
            assertEquals(force - (withEmperor ? 2 : 5), scn.GetDSForcePileCount());
        }
    }

    @Test
    public void SimAlooAddsOneBattleDestinyWithTheEmperor() {
        for (boolean withEmperor : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
            if (withEmperor)
                scn.MoveCardsToLocation(site, scn.GetDSCard("emperor"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            assertEquals(withEmperor ? 2 : 1, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void SimAlooPeeksAtTheTopOfOpponentsReserveDeckAndMayMoveItToTheBottom() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("top"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("top"), scn.gameState().getReserveDeck(scn.LS).getLast());
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Attrition of 3 against him needs no forfeit, attrition of 4 does. */
    @Test
    public void SimAlooIsImmuneToAttritionLessThanFour() {
        for (int attrition : new int[]{3, 4}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            scn.PassWeaponsSegmentActions();
            scn.PrepareLSDestiny(attrition);
            scn.PrepareDSDestiny(7);
            scn.SkipToDamageSegment(true);
            // Dark Side wins the battle, so that it has attrition only
            scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("luke"));
            scn.DSExpectDecision("Choose a card from battle to forfeit");
            assertEquals(attrition == 4 ? 1 : 0, scn.DSGetChoiceMin());
        }
    }
}
