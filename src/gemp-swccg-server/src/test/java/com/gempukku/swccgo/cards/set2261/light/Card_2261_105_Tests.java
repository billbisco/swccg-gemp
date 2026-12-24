package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Odin Nesloor & First Aid original version of 1261_105. */
public class Card_2261_105_Tests {
    private static final String TRANSPORT = "'Transport' characters";

    private VirtualTableScenario scenario() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of(
                "combo", "2261_105", "luke", "1_19", "leia", "1_17", "jungle", "1_137", "interior", "1_128")),
                new HashMap<>(Map.of("dining", "5_168", "vader", "1_168")),
                40, 40, StartingSetup.LSStartingLocation("5_80"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        return scn;
    }

    @Test public void OdinNesloorFirstAidFirstAidUsesTheExactFinalLegacyComboPrinting() {
        var scn = scenario(); var b = scn.GetLSCard("combo").getBlueprint();
        assertEquals("Odin Nesloor & First Aid", b.getTitle());
        assertEquals(4, b.getDestiny(), scn.epsilon); assertEquals(Side.LIGHT, b.getSide());
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness()); assertFalse(b.hasVirtualSuffix());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, b.getExpansionSet()); assertEquals(Rarity.V, b.getRarity());
        assertEquals(CardSubtype.USED, b.getCardSubtype());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.INTERRUPT)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.INTERRUPT, Icon.CORUSCANT, Icon.EPISODE_I, Icon.LEGACY_BLOCK_6)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>());
    }

    private VirtualTableScenario transport(String destination, int destiny, boolean both, boolean fund) {
        var scn = scenario(); var source = scn.GetLSStartingLocation();
        var first = scn.GetLSCard("luke"); var second = scn.GetLSCard("leia");
        var opposing = scn.GetDSCard("vader");
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetLSCard("interior"));
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.MoveCardsToLocation(source, first, second, opposing);
        var combo = scn.GetLSCard("combo");
        scn.MoveCardsToLSHand(combo); scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains(TRANSPORT)));
        scn.SkipToPhase(Phase.MOVE);
        if (fund) scn.EnsureLSForcePile(5);
        else scn.LSUseForceCheat(scn.GetLSForcePileCount());
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(combo, TRANSPORT);
        scn.LSChooseCard(source);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("dining")));
        scn.LSChooseCard(scn.GetLSCard(destination));
        assertFalse(scn.LSHasCardChoiceAvailable(opposing));
        if (both) scn.LSChooseCards(first, second); else scn.LSChooseCard(first);
        scn.PassAllResponses(); scn.PassDestinyDrawResponses();
        return scn;
    }

    private void resolve(VirtualTableScenario scn, boolean pay) {
        assertTrue(scn.LSDecisionAvailable("transport"));
        if (pay) scn.LSChooseYes(); else scn.LSChooseNo();
        scn.PassForceUseResponses(); scn.PassAllResponses();
    }

    @Test public void OdinNesloorFirstAidPaysActualDestinyToTransportBothFromAnInteriorSiteToAnExteriorSite() {
        var scn = transport("jungle", 2, true, true);
        int before = scn.GetLSForcePileCount();
        resolve(scn, true);
        assertEquals(before - 2, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetLSCard("jungle"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("combo")));
    }

    @Test public void OdinNesloorFirstAidZeroDestinyMayTransportOneForFreeToAnInteriorBattleground() {
        var scn = transport("interior", 0, false, true);
        int before = scn.GetLSForcePileCount();
        resolve(scn, true);
        assertEquals(before, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetLSCard("interior"), scn.GetLSCard("luke"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("combo")));
    }

    @Test public void OdinNesloorFirstAidDecliningAnAffordableTransportMakesOnlyTheInterruptLost() {
        var scn = transport("jungle", 2, true, true);
        int before = scn.GetLSForcePileCount();
        resolve(scn, false);
        assertEquals(before, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("combo")));
    }

    @Test public void OdinNesloorFirstAidAnUnaffordableTransportMakesTheInterruptLostWithoutMovingAnyone() {
        var scn = transport("jungle", 2, false, false);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("combo")));
    }

    // ---- Mode 1: restore forfeit just reduced to 0 ----
    private static final String RESTORE = "Restore";
    private static final String CANCEL_OPERATE = "Cancel attempt to 'operate'";

    private VirtualTableScenario combat() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of(
                "combo", "2261_105", "luke", "1_19", "leia", "1_17")),
                new HashMap<>(Map.of("vaderpw", "108_006", "vader", "1_168", "saber", "1_324",
                        "sense", "1_267", "evazan", "1_172")),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        return scn;
    }

    private boolean lsHas(VirtualTableScenario scn, String text) {
        return scn.LSGetDecision() != null && scn.GetLSAvailableActions().stream().anyMatch(x -> x != null && x.contains(text));
    }

    private boolean dsHas(VirtualTableScenario scn, String text) {
        return scn.DSGetDecision() != null && scn.GetDSAvailableActions().stream().anyMatch(x -> x != null && x.contains(text));
    }

    /** Passes response windows until the condition holds (or no more response windows remain). */
    private void passUntil(VirtualTableScenario scn, java.util.function.BooleanSupplier ready) {
        for (int i = 0; i < 40 && !ready.getAsBoolean(); i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null) return;
            String text = decision.getText().toLowerCase();
            if (!text.contains("response") && !text.contains("optional") && !text.contains("required")) return;
            scn.PlayerPass(scn.LSGetDecision() != null ? scn.LS : scn.DS);
        }
    }

    /** DS battles at the LS site with the given shooter and fires the given weapon at Leia (destiny 6 + 6 hits). */
    private VirtualTableScenario hitLeia(boolean permanentWeapon, int lsForce, boolean withEvazan) {
        var scn = combat();
        var site = scn.GetLSStartingLocation();
        var leia = scn.GetLSCard("leia");
        var shooter = scn.GetDSCard(permanentWeapon ? "vaderpw" : "vader");
        scn.MoveCardsToLocation(site, leia, scn.GetLSCard("luke"), shooter);
        if (withEvazan) scn.MoveCardsToLocation(site, scn.GetDSCard("evazan"));
        if (!permanentWeapon) scn.AttachCardsTo(shooter, scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToDSTurn(Phase.BATTLE);
        assertFalse(lsHas(scn, RESTORE));
        scn.EnsureDSForcePile(6);
        if (lsForce > scn.GetLSForcePileCount()) scn.EnsureLSForcePile(lsForce);
        else scn.LSUseForceCheat(scn.GetLSForcePileCount() - lsForce);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        var weapon = permanentWeapon ? shooter : scn.GetDSCard("saber");
        assertTrue(scn.GetDSAvailableActions().toString(), scn.DSCardActionAvailable(weapon, "Fire"));
        scn.DSUseCardAction(weapon, "Fire");
        scn.DSChooseCard(leia);
        return scn;
    }

    private void restoreLeia(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        passUntil(scn, () -> lsHas(scn, RESTORE));
        assertTrue(leia.isHit());
        assertEquals(0, scn.GetForfeit(leia), scn.epsilon);
        assertTrue(scn.GetLSAvailableActions().toString(), scn.LSCardPlayAvailable(scn.GetLSCard("combo"), RESTORE));
        scn.LSPlayCard(scn.GetLSCard("combo"), RESTORE);
        scn.LSChooseCard(leia);
    }

    private boolean dsSenseOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 12; i++) {
            if (scn.DSGetDecision() != null && scn.DSCardPlayAvailable(scn.GetDSCard("sense"))) return true;
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().toLowerCase().contains("response")) return false;
            scn.PlayerPass(scn.LSGetDecision() != null ? scn.LS : scn.DS);
        }
        return false;
    }

    @Test public void OdinNesloorFirstAidPermanentWeaponForfeitReductionIsRestoredForFreeAndImmuneToSense() {
        var scn = hitLeia(true, 3, false);
        var leia = scn.GetLSCard("leia");
        restoreLeia(scn);
        int force = scn.GetLSForcePileCount();
        assertFalse(dsSenseOffered(scn));
        scn.PassAllResponses();
        assertEquals("free when reduced by a [Permanent Weapon] weapon", force, scn.GetLSForcePileCount());
        assertEquals(leia.getBlueprint().getForfeit(), scn.GetForfeit(leia), scn.epsilon);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("combo")));
    }

    @Test public void OdinNesloorFirstAidWeaponCardForfeitReductionCostsOneForceToRestore() {
        var scn = hitLeia(false, 3, false);
        var leia = scn.GetLSCard("leia");
        int force = scn.GetLSForcePileCount();
        restoreLeia(scn);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(leia.getBlueprint().getForfeit(), scn.GetForfeit(leia), scn.epsilon);
    }

    @Test public void OdinNesloorFirstAidWeaponCardForfeitReductionIsNotRestorableWithoutForce() {
        var scn = hitLeia(false, 0, false);
        var leia = scn.GetLSCard("leia");
        passUntil(scn, () -> lsHas(scn, RESTORE));
        assertTrue(leia.isHit());
        assertEquals(0, scn.GetForfeit(leia), scn.epsilon);
        assertFalse(lsHas(scn, RESTORE));
    }

    @Test public void OdinNesloorFirstAidPermanentWeaponForfeitReductionIsRestorableWithoutForce() {
        var scn = hitLeia(true, 0, false);
        restoreLeia(scn);
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("leia").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetLSCard("leia")), scn.epsilon);
    }

    // ---- Mode 2: cancel an attempt to 'operate' ----

    private boolean operable(VirtualTableScenario scn, String cardKey) {
        return scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), scn.GetLSCard(cardKey), scn.GetDSCard("evazan"),
                Set.of(TargetingReason.TO_BE_OPERATED_ON));
    }

    private VirtualTableScenario evazanOperatesOnLeia() {
        var scn = hitLeia(true, 3, true);
        passUntil(scn, () -> dsHas(scn, "'Operate'"));
        assertTrue(scn.GetDSAvailableActions().toString(), dsHas(scn, "'Operate'"));
        scn.DSUseCardAction(scn.GetDSCard("evazan"), "'Operate'");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        return scn;
    }

    @Test public void OdinNesloorFirstAidCancelsEvazansAttemptToOperateAndProtectsOnlyThatCharacter() {
        var scn = evazanOperatesOnLeia();
        var leia = scn.GetLSCard("leia");
        passUntil(scn, () -> lsHas(scn, CANCEL_OPERATE));
        assertTrue(scn.GetLSAvailableActions().toString(), scn.LSCardPlayAvailable(scn.GetLSCard("combo"), CANCEL_OPERATE));
        assertTrue(operable(scn, "leia"));
        scn.LSPlayCard(scn.GetLSCard("combo"), CANCEL_OPERATE);
        scn.PassAllResponses();
        assertTrue(leia.getZone().isInPlay());
        assertFalse(operable(scn, "leia"));
        assertTrue(operable(scn, "luke"));
        // Protection is specific to 'operate': Leia may still be targeted for other reasons.
        assertTrue(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), leia, scn.GetDSCard("evazan"),
                Set.of(TargetingReason.TO_BE_LOST)));
    }

    @Test public void OdinNesloorFirstAidEvazansOperateLosesThePatientWhenNotCanceled() {
        var scn = evazanOperatesOnLeia();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("leia")));
    }

    @Test public void OdinNesloorFirstAidCancelOperateIsNotOfferedOutsideAnOperateAttempt() {
        var scn = hitLeia(true, 3, false);
        for (int i = 0; i < 40; i++) {
            assertFalse(lsHas(scn, CANCEL_OPERATE));
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().toLowerCase().contains("response")) break;
            scn.PlayerPass(scn.LSGetDecision() != null ? scn.LS : scn.DS);
        }
    }

    // ---- Mode 2 against your own Corporal Delevar (V) ----

    private VirtualTableScenario delevarScenario() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of(
                "combo", "2261_105", "delevar", "208_4", "han", "1_11")),
                new HashMap<>(Map.of("vader", "1_168")),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        return scn;
    }

    private boolean delevarMayOperateOn(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), scn.GetLSCard("han"), scn.GetLSCard("delevar"),
                Set.of(TargetingReason.TO_BE_OPERATED_ON));
    }

    @Test public void OdinNesloorFirstAidCancelsYourOwnDelevarsOperateAndHeMayNotTargetThatCharacterUntilOpponentsNextTurn() {
        var scn = delevarScenario();
        var site = scn.GetLSStartingLocation();
        var delevar = scn.GetLSCard("delevar"); var han = scn.GetLSCard("han"); var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, delevar, han, vader);
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(vader, new com.gempukku.swccgo.logic.effects.DisarmCharacterEffect(
                new com.gempukku.swccgo.logic.actions.TopLevelGameTextAction(vader, scn.DS, vader.getCardId()), han, vader));
        scn.PassAllResponses();
        assertTrue(han.isDisarmed());
        if (scn.LSGetDecision() == null && scn.DSGetDecision() != null) scn.DSPass();
        assertTrue(scn.GetLSAvailableActions().toString(), scn.LSCardActionAvailable(delevar, "'Operate'"));
        scn.LSUseCardAction(delevar, "'Operate'");
        scn.LSChooseCard(han);
        passUntil(scn, () -> lsHas(scn, CANCEL_OPERATE));
        assertTrue(scn.GetLSAvailableActions().toString(), scn.LSCardPlayAvailable(scn.GetLSCard("combo"), CANCEL_OPERATE));
        scn.LSPlayCard(scn.GetLSCard("combo"), CANCEL_OPERATE);
        scn.PassAllResponses();
        assertTrue(han.isDisarmed());
        assertFalse(delevarMayOperateOn(scn));
        // LS's own next turn: Delevar's once-per-turn 'operate' is available again, but Han may not be targeted.
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(han.isDisarmed());
        assertFalse(delevarMayOperateOn(scn));
        assertFalse(scn.GetLSAvailableActions().toString(), scn.LSCardActionAvailable(delevar, "'Operate'"));
        // Protection ends at the start of the opponent's next turn.
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(delevarMayOperateOn(scn));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_105", "current", "1261_105")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OdinNesloorFirstAidIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_105", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "If your character's forfeit was just reduced to 0, use 1 Force (free if reduced by a [Permanent Weapon] weapon) to restore it to normal. (Immune to Sense.) OR Cancel an attempt to 'operate' on a character (who is also protected from any further attempts until start of opponent's next turn). OR During your move phase, target any or all of your characters at one site to 'transport' (relocate) to an exterior or battleground site. Draw destiny. Use that much Force to 'transport,' or place this Interrupt in Lost Pile.");
    }
}
