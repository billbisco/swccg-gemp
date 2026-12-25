package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_095_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                    put("droid", "3_1");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bane", "6_95");
                    put("helper", "1_194");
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
    public void BaneMalarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bane").getBlueprint();

        assertEquals("Bane Malar", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    /** Bane and an ally in a battle against the given characters, at the start of the battle. */
    private VirtualTableScenario StartBattle(int force, String... opponents) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bane"), scn.GetDSCard("helper"));
        for (String opponent : opponents)
            scn.MoveCardsToLocation(site, scn.GetLSCard(opponent));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(force);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    private float GetPower(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), card);
    }

    @Test
    public void BaneMalarMindscanTargetsOnlyOpponentsNonDroidCharacterOfLesserAbility() {
        var scn = StartBattle(5, "han", "luke", "droid");
        var bane = scn.GetDSCard("bane");
        //test1: ability 3 may be chosen, ability 4, droid and own character may not
        //test2: his power of 3 is added for 1 Force
        assertTrue(Offered(scn, VirtualTableScenario.DS, bane));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(bane, "Mindscan");
        assertEquals(1, scn.DSGetCardChoiceCount()); //test1
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(4, GetPower(scn, bane), scn.epsilon); //test2
        assertEquals(3, GetPower(scn, scn.GetLSCard("han")), scn.epsilon);
    }

    @Test
    public void BaneMalarMindscanAddsGameTextOnlyForRemainderOfBattle() {
        var scn = StartBattle(5, "han", "chewie");
        var bane = scn.GetDSCard("bane");
        //test1: 1 + 7 (Chewbacca's power with Han here) + 1 from Chewbacca's game text
        //test2: back to 1 after the battle
        assertTrue(Offered(scn, VirtualTableScenario.DS, bane));
        scn.DSUseCardAction(bane, "Mindscan");
        scn.DSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertEquals(9, GetPower(scn, bane), scn.epsilon); //test1
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.PassDamageSegmentActions();
        while (scn.AwaitingLSBattleDamagePayment())
            scn.LSPayBattleDamageFromReserveDeck();
        while (scn.AwaitingDSBattleDamagePayment())
            scn.DSPayBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(1, GetPower(scn, bane), scn.epsilon); //test2
    }

    @Test
    public void BaneMalarMindscanMayBeDeclined() {
        var scn = StartBattle(5, "han");
        var bane = scn.GetDSCard("bane");
        assertTrue(Offered(scn, VirtualTableScenario.DS, bane));
        scn.PassAllResponses();
        assertEquals(1, GetPower(scn, bane), scn.epsilon);
    }

    @Test
    public void BaneMalarMindscanNeedsForceAndTarget() {
        var poor = StartBattle(1, "han");
        assertFalse(Offered(poor, VirtualTableScenario.DS, poor.GetDSCard("bane")));
        var noTarget = StartBattle(5, "luke");
        assertFalse(Offered(noTarget, VirtualTableScenario.DS, noTarget.GetDSCard("bane")));
    }

    @Test
    public void BaneMalarIsImmuneToAttritionLessThanThree() {
        for (int destiny : new int[]{2, 3}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("bane"), scn.GetLSCard("luke"));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(destiny);
            scn.SkipToDamageSegment(true);
            scn.PassAllResponses();
            assertEquals(destiny, scn.GetUnpaidDSAttrition());
            assertEquals(destiny == 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("bane")) > destiny);
        }
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
