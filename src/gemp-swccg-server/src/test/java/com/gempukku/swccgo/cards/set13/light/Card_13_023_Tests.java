package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("horace", "13_23");
                    put("throne", "12_83");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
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
    public void HoraceVancilStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("horace").getBlueprint();

        assertEquals("Horace Vancil", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Reveal(VirtualTableScenario scn) {
        var horace = scn.GetLSCard("horace");
        var throne = scn.GetLSCard("throne");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, horace);
        scn.MoveCardsToDSHand(vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(horace, "Reveal card");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
    }

    @Test
    public void HoraceVancilDeploysForOneLessOnNaboo() {
        var scn = GetScenario();
        var horace = scn.GetLSCard("horace");
        var throne = scn.GetLSCard("throne");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLSHand(horace);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(horace);
        assertTrue(scn.LSHasCardChoiceAvailable(throne));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(throne);
        scn.PassAllResponses();
        assertAtLocation(throne, horace);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void HoraceVancilOpponentMayPlaceRevealedCardInUsedPile() {
        var scn = GetScenario();
        var horace = scn.GetLSCard("horace");
        var vader = scn.GetDSCard("vader");

        Reveal(scn);
        scn.DSChooseOption("in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, vader);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(horace));
    }

    @Test
    public void HoraceVancilOpponentMayLoseOneForceInstead() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        Reveal(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSChooseOption("Lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInHand(vader);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void HoraceVancilCannotRevealCardWhileElsewhere() {
        var scn = GetScenario();
        var horace = scn.GetLSCard("horace");
        var throne = scn.GetLSCard("throne");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), horace);
        scn.MoveCardsToDSHand(vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(horace));
    }
}
