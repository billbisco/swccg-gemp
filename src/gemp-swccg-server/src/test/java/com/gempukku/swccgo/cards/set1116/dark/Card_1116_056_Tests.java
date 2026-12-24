package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.*;

public class Card_1116_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
                    // Existing Legacy exclusion is a secondary fixture: no original card excludes a capital ship in place.
                    put("tactics", "1230_102"); put("red5", "2_71"); put("red2", "2_70"); put("han", "1_11");
                    put("corvette", "1_140"); put("corvette2", "1_140"); put("luke", "1_19"); put("cannon", "1_159"); put("belIblis", "1291_43");
                }},
                new HashMap<>() {{
                    put("katana", "1116_56");
                    put("dreadnaught", "106_13");
                    put("other", "106_13");
                    put("devastator", "1_301");
                }}, 40, 40, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KatanaStatsIconsKeywordsAndCapacityMatchPrintedShip() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("katana").getBlueprint();
        assertEquals("Katana", bp.getTitle());
        assertEquals("Introduced during the Clone Wars. 600 meters long. Some have cargo space converted to TIE hangar bays. Still used to maintain an Imperial presence in the Outer Rim.", bp.getLore());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(6, bp.getDeployCost(), scn.epsilon);
        assertEquals(5, bp.getPower(), scn.epsilon);
        assertEquals(4, bp.getArmor(), scn.epsilon);
        assertNull(bp.getManeuver());
        assertEquals(3, bp.getHyperspeed(), scn.epsilon);
        assertEquals(6, bp.getForfeit(), scn.epsilon);
        assertEquals(3, bp.getPilotCapacity());
        assertEquals(6, bp.getPassengerCapacity());
        assertEquals(4, bp.getStarfighterOrTIECapacity());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.STARSHIP)));
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>(List.of(ModelType.DREADNAUGHT_CLASS_HEAVY_CRUISER)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>(List.of(Keyword.SHIP_DOCKING_CAPABILITY)));
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.STARSHIP, Icon.PREMIUM,
                Icon.PILOT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK)));
    }

    @Test
    public void KatanaDeploysPilotedToSystemForSixForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(scn.GetDSCard("katana"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("katana"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("katana"));
        assertEquals(force - 6, scn.GetDSForcePileCount());
        assertEquals(3, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetDSCard("katana"), true), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isPiloted(scn.gameState(), scn.GetDSCard("katana"), false));
    }

    @Test
    public void KatanaCannotDeployWithOnlyFiveForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(scn.GetDSCard("katana"));
        scn.EnsureDSForcePile(5);
        while (scn.GetDSForcePileCount() > 5) scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSForcePile());
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertEquals(5, scn.GetDSForcePileCount());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("katana")));
    }

    private VirtualTableScenario Ready() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("katana"),
                scn.GetDSCard("dreadnaught"), scn.GetDSCard("devastator"));
        return scn;
    }

    @Test
    public void KatanaBoostsOnlyOtherFriendlyDreadnaughtsHere() {
        var scn = Ready();
        var dread = scn.GetDSCard("dreadnaught");
        assertEquals(6, scn.GetPower(dread));
        assertEquals(7, scn.GetForfeit(dread));
        assertTrue(scn.HasKeyword(dread, Keyword.HEROIC));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dread), scn.epsilon);
        assertEquals(5, scn.GetPower(scn.GetDSCard("katana")));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("katana")));
        assertFalse(scn.HasKeyword(scn.GetDSCard("katana"), Keyword.HEROIC));
        assertFalse(scn.HasKeyword(scn.GetDSCard("devastator"), Keyword.HEROIC));
    }

    @Test
    public void KatanaDoesNotBoostDreadnaughtAtAnotherSystemAndRestoresBonusOnReturn() {
        var scn = Ready();
        var dread = scn.GetDSCard("dreadnaught");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), dread);
        assertEquals(5, scn.GetPower(dread));
        assertEquals(5, scn.GetForfeit(dread));
        assertFalse(scn.HasKeyword(dread, Keyword.HEROIC));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dread), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dread);
        assertEquals(6, scn.GetPower(dread));
        assertTrue(scn.HasKeyword(dread, Keyword.HEROIC));
    }

    @Test
    public void KatanaDoesNotBoostAnOpponentsDreadnaught() {
        var scn = GetScenario();
        var dread = scn.GetDSCard("other");
        var belIblis = scn.GetLSCard("belIblis");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("katana"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), belIblis);
        scn.MoveCardsToTopOfDSLostPile(dread);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(belIblis, "Steal");
        scn.LSChooseCard(dread);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, dread);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dread);
        assertEquals(scn.LS, dread.getOwner());
        assertEquals(5, scn.GetPower(dread));
        assertEquals(5, scn.GetForfeit(dread));
        assertFalse(scn.HasKeyword(dread, Keyword.HEROIC));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dread), scn.epsilon);
    }

    @Test
    public void KatanaLeavingTableRemovesAllGrantedBonuses() {
        var scn = Ready();
        var dread = scn.GetDSCard("dreadnaught");
        scn.MoveCardsToDSHand(scn.GetDSCard("katana"));
        assertEquals(5, scn.GetPower(dread));
        assertEquals(5, scn.GetForfeit(dread));
        assertFalse(scn.HasKeyword(dread, Keyword.HEROIC));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dread), scn.epsilon);
    }

    @Test
    public void KatanaGrantedHeroicForcesWeaponToTargetDreadnaughtBeforeKatana() {
        var scn = WeaponReady();
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("dreadnaught")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("katana")));
    }

    @Test
    public void KatanaGrantedHeroicAddsOneWeaponDestinyAndHitsAtArmorBoundary() {
        var scn = WeaponReady();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("dreadnaught"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("dreadnaught").isHit());
    }

    private VirtualTableScenario WeaponReady() {
        var scn = Ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("devastator"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetLSCard("corvette"), scn.GetLSCard("cannon"));
        scn.EnsureLSForcePile(10);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("cannon"), "Fire"));
        return scn;
    }

    @Test
    public void KatanaAndFriendlyDreadnaughtIgnoreThreeAttritionInActualBattle() {
        var scn = BattleReady(3);
        assertEquals(3, scn.GetUnpaidDSAttrition());
        scn.SkipToPhase(Phase.MOVE);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("katana"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dreadnaught"));
    }

    @Test
    public void KatanaAndFriendlyDreadnaughtAreVulnerableAtFourAttrition() {
        var scn = BattleReady(4);
        assertEquals(4, scn.GetUnpaidDSAttrition());
        assertTrue(scn.AwaitingDSAttritionPayment());
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("katana")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dreadnaught")));
    }

    @Test
    public void KatanaExcludedFromBattleGivesNoBonusOrImmunityToOtherDreadnaughtInThatBattle() {
        // An excluded card's game text does not affect the battle, so the other Dreadnaught fights unboosted.
        var scn = BattleWithKatanaExcluded();
        var dreadnaught = scn.GetDSCard("dreadnaught");
        assertEquals(5, scn.GetPower(dreadnaught));
        assertFalse(scn.IsImmuneToAttrition(dreadnaught));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dreadnaught), scn.epsilon);
    }

    private VirtualTableScenario BattleWithKatanaExcluded() {
        var scn = Ready();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("devastator"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("red5"), scn.GetLSCard("red2"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetLSCard("red2"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("tactics"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PrepareLSDestiny(1);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("tactics"), "Draw destiny to exclude"));
        scn.LSPlayCardAndPassResponses(scn.GetLSCard("tactics"), "Draw destiny to exclude");
        scn.LSChooseCard(scn.GetDSCard("katana"));
        scn.PassAllResponses();
        assertFalse(scn.gameState().isParticipatingInBattle(scn.GetDSCard("katana")));
        assertTrue(scn.gameState().isParticipatingInBattle(scn.GetDSCard("dreadnaught")));
        assertAtLocation(system, scn.GetDSCard("katana"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("dreadnaught")));
        return scn;
    }

    private VirtualTableScenario BattleReady(int destiny) {
        return BattleReady(destiny, true);
    }

    @Test
    public void KatanaMustSatisfyExactlyFourAttritionWithoutOtherFriendlyShips() {
        var scn = BattleReady(4, false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals("1", scn.GetADParam(scn.DS, "min")[0]);
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("katana"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("katana"));
    }

    @Test
    public void KatanaBoostedForfeitPaysSevenOfActualBattleDamageAndAttrition() {
        var scn = BattleReady(7, true, true);
        int damage = scn.GetUnpaidDSBattleDamage();
        assertTrue(damage > 7);
        assertEquals(7, scn.GetUnpaidDSAttrition());
        assertEquals(7, scn.GetForfeit(scn.GetDSCard("dreadnaught")));
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("dreadnaught"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dreadnaught"));
        assertEquals(damage - 7, scn.GetUnpaidDSBattleDamage());
        assertEquals(0, scn.GetUnpaidDSAttrition());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("katana"));
    }

    private VirtualTableScenario BattleReady(int destiny, boolean otherDreadnaught) {
        return BattleReady(destiny, otherDreadnaught, false);
    }

    private VirtualTableScenario BattleReady(int destiny, boolean otherDreadnaught, boolean extraCorvette) {
        var scn = Ready();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("devastator"));
        if (!otherDreadnaught) scn.MoveCardsToDSHand(scn.GetDSCard("dreadnaught"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        if (extraCorvette) scn.MoveCardsToLocation(system, scn.GetLSCard("corvette2"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PrepareDSDestiny(0);
        scn.PrepareLSDestiny(destiny);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(destiny, scn.GetLSTotalDestiny());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        return scn;
    }
}
