package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

public class Card_1115_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("yt", "1115_36");
            put("site", "1_133");
            put("boshek", "1_4");
            put("jedi", "1_21");
            put("luke", "1_19");
            put("corvette", "1_140");
            put("droid", "1_5");
        }}, new HashMap<>() {{ put("devastator", "1_301"); put("pilot", "1_164"); }}, 40, 40,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Yt1300StatsAreCorrect() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{ put("yt", "1115_36"); }},
                new HashMap<>() {{ put("trooper", "1_194"); }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        var card = scn.GetLSCard("yt").getBlueprint();
        assertEquals("YT-1300 Transport", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertNull(card.getArmor());
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
    }

    @Test
    public void Yt1300TransportDeploysWithPermanentPilotForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(scn.GetLSCard("yt"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("yt"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yt"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(1, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("yt"), true), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isPiloted(scn.gameState(), scn.GetLSCard("yt"), false));
    }

    @Test
    public void Yt1300TransportCannotDeployWithOnlyOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(scn.GetLSCard("yt"));
        scn.EnsureLSForcePile(1);
        while (scn.GetLSForcePileCount() > 1) scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSForcePile());
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertEquals(1, scn.GetLSForcePileCount());
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("yt")));
    }

    private VirtualTableScenario Ready() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yt"));
        return scn;
    }

    private void CheckBonus(VirtualTableScenario scn, boolean active) {
        var yt = scn.GetLSCard("yt");
        assertEquals(active ? 5 : 4, scn.GetForfeit(yt));
        assertEquals(active ? 4 : 3, scn.GetManeuver(yt));
        assertEquals(active ? 4 : 0,
                scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), yt), scn.epsilon);
    }

    @Test
    public void Yt1300TransportPermanentIndependentPilotQualifiesForAllBonuses() {
        CheckBonus(Ready(), true);
    }

    @Test
    public void Yt1300TransportAllowsAlienAbilityAtAnotherLocation() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("boshek"));
        CheckBonus(scn, true);
    }

    @Test
    public void Yt1300TransportAllowsJediAbilityAtAnotherLocation() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("jedi"));
        CheckBonus(scn, true);
    }

    @Test
    public void Yt1300TransportAllowsRebelPilotingIndependentStarship() {
        var scn = Ready();
        scn.BoardAsPilot(scn.GetLSCard("yt"), scn.GetLSCard("luke"));
        CheckBonus(scn, true);
    }

    @Test
    public void Yt1300TransportDoesNotAllowRebelPassengerOnIndependentStarship() {
        var scn = Ready();
        scn.BoardAsPassenger(scn.GetLSCard("yt"), scn.GetLSCard("luke"));
        CheckBonus(scn, false);
    }

    @Test
    public void Yt1300TransportDoesNotAllowRebelPilotingNonIndependentStarship() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        CheckBonus(scn, false);
    }

    @Test
    public void Yt1300TransportDoesNotAllowNonIndependentPermanentPilot() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("corvette"));
        CheckBonus(scn, false);
    }

    @Test
    public void Yt1300TransportLosesBonusesForRebelAbilityElsewhereAndRegainsThemWhenItLeaves() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("luke"));
        CheckBonus(scn, false);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        CheckBonus(scn, true);
    }

    @Test
    public void Yt1300TransportIgnoresOpponentsAbilityAndDroidsWithoutAbility() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator"));
        scn.BoardAsPassenger(scn.GetLSCard("yt"), scn.GetLSCard("droid"));
        CheckBonus(scn, true);
    }

    @Test
    public void Yt1300TransportIgnoresThreeAttritionInActualBattle() {
        var scn = BattleReady(3);
        assertEquals(3, scn.GetUnpaidLSAttrition());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToPhase(Phase.MOVE);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yt"));
    }

    @Test
    public void Yt1300TransportIsVulnerableAtExactlyFourAttrition() {
        var scn = BattleReady(4);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(4, scn.GetUnpaidLSAttrition());
        assertEquals("1", scn.GetADParam(scn.LS, "min")[0]);
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("yt"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("yt"));
    }

    @Test
    public void Yt1300TransportQualifiedForfeitPaysFiveOfActualBattleDamage() {
        var scn = BattleReady(4);
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 5);
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("yt")));
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("yt"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("yt"));
        assertEquals(damage - 5, scn.GetUnpaidLSBattleDamage());
        assertEquals(0, scn.GetUnpaidLSAttrition());
    }

    private VirtualTableScenario BattleReady(int destiny) {
        var scn = Ready();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("pilot"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(destiny);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(destiny, scn.GetDSTotalDestiny());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        return scn;
    }

    @Test
    public void Yt1300TransportStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yt").getBlueprint();

        assertEquals("YT-1300 Transport", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.ENDOR);
            add(Icon.INDEPENDENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.TRANSPORT_SHIP)));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }
}
