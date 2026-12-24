package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("event", "8_43");
                    put("bunker", "8_70");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("jawa", "1_12");
                    put("charge", "8_90");
                    put("charge2", "8_90");
                    put("backdoor", "8_69");
                    put("platform", "8_76");
                }},
                new HashMap<>() {{
                    put("st", "1_194");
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
    public void DeactivateTheShieldGeneratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("event").getBlueprint();

        assertEquals("Deactivate The Shield Generator", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EPIC_EVENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario AtBunker(boolean withRebel) {
        var scn = GetScenario();
        var bunker = scn.GetLSCard("bunker");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("backdoor"));
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(scn.GetLSCard("platform"));
        if (withRebel)
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("jawa"));
        scn.AttachCardsTo(bunker, scn.GetLSCard("event"), scn.GetLSCard("charge"), scn.GetLSCard("charge2"));
        return scn;
    }

    private void Attempt(VirtualTableScenario scn, int destiny1, int destiny2) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny1);
        scn.PrepareLSDestiny(destiny2);
        scn.LSUseCardAction(scn.GetLSCard("event"), "blow away");
        scn.PassAllResponses();
    }

    @Test
    public void DeactivateTheShieldGeneratorDeploysOnlyOnBunker() {
        var scn = GetScenario();
        var event = scn.GetLSCard("event");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("backdoor"));
        scn.MoveLocationToTable(scn.GetLSCard("bunker"));
        scn.MoveCardsToLSHand(event);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(event);
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("bunker"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bunker"), event));
    }

    @Test
    public void DeactivateTheShieldGeneratorBlowsAwayBunkerAndLandingPlatformAndCostsOpponentEightForceIfTotalIsMoreThanTwelve() {
        var scn = AtBunker(true);
        //test1: 3 + 4 + 3 for each of two Explosive Charges is 13
        var bunker = scn.GetLSCard("bunker");
        var luke = scn.GetLSCard("luke");
        Attempt(scn, 3, 4);
        scn.LSExpectDecision("relocate your characters");
        scn.LSChooseYes();
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.LSDecided(scn.LSGetCardChoices().getFirst());
            scn.PassAllResponses();
        }
        scn.DSExpectDecision("Choose Force to lose");
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 8, scn.GetDSLostPileCount());
        assertTrue(bunker.isBlownAway()); //test1
        assertTrue(scn.GetLSCard("platform").isBlownAway());
        assertAtLocation(scn.GetLSCard("backdoor"), luke, scn.GetLSCard("jawa"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("event")));
    }

    @Test
    public void DeactivateTheShieldGeneratorFailsIfTotalIsExactlyTwelveAndMayNotBeTriedAgainThatPhase() {
        var scn = AtBunker(true);
        var event = scn.GetLSCard("event");
        Attempt(scn, 3, 3);
        assertFalse(scn.GetLSCard("bunker").isBlownAway());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bunker"), event));
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(event));
    }

    @Test
    public void DeactivateTheShieldGeneratorNeedsControlOfBunkerWithRebel() {
        //test1: only an alien there
        //test2: opponent has presence there too
        var scn = AtBunker(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("event"))); //test1
        var scn2 = AtBunker(true);
        scn2.MoveCardsToLocation(scn2.GetLSCard("bunker"), scn2.GetDSCard("st"));
        scn2.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn2.AwaitingLSControlPhaseActions());
        assertFalse(scn2.LSCardActionAvailable(scn2.GetLSCard("event"))); //test2
    }
}
