package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_261_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("sense", "1_109");
                    put("han", "1_11");
                    put("pistol", "1_154");
                }},
                new HashMap<>() {{
                    put("sacrifice", "7_261");
                    put("sacrifice2", "7_261");
                    put("tie", "1_304");
                    put("walker", "3_157");
                    put("vader", "1_168");
                    put("motti", "1_164");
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
    public void SacrificeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sacrifice").getBlueprint();

        assertEquals("Sacrifice", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side battles a lone Stormtrooper at the Marketplace; Dark Side takes battle damage. */
    private void BattleToDamageSegment(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, luke, han, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void SacrificeReducesBattleDamageByFiveForStarshipVehicleOrCharacterLostFromHand() {
        var scn = GetScenario();
        //test1: a starship, a vehicle or a character may be lost, not another card
        //test2: the damage is 5 less
        var sacrifice = scn.GetDSCard("sacrifice");
        var sacrifice2 = scn.GetDSCard("sacrifice2");
        var tie = scn.GetDSCard("tie");
        var walker = scn.GetDSCard("walker");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSHand(sacrifice, sacrifice2, tie, walker, vader);
        BattleToDamageSegment(scn);
        int damage = scn.GetUnpaidDSBattleDamage();
        assertTrue(damage > 5);
        scn.DSPlayCard(sacrifice, "Reduce battle damage by 5");
        assertTrue(scn.DSHasCardChoicesAvailable(tie, walker, vader)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(sacrifice2));
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, walker);
        assertEquals(damage - 5, scn.GetUnpaidDSBattleDamage()); //test2
    }

    @Test
    public void SacrificeMayNotReduceBattleDamageWithoutCardToLose() {
        var scn = GetScenario();
        var sacrifice = scn.GetDSCard("sacrifice");
        var sacrifice2 = scn.GetDSCard("sacrifice2");

        scn.StartGame();
        scn.MoveCardsToDSHand(sacrifice, sacrifice2);
        BattleToDamageSegment(scn);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void SacrificeIsImmuneToSense() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var sacrifice = scn.GetDSCard("sacrifice");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToDSHand(sacrifice, tie);
        scn.MoveCardsToLSHand(sense);
        BattleToDamageSegment(scn);
        scn.DSPlayCard(sacrifice, "Reduce battle damage by 5");
        assertInZone(Zone.LOST_PILE, tie);
        assertFalse(scn.LSCardPlayAvailable(sense));
    }

    @Test
    public void SacrificeRestoresForfeitOfYourCharacterJustReducedToZero() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var pistol = scn.GetLSCard("pistol");
        var sacrifice = scn.GetDSCard("sacrifice");
        var vader = scn.GetDSCard("vader");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(sacrifice);
        scn.MoveCardsToLocation(dsLocation, han, vader, motti);
        scn.AttachCardsTo(han, pistol);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        int forfeit = scn.GetForfeit(motti);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(pistol);
        scn.LSChooseCard(motti);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.GetDSAvailableActions().stream().anyMatch(x -> x.contains("forfeit to normal")));
        assertEquals(0, scn.GetForfeit(motti));
        scn.DSPlayCard(sacrifice, "forfeit to normal");
        scn.DSChooseCard(motti);
        scn.PassAllResponses();
        assertEquals(forfeit, scn.GetForfeit(motti));
        assertTrue(motti.isHit());
        assertInZone(Zone.USED_PILE, sacrifice);
    }
}
