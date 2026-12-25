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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** A Jedi's Strength */
public class Card_4_075_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dagobah", "4_84"); // Dagobah
                    put("jungle", "4_86"); // Dagobah: Jungle
                    put("bog", "4_85"); // Dagobah: Bog Clearing
                    put("yoda", "4_2"); // Yoda
                    put("luke", "4_1"); // Son Of Skywalker
                    put("before", "4_77"); // Great Warrior
                    put("card", "4_75"); // A Jedi's Strength
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AJedisStrengthStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Jedi's Strength", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.JEDI_TEST);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_TEST_2);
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
    public void AJedisStrengthDeploysOnAnUnoccupiedDagobahSite() {
        var scn = GetDagobah();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("jungle")));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("bog")));
    }

    /** Luke's ability 5 + a draw of 7 + 2 by rule for the two Dagobah sites = 14. */
    @Test
    public void AJedisStrengthIsCompletedIfDestinyAndAbilityAreMoreThanThirteen() {
        var scn = Attempt(7);
        while (scn.GetCurrentDecision().getText().contains("ptional responses")) {
            if (scn.GetDecidingPlayer().equals(scn.LS) && scn.LSActionAvailable("Add 1 to destiny for each Dagobah site"))
                scn.LSUseCardAction(scn.GetLSCard("card"), "Add 1 to destiny");
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(5, scn.GetAbility(scn.GetLSCard("luke")));
        assertEquals(JediTestStatus.COMPLETED, scn.GetLSCard("card").getJediTestStatus());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
    }

    @Test
    public void AJedisStrengthFailsOtherwise() {
        var scn = Attempt(5);
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("card").getJediTestStatus() == JediTestStatus.COMPLETED);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jungle"), scn.GetLSCard("card")));
    }

    /** Five stormtroopers have a total ability of 5, six have 6. */
    @Test
    public void AJedisStrengthCompletedOpponentNeedsSixAbilityForBattleDestiny() {
        for (int troopers : new int[]{5, 6}) {
            var scn = GetDagobah();
            var luke = scn.GetLSCard("luke");
            int power = scn.GetPower(luke);
            scn.AttachCardsTo(luke, scn.GetLSCard("card"));
            Target(scn.GetLSCard("card"), scn.GetLSCard("yoda"), luke);
            scn.GetLSCard("card").setJediTestStatus(JediTestStatus.COMPLETED);
            assertEquals(power + 1, scn.GetPower(luke));
            var site = scn.GetDSStartingLocation();
            for (int i = 1; i <= troopers; ++i)
                scn.MoveCardsToLocation(site, scn.GetDSFiller(i));
            scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            assertEquals(troopers == 6 ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void AJedisStrengthOpponentMayRelocateItAtTheStartOfYourMovePhase() {
        var scn = GetDagobah();
        var card = scn.GetLSCard("card");
        scn.AttachCardsTo(scn.GetLSCard("jungle"), card);
        Target(card, scn.GetLSCard("yoda"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        ResponseSteps.passUntilOffered(scn, card);
        assertEquals(scn.DS, scn.GetDecidingPlayer());
        scn.DSUseCardAction(card);
        scn.DSChooseCard(scn.GetLSCard("bog"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bog"), card));
    }
}
