package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_048_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("test5", "225_48"); // It Is The Future You See (V)
                    put("test4", "4_79"); // Size Matters Not
                    put("training", "4_88"); // Dagobah: Training Area
                    put("yoda", "4_2"); // Yoda
                    put("luke", "15_18"); // Young Skywalker, ability 4, power 3
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("atPeace", "221_49"); // At Peace, [Special Edition]
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                }},
                25, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private void Target(VirtualTableScenario scn, String name) {
        var test = scn.GetLSCard(name);
        var luke = scn.GetLSCard("luke");
        var yoda = scn.GetLSCard("yoda");
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
    }

    /** Luke, who may have completed the fourth Jedi Test, at the Training Area with Yoda. */
    private void PlaceLuke(VirtualTableScenario scn, boolean completed) {
        var training = scn.GetLSCard("training");
        var test4 = scn.GetLSCard("test4");
        scn.MoveLocationToTable(training);
        scn.MoveCardsToLocation(training, scn.GetLSCard("luke"), scn.GetLSCard("yoda"));
        Target(scn, "test4");
        if (completed) {
            scn.AttachCardsTo(scn.GetLSCard("luke"), test4);
            test4.setJediTestStatus(JediTestStatus.COMPLETED);
        }
        else
            scn.AttachCardsTo(training, test4);
    }

    /** Luke attempts the fifth Jedi Test in Light Side's first turn. */
    private void Attempt(VirtualTableScenario scn) {
        scn.StartGame();
        PlaceLuke(scn, true);
        scn.AttachCardsTo(scn.GetLSCard("training"), scn.GetLSCard("test5"));
        Target(scn, "test5");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateMaxForceAndPass();
        scn.LSUseCardAction(scn.GetLSCard("test5"), "Attempt Jedi Test #5");
        scn.PassAllResponses();
    }

    /** Completes the fifth Jedi Test at the end of that turn; the card with destiny 7 goes on it. */
    private void Complete(VirtualTableScenario scn) {
        Attempt(scn);
        scn.SkipToPhase(Phase.DRAW);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(7);
        scn.PassDrawActions();
        for (int i = 0; i < 8 && !scn.LSDecisionAvailable("Choose destiny card to stack"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSDestiny(1), scn.GetLSDestiny(7)));
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSDestiny(7));
        scn.PassAllResponses();
    }

    @Test
    public void ItIsTheFutureYouSeeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("test5").getBlueprint();
        assertEquals("It Is The Future You See", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_TEST);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_TEST);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_TEST_5);
        }});
    }

    private boolean MayDeployWithFourthTest(boolean completed) {
        var scn = GetScenario();
        scn.StartGame();
        PlaceLuke(scn, completed);
        scn.MoveCardsToLSHand(scn.GetLSCard("test5"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSCardPlayAvailable(scn.GetLSCard("test5"));
    }

    @Test
    public void ItIsTheFutureYouSeeNeedsApprenticeWhoCompletedFourthTest() {
        assertTrue(MayDeployWithFourthTest(true));
        assertFalse(MayDeployWithFourthTest(false));
    }

    @Test
    public void ItIsTheFutureYouSeeTurnsApprenticeUpsideDownForTurnOfAttempt() {
        var scn = GetScenario();
        //test1: upside down, power = 0
        //test2: may not move
        //test3: not yet immune to attrition
        var luke = scn.GetLSCard("luke");
        Attempt(scn);
        assertEquals(JediTestStatus.ATTEMPTING, scn.GetLSCard("test5").getJediTestStatus());
        assertTrue(luke.isInverted()); //test1
        assertEquals(0, scn.GetPower(luke)); //test1
        assertEquals(3, ImmunityToAttrition(scn, luke), scn.epsilon); //test3: only from Size Matters Not
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(luke)); //test2
    }

    private float ImmunityToAttrition(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void ItIsTheFutureYouSeeIsCompletedAtEndOfThatTurnAndHoldsChosenCard() {
        var scn = GetScenario();
        //test1: Luke is restored and has the completed Jedi Test
        //test2: immune to attrition < 4
        //test3: the chosen card is on the Jedi Test, the other one stays in Reserve Deck
        var luke = scn.GetLSCard("luke");
        var test5 = scn.GetLSCard("test5");
        Complete(scn);
        assertEquals(JediTestStatus.COMPLETED, test5.getJediTestStatus());
        assertFalse(luke.isInverted()); //test1
        assertEquals(3, scn.GetPower(luke)); //test1
        assertTrue(scn.IsAttachedTo(luke, test5)); //test1
        assertEquals(4, ImmunityToAttrition(scn, luke), scn.epsilon); //test2
        assertTrue(scn.IsStackedOn(test5, scn.GetLSDestiny(7))); //test3
        assertInZone(Zone.RESERVE_DECK, scn.GetLSDestiny(1)); //test3
    }

    @Test
    public void ItIsTheFutureYouSeeAttemptIsYourOption() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceLuke(scn, true);
        scn.AttachCardsTo(scn.GetLSCard("training"), scn.GetLSCard("test5"));
        Target(scn, "test5");
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("luke").isInverted());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("test5"), "Attempt"));
    }

    /** Luke fires his lightsaber at Boba Fett in a battle at Marketplace, up to his weapon destiny draw. */
    private void SwingInBattle(VirtualTableScenario scn) {
        var market = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.AttachCardsTo(luke, scn.GetLSCard("saber"));
        scn.MoveCardsToLocation(market, luke, scn.GetDSCard("fett"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(market);
        scn.PassAllResponses();
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        scn.LSChooseCard(scn.GetDSCard("fett"));
        PassUntilSubstitutionOffered(scn);
    }

    private boolean SubstitutionOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("optional") && scn.LSCardActionAvailable(scn.GetLSCard("test5"), "Substitute destiny");
    }

    private void PassUntilSubstitutionOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 10 && !SubstitutionOffered(scn) && scn.GetCurrentDecision().getText().toLowerCase().contains("optional"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    /** Uses the card on the Jedi Test for the lightsaber's destiny; is it offered again for battle destiny? */
    private boolean OfferedAgainForBattleDestiny(VirtualTableScenario scn) {
        SwingInBattle(scn);
        assertTrue(SubstitutionOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("test5"), "Substitute destiny");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("fett").isHit());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("test5"), scn.GetLSDestiny(7)));
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
        PassUntilSubstitutionOffered(scn);
        return SubstitutionOffered(scn);
    }

    @Test
    public void ItIsTheFutureYouSeeSubstitutesDestinyOncePerTurn() {
        var scn = GetScenario();
        Complete(scn);
        assertFalse(OfferedAgainForBattleDestiny(scn));
    }

    @Test
    public void ItIsTheFutureYouSeeSubstitutesDestinyTwicePerTurnWithAtPeace() {
        var scn = GetScenario();
        Complete(scn);
        scn.AttachCardsTo(scn.GetLSCard("training"), scn.GetLSCard("atPeace"));
        assertTrue(OfferedAgainForBattleDestiny(scn));
    }
}
