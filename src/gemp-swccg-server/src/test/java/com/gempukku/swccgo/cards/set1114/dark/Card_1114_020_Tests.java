package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("cocky", "1_76");
                    put("antilles", "7_83");
                    put("wedge", "2_23");
                    put("redemption", "5_87");
                }},
                new HashMap<>() {{
                    put("yorr", "1114_20");
                    put("tie", "1_304");
                    put("black3", "1_300");
                    put("executor", "4_167");
                    put("system", "1_282");
                }},
                20,
                20,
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
    public void CaptainYorrStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yorr").getBlueprint();

        assertEquals("Captain Yorr", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.CAPTAIN)));
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void CaptainYorrAddsThreeToStarfighterAndTwoToAnythingElse() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var black3 = scn.GetDSCard("black3");
        var executor = scn.GetDSCard("executor");
        var yorr = scn.GetDSCard("yorr");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, black3, executor);
        int executorPower = scn.GetPower(executor);
        scn.BoardAsPilot(black3, yorr);
        assertEquals(4, scn.GetPower(black3));
        scn.MoveCardsToDSHand(yorr);
        scn.BoardAsPilot(executor, yorr);
        assertEquals(executorPower + 2, scn.GetPower(executor));
    }

    private VirtualTableScenario SpaceBattle(boolean yorrOnTable, boolean darkInitiates) {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var redemption = scn.GetLSCard("redemption");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, redemption, scn.GetDSCard("tie"));
        scn.BoardAsPilot(redemption, scn.GetLSCard("luke"), scn.GetLSCard("wedge"));
        if (yorrOnTable)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("yorr"));
        scn.MoveCardsToHand(scn.GetLSCard("cocky"), scn.GetLSCard("antilles"));
        if (darkInitiates)
            scn.SkipToDSTurn(Phase.BATTLE);
        else
            scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        return scn;
    }

    private VirtualTableScenario OpponentExcludesTie(boolean yorrOnTable) {
        var scn = SpaceBattle(yorrOnTable, false);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
        scn.LSPlayCard(scn.GetLSCard("antilles"), "xclude");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassCardPlayResponses();
        return scn;
    }

    @Test
    public void CaptainYorrMayHaveStarshipHitInsteadOfExcluded() {
        var scn = OpponentExcludesTie(true);
        scn.DSUseCardAction(scn.GetDSCard("yorr"), "'Hit'");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tie")));
        assertTrue(scn.GetDSCard("tie").isHit());
    }

    @Test
    public void CaptainYorrMayLetStarshipBeExcluded() {
        var scn = OpponentExcludesTie(true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("yorr"), "'Hit'"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle() && scn.IsParticipatingInBattle(scn.GetDSCard("tie")));
        assertFalse(scn.GetDSCard("tie").isHit());
    }

    private VirtualTableScenario OpponentMakesTieLost() {
        var scn = SpaceBattle(true, true);
        scn.DSInitiateBattle(scn.GetDSCard("system"));
        scn.LSPlayCard(scn.GetLSCard("cocky"), "TIE");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("yorr")));
        return scn;
    }

    @Test
    public void CaptainYorrMayHaveStarshipHitInsteadOfLost() {
        var scn = OpponentMakesTieLost();
        scn.DSUseCardAction(scn.GetDSCard("yorr"), "'Hit'");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("system"), scn.GetDSCard("tie"));
        assertTrue(scn.GetDSCard("tie").isHit());
    }

    @Test
    public void CaptainYorrMayLetStarshipBeLost() {
        var scn = OpponentMakesTieLost();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("yorr"), "'Hit'"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tie"));
    }

    @Test
    public void CaptainYorrDoesNotApplyToStarshipYouForfeit() {
        var scn = SpaceBattle(true, true);
        var tie = scn.GetDSCard("tie");
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(tie);
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("yorr")));
        assertInZone(Zone.LOST_PILE, tie);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("antilles", "7_83");
                    put("red9", "7_148");
                    put("red8", "7_147");
                    put("wedge", "2_23");
                    put("laser", "7_162");
                    put("pivot", "7_98");
                }},
                new HashMap<>() {{
                    put("yorr", "1114_20");
                    put("black3", "1_300");
                    put("ship", "1_301");
                    put("dantooine", "1_282");
                }},
                40, 40,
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
    public void CaptainYorrAddsTwoToPowerOfACapitalStarship() {
        var scn = GetScenarioWithOtherCards();
        var yorr = scn.GetDSCard("yorr");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship);
        int withoutYorr = scn.GetPower(ship);
        scn.BoardAsPilot(ship, yorr);
        assertEquals(withoutYorr + 2, scn.GetPower(ship));
    }
}
