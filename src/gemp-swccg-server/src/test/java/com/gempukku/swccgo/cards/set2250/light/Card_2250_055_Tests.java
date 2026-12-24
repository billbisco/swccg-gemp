package com.gempukku.swccgo.cards.set2250.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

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
import static org.junit.Assert.assertTrue;

/** Yoda, Great Warrior original version of 1250_55. */
public class Card_2250_055_Tests {
    private static final String CANCEL = "Cancel";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "2250_55");
                    put("chewie", "2_3"); // Chewbacca, a Wookiee
                    put("luke", "1_19");
                    put("quigon", "11_10"); // [Episode I] Jedi
                    put("obiwan", "1_21"); // Jedi without [Episode I]
                    put("hut", "4_89"); // Dagobah: Yoda's Hut (not a battleground)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("command", "9_137"); // Imperial Command, not [Immune to Sense]
                    put("veers", "3_87");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void YodaGreatWarriorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yoda").getBlueprint();
        assertEquals("Yoda, Great Warrior", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_5);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.YODA);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void YodaGreatWarriorDeploysOnlyToBattlegrounds() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLSHand(yoda);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(yoda));
        scn.LSDeployCard(yoda);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("hut")));
    }

    @Test
    public void YodaGreatWarriorPreventsYouDeployingEpisodeIJediOnly() {
        for (boolean yodaOnTable : List.of(false, true)) {
            var scn = GetScenario();
            scn.StartGame();
            if (yodaOnTable) {
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoda"));
            }
            scn.MoveCardsToLSHand(scn.GetLSCard("quigon"), scn.GetLSCard("obiwan"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(12);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(!yodaOnTable, scn.LSDeployAvailable(scn.GetLSCard("quigon")));
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("obiwan")));
        }
    }

    @Test
    public void YodaGreatWarriorPowerPlusThreeOnlyWhileDefendingABattle() {
        //test1: outside battle his power is 3
        //test2: Dark Side initiates a battle where he is: power 6
        //test3: Dark Side initiates a battle elsewhere: still 3
        //test4: Light Side initiates the battle: still 3
        var defending = yodaWithTrooper();
        assertEquals(3, defending.GetPower(defending.GetLSCard("yoda"))); //test1
        defending.EnsureDSForcePile(2);
        defending.SkipToDSTurn(Phase.BATTLE);
        defending.DSInitiateBattle(defending.GetLSStartingLocation());
        defending.PassAllResponses();
        assertEquals(6, defending.GetPower(defending.GetLSCard("yoda"))); //test2

        var elsewhere = yodaWithTrooper();
        elsewhere.MoveCardsToLocation(elsewhere.GetDSStartingLocation(), elsewhere.GetDSCard("vader"), elsewhere.GetLSCard("luke"));
        elsewhere.EnsureDSForcePile(2);
        elsewhere.SkipToDSTurn(Phase.BATTLE);
        elsewhere.DSInitiateBattle(elsewhere.GetDSStartingLocation());
        elsewhere.PassAllResponses();
        assertTrue(elsewhere.IsActiveBattle());
        assertEquals(3, elsewhere.GetPower(elsewhere.GetLSCard("yoda"))); //test3

        var attacking = yodaWithTrooper();
        attacking.SkipToLSTurn(Phase.BATTLE);
        attacking.EnsureLSForcePile(2);
        attacking.LSInitiateBattle(attacking.GetLSStartingLocation());
        attacking.PassAllResponses();
        assertTrue(attacking.IsActiveBattle());
        assertEquals(3, attacking.GetPower(attacking.GetLSCard("yoda"))); //test4
    }

    private VirtualTableScenario yodaWithTrooper() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoda"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        return scn;
    }

    @Test
    public void YodaGreatWarriorAddsOneBattleDestinyWhileWithAWookiee() {
        assertEquals(2, battleDestiniesDrawn("chewie", true));
        assertEquals(1, battleDestiniesDrawn("luke", true));
        assertEquals(1, battleDestiniesDrawn("chewie", false));
    }

    /** Light Side battles with Yoda and draws every battle destiny. The companion is with Yoda or at the other site. */
    private int battleDestiniesDrawn(String companion, boolean here) {
        var scn = yodaWithTrooper();
        scn.MoveCardsToLocation(here ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard(companion));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void YodaGreatWarriorIsImmuneToAttrition() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var yoda = scn.GetLSCard("yoda");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(site, yoda, vader);
        scn.EnsureDSForcePile(2);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        // Power 6 (Yoda is defending) against 6 and equal battle destiny: attrition for both, battle damage for neither
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(6); // Vader adds 1
        scn.SkipToDamageSegment(true);
        scn.PassDamageSegmentActions();
        assertEquals(0, scn.GetUnpaidLSBattleDamage());
        assertTrue(scn.GetUnpaidLSAttrition() > 0);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("to forfeit (if desired)"));
        scn.LSPass();
        assertAtLocation(site, yoda);
    }

    /** Dark Side plays the Interrupt during its control phase, with the given Light Side Force Pile. */
    private VirtualTableScenario interruptPlayed(int lightForce) {
        var scn = yodaWithTrooper();
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(lightForce);
        scn.DrainLSForcePileTo(lightForce);
        scn.DSPlayCard(scn.GetDSCard("command"));
        scn.DSPass();
        return scn;
    }

    @Test
    public void YodaGreatWarriorMayLoseTwoForceFromForcePileToCancelInterruptOncePerGame() {
        var scn = interruptPlayed(3);
        var yoda = scn.GetLSCard("yoda");
        int lost = scn.GetLSLostPileCount();
        //test1: the 2 Force come from Force Pile only
        //test2: the Interrupt is canceled
        //test3: once per game
        assertTrue(scn.LSCardActionAvailable(yoda, CANCEL));
        scn.LSUseCardAction(yoda, CANCEL);
        scn.PassAllResponses();
        for (int i = 0; i < 2; i++) {
            assertTrue(scn.AwaitingLSForceLossPayment());
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetTopOfLSReserveDeck())); //test1
            scn.LSPayForceLossFromForcePile();
            scn.PassAllResponses();
        }
        assertEquals(1, scn.GetLSForcePileCount()); //test1
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("command")); //test2
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("command"));
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(yoda, CANCEL)); //test3
    }

    @Test
    public void YodaGreatWarriorCannotCancelInterruptWithOneForceInForcePile() {
        var scn = interruptPlayed(1);
        assertEquals(1, scn.GetLSForcePileCount());
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("yoda"), CANCEL));
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2250_55", "current", "1250_55")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YodaGreatWarriorIdentityAndVersionInfo() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1250_55", "",
                LocalDate.of(2009, 12, 7), LocalDate.of(2009, 12, 9),
                "Deploys only to battlegrounds. Power +3 while defending a battle. You may not deploy [Episode I] Jedi. While with a Wookiee, adds one battle destiny. Once per game, may lose 2 Force from Force Pile to cancel a non-[Immune to Sense] Interrupt. Immune to attrition.");
    }



}
