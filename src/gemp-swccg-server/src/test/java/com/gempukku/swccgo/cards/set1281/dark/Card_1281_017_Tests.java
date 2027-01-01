package com.gempukku.swccgo.cards.set1281.dark;

import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment (1281_17): the current (Legacy) card. */
public class Card_1281_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("sonic", "1281_17");
                    put("prison", "1_284");
                    put("assassin", "6_111");
                    put("guri", "10_41");
                    put("trooper", "1_194");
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

    /** PC website card list text (2012-07-21, PC-E1): the latest version under Bill's option (b). GEMP's earlier text was no published version. */
    @Test
    public void SonicBombardmentCurrentCardIsTheLatestText() {
        assertCurrentCard("1281_17", "Sonic Bombardment",
                "Once per game, ▲ a prison. OR Use 1 Force to ▲ a non-droid assassin (or slaver) of ability < 5. OR During battle involving an assassin, opponent's battle destiny draws are -1. OR Cancel opponent's attempt to modify the power of a starfighter piloted by your alien.");
    }

    @Test
    public void SonicBombardmentStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sonic").getBlueprint();

        assertEquals("Sonic Bombardment", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void readyToPlay(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("sonic"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("prison"), scn.GetDSCard("assassin"), scn.GetDSCard("guri"), scn.GetDSCard("trooper"));
    }


    @Test
    public void SonicBombardmentTakesAPrisonIntoHandOncePerGame() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var prison = scn.GetDSCard("prison");
        readyToPlay(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sonic, "Take a prison into hand");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(prison));
        scn.DSChooseCard(prison);
        scn.PassAllResponses();
        assertInHand(prison);
        assertInZone(Zone.USED_PILE, sonic);
        assertEquals(force, scn.GetDSForcePileCount());

        scn.MoveCardsToDSHand(sonic);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(sonic, "Take an assassin or slaver into hand"));
        assertFalse(scn.DSCardPlayAvailable(sonic, "Take a prison into hand"));
    }

    @Test
    public void SonicBombardmentTakesANonDroidAssassinOfAbilityLessThanFiveForOneForce() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var assassin = scn.GetDSCard("assassin");
        readyToPlay(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sonic, "Take an assassin or slaver into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //not Guri (a droid)
        scn.DSChooseCard(assassin);
        scn.PassAllResponses();
        assertInHand(assassin);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void SonicBombardmentMakesOpponentsBattleDestinyDrawsMinusOneWithAnAssassinInBattle() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var assassin = scn.GetDSCard("assassin");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, assassin, obi);
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(sonic, "Affect opponent's battle destiny draws");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void SonicBombardmentCannotAffectBattleDestinyWithoutAnAssassinInBattle() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var trooper = scn.GetDSCard("trooper");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, obi);
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.DSCardPlayAvailable(sonic, "Take a prison into hand"));
        assertFalse(scn.DSCardPlayAvailable(sonic, "Affect opponent's battle destiny draws"));
    }

    private VirtualTableScenario GetSpaceScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("precise", "7_99");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                }},
                new HashMap<>() {{
                    put("sonic", "1281_17");
                    put("custom", "1_306");
                    put("dengar", "4_100");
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

    private void StartSpaceBattle(VirtualTableScenario scn, PhysicalCardImpl pilot, PhysicalCardImpl... otherStarships) {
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
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
    }

    @Test
    public void SonicBombardmentCancelsOpponentsAttemptToModifyPowerOfAStarfighterPilotedByYourAlien() {
        //test1: power is not reduced
        //test2: Sonic Bombardment is a Used Interrupt
        //test3: Precise Hit was still played
        var scn = GetSpaceScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");

        StartSpaceBattle(scn, scn.GetDSCard("dengar"));
        int power = scn.GetPower(custom);
        OpponentPlaysPreciseHit(scn, custom);
        scn.DSPlayCard(sonic, "Cancel attempt to modify power");
        scn.PassAllResponses();

        assertEquals(power, scn.GetPower(custom)); //test1
        assertInZone(Zone.USED_PILE, sonic); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("precise")); //test3
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
