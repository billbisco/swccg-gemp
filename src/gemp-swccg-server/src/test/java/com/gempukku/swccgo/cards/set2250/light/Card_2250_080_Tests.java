package com.gempukku.swccgo.cards.set2250.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Bravo Fighter (V) original version of 1250_80. */
public class Card_2250_080_Tests {
    private static final String HIT = "Make a starship 'hit'";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("bravo", "2250_80");
            put("xwing", "1_146");
            put("corvette", "1_140");
            put("pilot", "2_23");
            put("artoo", "2_14");
            put("arfive", "2_15");
        }}, new HashMap<>() {{
            put("devastator", "1_301");
            put("tie", "1_304");
            put("motti", "1_164");
        }}, 40, 40, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BravoFighterStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("bravo").getBlueprint();
        assertEquals("Bravo Fighter", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals("Flown by an unknown pilot who likes to spin a lot. Played the deciding role in the attack against the Droid Control Ship.", bp.getLore());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(3, bp.getDeployCost(), scn.epsilon);
        assertEquals(3, bp.getPower(), scn.epsilon);
        assertEquals(5, bp.getManeuver(), scn.epsilon);
        assertNull(bp.getArmor());
        assertEquals(3, bp.getHyperspeed(), scn.epsilon);
        assertEquals(4, bp.getForfeit(), scn.epsilon);
        assertEquals(1, bp.getAstromechCapacity());
        assertEquals(0, bp.getPilotCapacity());
        assertEquals(0, bp.getPassengerCapacity());
        assertEquals(ExpansionSet.LEGACY, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.STARSHIP)));
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>(List.of(ModelType.N_1_STARFIGHTER)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>(List.of(Keyword.BRAVO_SQUADRON)));
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.STARSHIP, Icon.REPUBLIC, Icon.PILOT,
                Icon.NAV_COMPUTER, Icon.THEED_PALACE, Icon.EPISODE_I, Icon.LEGACY_BLOCK_5)));
    }

    @Test
    public void BravoFighterMayAddOneAstromechButNotTwo() {
        var scn = GetScenario();
        scn.StartGame();
        var bravo = scn.GetLSCard("bravo");
        var artoo = scn.GetLSCard("artoo");
        var arfive = scn.GetLSCard("arfive");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bravo);
        scn.MoveCardsToLSHand(artoo, arfive);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.LSDeployAvailable(artoo));
        assertTrue(scn.LSDeployAvailable(arfive));
        scn.LSDeployCard(artoo);
        scn.LSChooseCard(bravo);
        scn.PassAllResponses();
        assertEquals(bravo, artoo.getAttachedTo());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(arfive));
    }

    @Test
    public void BravoFighterPermanentPilotProvidesAbilityOfFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bravo"));
        assertEquals(4, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
    }

    /** Bravo Fighter in battle against Devastator (armor 6) at Tibrin, in the weapons segment. */
    private VirtualTableScenario Battle(boolean darkInitiates, boolean mottiPiloting) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("bravo"), scn.GetLSCard("xwing"), scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("pilot"));
        if (mottiPiloting) scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("motti"));
        else scn.BoardAsPassenger(scn.GetDSCard("devastator"), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
        scn.StartBattleAndSkipToWeaponsSegment(darkInitiates ? scn.DS : scn.LS, system);
        if (darkInitiates) scn.DSPass();
        return scn;
    }

    private void TargetWithDestiny(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("bravo"), HIT);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void BravoFighterMayTargetOnlyStarshipsInBattleWithNoCharacterPiloting() {
        var scn = Battle(false, false);
        scn.LSUseCardAction(scn.GetLSCard("bravo"), HIT);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("devastator"), scn.GetLSCard("xwing")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("corvette")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
    }

    @Test
    public void BravoFighterCannotTargetStarshipPilotedByCharacter() {
        var scn = Battle(false, true);
        scn.LSUseCardAction(scn.GetLSCard("bravo"), HIT);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("devastator")));
    }

    @Test
    public void BravoFighterHitsTargetWhenDestinyGreaterThanDefenseValue() {
        var scn = Battle(false, false);
        TargetWithDestiny(scn, scn.GetDSCard("devastator"), 7);
        assertTrue(scn.GetDSCard("devastator").isHit());
    }

    @Test
    public void BravoFighterMissesTargetWhenDestinyEqualsDefenseValue() {
        var scn = Battle(false, false);
        TargetWithDestiny(scn, scn.GetDSCard("devastator"), 6);
        assertFalse(scn.GetDSCard("devastator").isHit());
    }

    @Test
    public void BravoFighterMayTargetStarshipDuringBattleOpponentInitiated() {
        var scn = Battle(true, false);
        TargetWithDestiny(scn, scn.GetDSCard("devastator"), 7);
        assertTrue(scn.GetDSCard("devastator").isHit());
    }

    @Test
    public void BravoFighterMayTargetOnlyOncePerBattle() {
        var scn = Battle(false, false);
        TargetWithDestiny(scn, scn.GetDSCard("devastator"), 6);
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bravo"), HIT));
    }

    @Test
    public void BravoFighterCannotTargetOutsideBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bravo"), scn.GetDSCard("devastator"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bravo"), HIT));
    }

    @Test
    public void BravoFighterCannotTargetWhenBattleIsElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bravo"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard("devastator"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bravo"), HIT));
    }

    private VirtualTableScenario DamageSegment(int attrition) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("bravo"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("motti"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(system);
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(attrition);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(attrition, scn.GetDSTotalDestiny());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        return scn;
    }

    @Test
    public void BravoFighterSurvivesAttritionOfTwo() {
        var scn = DamageSegment(2);
        scn.SkipToPhase(Phase.MOVE);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bravo"));
    }

    @Test
    public void BravoFighterMustSatisfyAttritionOfThree() {
        var scn = DamageSegment(3);
        assertEquals(3, scn.GetUnpaidLSAttrition());
        assertEquals("1", scn.GetADParam(scn.LS, "min")[0]);
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("bravo"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("bravo"));
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2250_80", "current", "1250_80")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BravoFighterIdentityAndVersionInfo() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1250_80", "",
                LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21),
                "Permanent pilot provides ability of 4. May add 1 astromech. During battle, may target a starship with no character piloting. Draw destiny. If destiny > defense value, target hit. Immune to attrition < 3.");
    }



}
