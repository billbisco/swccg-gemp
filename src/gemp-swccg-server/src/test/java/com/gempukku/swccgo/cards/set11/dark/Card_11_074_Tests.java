package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "9_90");
                }},
                new HashMap<>() {{
                    put("observing", "11_74");
                    put("aurra", "11_52");
                    put("bib", "6_98");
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
    public void QuietlyObservingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("observing").getBlueprint();

        assertEquals("Quietly Observing", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void QuietlyObservingDeploysOnlyOnAurraSing() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var observing = scn.GetDSCard("observing");
        var aurra = scn.GetDSCard("aurra");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra, bib, luke);
        scn.MoveCardsToDSHand(observing);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(observing);
        assertTrue(scn.DSHasCardChoiceAvailable(aurra));
        assertTrue(scn.DSHasCardChoicesNotAvailable(bib, luke));
        scn.DSChooseCard(aurra);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(aurra, observing));
    }

    @Test
    public void QuietlyObservingResetsYourTotalAbilityToZeroWhileAurraIsAloneAtSite() {
        var scn = GetScenario();
        //test1: alone
        //test2: the opponent's total ability is not changed
        //test3: with another character of yours
        var luke = scn.GetLSCard("luke");
        var observing = scn.GetDSCard("observing");
        var aurra = scn.GetDSCard("aurra");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, aurra, luke);
        scn.AttachCardsTo(aurra, observing);
        assertEquals(0, scn.GetDSAbilityAtLocation(site)); //test1
        assertEquals(4, scn.GetLSAbilityAtLocation(site)); //test2
        scn.MoveCardsToLocation(site, bib);
        assertEquals(5, scn.GetDSAbilityAtLocation(site)); //test3
    }

    /** Dark Side loses the Effect in their move phase, targets Luke's Lightsaber and draws the given destiny. */
    private void TryToSteal(VirtualTableScenario scn, int destiny) {
        var observing = scn.GetDSCard("observing");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), observing);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(observing, "'Steal' lightsaber");
        scn.DSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
    }

    @Test
    public void QuietlyObservingLetsAurraStealLightsaberWhenDestinyIsMoreThanThree() {
        var scn = GetScenario();
        //test1: the Effect is lost
        //test2: Aurra has the lightsaber
        var saber = scn.GetLSCard("saber");
        var observing = scn.GetDSCard("observing");
        var aurra = scn.GetDSCard("aurra");

        TryToSteal(scn, 4);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, observing); //test1
        assertTrue(scn.IsAttachedTo(aurra, saber)); //test2
        assertEquals(scn.DS, saber.getOwner());
    }

    @Test
    public void QuietlyObservingLetsYouDeclineToStealLightsaber() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var observing = scn.GetDSCard("observing");

        TryToSteal(scn, 4);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, saber));
        assertInZone(Zone.TOP_OF_LOST_PILE, observing);
    }

    @Test
    public void QuietlyObservingDoesNotStealLightsaberWhenDestinyIsThree() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var observing = scn.GetDSCard("observing");

        TryToSteal(scn, 3);
        assertTrue(scn.IsAttachedTo(luke, saber));
        assertInZone(Zone.TOP_OF_LOST_PILE, observing);
        assertTrue(scn.AwaitingLSMovePhaseActions());
    }

    @Test
    public void QuietlyObservingCannotStealLightsaberAtAnotherSiteOrOutsideYourMovePhase() {
        var scn = GetScenario();
        //test1: present, but not the move phase
        //test2: move phase, but not present
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var observing = scn.GetDSCard("observing");
        var aurra = scn.GetDSCard("aurra");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra, luke);
        scn.AttachCardsTo(aurra, observing);
        scn.AttachCardsTo(luke, saber);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(observing)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(observing)); //test2
    }
}
