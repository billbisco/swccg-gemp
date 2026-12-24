package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment (V) (Legacy Block 8.1, 1281_17 / 601_27); text per the Virtual Cards Master List (2014) and card image. */
public class Card_601_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sonic", "601_27");
                    put("prison", "1_284");
                    put("kithaba", "6_111");
                    put("slaver", "1281_4");
                    put("ig88", "4_101");
                    put("ventress", "221_8");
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
    public void SonicBombardmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sonic").getBlueprint();
        
        assertEquals("Sonic Bombardment", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SonicBombardmentVTextNamesAStarfighter() {
        var card = GetScenario().GetDSCard("sonic").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals("Once per game, ▲ a prison. OR Use 1 Force to ▲ a non-droid assassin (or slaver) of ability < 5. OR During battle involving an assassin, opponent's battle destiny draws are -1. OR Cancel opponent's attempt to modify the power of a starfighter piloted by your alien.", card.getGameText());
    }

    @Test
    public void SonicBombardmentVTakesAPrisonIntoHandForFreeOncePerGame() {
        //test1: only the prison may be chosen
        //test2: no Force is used, Interrupt is Used
        //test3: not again this game
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sonic, "Take a prison");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(prison);
        scn.PassAllResponses();
        assertInHand(prison);
        assertEquals(force, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, sonic); //test2

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(sonic, "Take a prison")); //test3
        assertTrue(scn.DSCardPlayAvailable(sonic, "Take an assassin")); //test3
    }

    @Test
    public void SonicBombardmentVUses1ForceToTakeANonDroidAssassinOrSlaverOfAbilityLessThan5() {
        //test1: assassin of ability 2 and slaver may be chosen
        //test2: droid assassin and assassin of ability 5 may not
        //test3: 1 Force used
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var kithaba = scn.GetDSCard("kithaba");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sonic, "Take an assassin");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test2
        assertTrue(scn.DSHasCardChoicesAvailable(kithaba, scn.GetDSCard("slaver"))); //test1
        scn.DSChooseCard(kithaba);
        scn.PassAllResponses();
        assertInHand(kithaba);
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test3
    }

    @Test
    public void SonicBombardmentVSubtracts1FromOpponentsBattleDestinyWhenAnAssassinIsInBattle() {
        //test1: opponent's battle destiny is -1
        //test2: your own is not
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var kithaba = scn.GetDSCard("kithaba");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, kithaba, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(sonic, "Affect");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny()); //test1
        assertEquals(4, scn.GetDSTotalDestiny()); //test2
    }

    @Test
    public void SonicBombardmentVMayNotAffectBattleDestinyWithoutAnAssassin() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(sonic, "Affect"));
    }

    private VirtualTableScenario GetSpaceScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("precise", "7_99");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                    put("pivot", "7_98");
                    put("attackPosition", "4_57");
                    put("ten", "1273_28");
                    put("bwing", "7_140");
                    put("torpedoes", "1_158");
                }},
                new HashMap<>() {{
                    put("sonic", "601_27");
                    put("custom", "1_306");
                    put("dengar", "4_100");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("devastator", "1_301");
                    put("buzzard", "222_11");
                    put("aplek", "222_2");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Your alien pilots Vader's Custom TIE against an X-wing armed with an X-wing Laser Cannon. Opponent has just played Precise Hit on "target". */
    private void OpponentPlaysPreciseHit(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.LSPlayUsedInterrupt(scn.GetLSCard("precise"));
        scn.LSChooseCard(scn.GetLSCard("cannon"));
        scn.LSChooseCard(target);
        scn.PassCardPlayResponses();
    }

    private void PrepareSpaceBattle(VirtualTableScenario scn, PhysicalCardImpl pilot, PhysicalCardImpl... otherStarships) {
        var system = scn.GetLSStartingLocation();
        var custom = scn.GetDSCard("custom");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("precise"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sonic"));
        scn.MoveCardsToLocation(system, xwing, custom);
        scn.MoveCardsToLocation(system, otherStarships);
        scn.BoardAsPilot(custom, pilot);
        scn.AttachCardsTo(xwing, scn.GetLSCard("cannon"));
    }

    private void StartSpaceBattle(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
    }

    @Test
    public void SonicBombardmentVCancelsOpponentsAttemptToModifyPowerOfAStarfighterPilotedByYourAlien() {
        //test1: power is not reduced
        //test2: Sonic Bombardment is a Used Interrupt
        //test3: Precise Hit was still played
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");

        PrepareSpaceBattle(scn, scn.GetDSCard("dengar"));
        StartSpaceBattle(scn);
        int power = scn.GetPower(custom);
        OpponentPlaysPreciseHit(scn, custom);
        scn.DSPlayCard(sonic, "Cancel attempt to modify power");
        scn.PassAllResponses();

        assertEquals(power, scn.GetPower(custom)); //test1
        assertInZone(Zone.USED_PILE, sonic); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("precise")); //test3
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void SonicBombardmentVMayLetThePowerBeModified() {
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");

        PrepareSpaceBattle(scn, scn.GetDSCard("dengar"));
        StartSpaceBattle(scn);
        int power = scn.GetPower(custom);
        OpponentPlaysPreciseHit(scn, custom);
        assertTrue(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(power - 4, scn.GetPower(custom));
        assertInHand(sonic);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
    }

    @Test
    public void SonicBombardmentVDoesNotProtectAStarfighterPilotedByANonAlien() {
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");

        PrepareSpaceBattle(scn, scn.GetDSCard("vader"));
        StartSpaceBattle(scn);
        int power = scn.GetPower(custom);
        OpponentPlaysPreciseHit(scn, custom);

        assertEquals(power - 4, scn.GetPower(custom));
        assertFalse(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
    }

    @Test
    public void SonicBombardmentVDoesNotProtectAnotherStarfighterInTheSameBattle() {
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var tie = scn.GetDSCard("tie");

        PrepareSpaceBattle(scn, scn.GetDSCard("dengar"), tie);
        StartSpaceBattle(scn);
        OpponentPlaysPreciseHit(scn, tie);

        assertEquals(0, scn.GetPower(tie));
        assertFalse(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
    }

    @Test
    public void SonicBombardmentVDoesNotProtectACapitalStarshipPilotedByYourAlien() {
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var devastator = scn.GetDSCard("devastator");

        PrepareSpaceBattle(scn, scn.GetDSCard("vader"), devastator);
        scn.BoardAsPilot(devastator, scn.GetDSCard("dengar"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        StartSpaceBattle(scn);
        int power = scn.GetPower(devastator);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("precise"));
        scn.LSChooseCard(scn.GetLSCard("torpedoes"));
        scn.LSChooseCard(devastator);
        scn.PassCardPlayResponses();

        assertEquals(power - 4, scn.GetPower(devastator));
        assertFalse(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
    }

    @Test
    public void SonicBombardmentVMayNotCancelAResetOfPower() {
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");
        var pivot = scn.GetLSCard("pivot");

        PrepareSpaceBattle(scn, scn.GetDSCard("dengar"));
        scn.MoveCardsToLSHand(pivot);
        StartSpaceBattle(scn);
        scn.LSPlayCard(pivot, "Reduce starship power to 0");
        scn.LSChooseCard(custom);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (scn.DSAnyDecisionsAvailable()) {
                assertFalse(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(0, scn.GetPower(custom));
    }

    @Test
    public void SonicBombardmentVCancelsAnAttemptToAddToPowerButNothingElse() {
        //test1: power is not increased
        //test2: the starfighter still is immune to attrition
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");
        var attackPosition = scn.GetLSCard("attackPosition");

        PrepareSpaceBattle(scn, scn.GetDSCard("dengar"));
        scn.MoveCardsToLSHand(attackPosition);
        StartSpaceBattle(scn);
        int power = scn.GetPower(custom);
        scn.LSPlayCard(attackPosition);
        scn.LSChooseCard(custom);
        scn.PassCardPlayResponses();
        scn.DSPlayCard(sonic, "Cancel attempt to modify power");
        scn.PassAllResponses();

        assertEquals(power, scn.GetPower(custom)); //test1
        assertTrue(scn.IsImmuneToAttrition(custom)); //test2
    }

    @Test
    public void SonicBombardmentVCancelsAnAttemptByOpponentsGameText() {
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");
        var bwing = scn.GetLSCard("bwing");
        var ten = scn.GetLSCard("ten");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.MoveCardsToLocation(system, bwing, custom);
        scn.BoardAsPilot(custom, scn.GetDSCard("dengar"));
        scn.BoardAsPilot(bwing, ten);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        int power = scn.GetPower(custom);
        scn.LSUseCardAction(ten, "Reduce power");
        scn.LSChooseCard(custom);
        scn.DSPlayCard(sonic, "Cancel attempt to modify power");
        scn.PassAllResponses();

        assertEquals(power, scn.GetPower(custom));
        assertInZone(Zone.USED_PILE, sonic);
    }

    @Test
    public void SonicBombardmentVMayNotCancelYourOwnAttempt() {
        //test1: never offered while your own card adds to the starfighter's power
        //test2: Night Buzzard's power is increased by the destiny number of the retrieved card
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var buzzard = scn.GetDSCard("buzzard");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToDSHand(sonic);
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), buzzard);
        scn.BoardAsPilot(buzzard, scn.GetDSCard("aplek"), scn.GetDSCard("dengar"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(5);
        int power = scn.GetPower(buzzard);
        scn.LSInitiateBattle(system);
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (scn.DSAnyDecisionsAvailable()) {
                assertFalse(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power")); //test1
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(power + 1, scn.GetPower(buzzard)); //test2
    }
}
