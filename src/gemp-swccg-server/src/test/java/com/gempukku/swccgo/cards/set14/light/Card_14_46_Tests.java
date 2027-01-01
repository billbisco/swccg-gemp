package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_46_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("army", "14_46");
                    put("fambaa", "14_59");
                    put("plains", "12_79");
                    put("chambers", "14_49");
                    put("tarpals", "14_7");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("spy", "1_163");
                    put("dsblaster", "1_317");
                    put("warrior", "1_194");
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
    public void WesaGottaGrandArmyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("army").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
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
    public void WesaGottaGrandArmyTakesFambaaBattlePlainsOrBossNassChambersIntoHand() {
        var scn = GetScenario();
        var army = scn.GetLSCard("army");
        var fambaa = scn.GetLSCard("fambaa");
        var plains = scn.GetLSCard("plains");
        var chambers = scn.GetLSCard("chambers");
        var tarpals = scn.GetLSCard("tarpals");

        scn.StartGame();
        scn.MoveCardsToLSHand(army);
        scn.MoveCardsToBottomOfLSReserveDeck(fambaa, plains, chambers, tarpals);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(army, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(fambaa, plains, chambers));
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(plains);
        scn.PassAllResponses();
        assertInHand(plains);
        assertInZone(Zone.USED_PILE, army);
    }

    /** Dark Side fires a blaster at Luke and draws 5 for weapon destiny. */
    private void DSFiresAtLuke(VirtualTableScenario scn) {
        var army = scn.GetLSCard("army");
        var luke = scn.GetLSCard("luke");
        var dsblaster = scn.GetDSCard("dsblaster");
        var warrior = scn.GetDSCard("warrior");
        scn.MoveCardsToLSHand(army);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, warrior);
        scn.AttachCardsTo(warrior, dsblaster);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(dsblaster, "Fire");
        scn.DSChooseCard(luke);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(army));
    }

    @Test
    public void WesaGottaGrandArmySubtractsOneFromJustDrawnWeaponDestiny() {
        var scn = GetScenario();
        //test1: 5 - 1 does not exceed Luke's defense value of 4
        var army = scn.GetLSCard("army");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        DSFiresAtLuke(scn);
        scn.LSPlayCard(army, "Subtract 1");
        scn.PassAllResponses();
        assertFalse(luke.isHit()); //test1
        assertInZone(Zone.USED_PILE, army);
    }

    @Test
    public void WesaGottaGrandArmyMayDeclineToSubtractFromWeaponDestiny() {
        var scn = GetScenario();
        var army = scn.GetLSCard("army");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        DSFiresAtLuke(scn);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertInHand(army);
    }

    @Test
    public void WesaGottaGrandArmyMakesOpponentsUndercoverSpyWithYourGunganLost() {
        var scn = GetScenario();
        var army = scn.GetLSCard("army");
        var tarpals = scn.GetLSCard("tarpals");
        var spy = scn.GetDSCard("spy");

        scn.StartGame();
        scn.MoveCardsToLSHand(army);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy, tarpals);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(army, "undercover spy");
        scn.LSChooseCard(spy);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, spy, army);
    }

    @Test
    public void WesaGottaGrandArmyCannotTargetUndercoverSpyWithoutYourGungan() {
        var scn = GetScenario();
        var army = scn.GetLSCard("army");
        var luke = scn.GetLSCard("luke");
        var spy = scn.GetDSCard("spy");

        scn.StartGame();
        scn.MoveCardsToLSHand(army);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy, luke);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(army, "Take card into hand"));
        assertFalse(scn.LSCardPlayAvailable(army, "undercover spy"));
    }

    @Test
    public void WesaGottaGrandArmyCannotTargetSpyWhoIsNotUndercover() {
        var scn = GetScenario();
        var army = scn.GetLSCard("army");
        var tarpals = scn.GetLSCard("tarpals");
        var spy = scn.GetDSCard("spy");

        scn.StartGame();
        scn.MoveCardsToLSHand(army);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy, tarpals);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(army, "Take card into hand"));
        assertFalse(scn.LSCardPlayAvailable(army, "undercover spy"));
    }
}
