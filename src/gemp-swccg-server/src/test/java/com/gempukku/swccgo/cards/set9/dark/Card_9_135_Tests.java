package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** That Thing's Operational */
public class Card_9_135_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("missiles", "9_87"); // Concussion Missiles
                }},
                new HashMap<>() {{
                    put("operational", "9_135"); // That Thing's Operational
                    put("deathStarII", "9_142"); // Death Star II
                    put("reactor", "9_146"); // Death Star II: Reactor Core
                    put("capacitors", "9_143"); // Death Star II: Capacitors
                    put("endor", "8_157"); // Endor
                    put("tatooine", "1_289"); // Tatooine
                    put("mosEisley", "1_295"); // Tatooine: Mos Eisley
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThatThingsOperationalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operational").getBlueprint();

        assertEquals("That Thing's Operational", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Endor, Tatooine and Death Star II (orbiting the given system) with Reactor Core. */
    private VirtualTableScenario GetDeathStarScenario(String orbited, boolean operational) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStarII"));
        scn.GetDSCard("deathStarII").setSystemOrbited(orbited);
        scn.MoveLocationToTable(scn.GetDSCard("capacitors"));
        scn.MoveLocationToTable(scn.GetDSCard("reactor"));
        if (operational)
            scn.AttachCardsTo(scn.GetDSCard("reactor"), scn.GetDSCard("operational"));
        return scn;
    }

    @Test
    public void ThatThingsOperationalDeploysOnReactorCore() {
        var scn = GetDeathStarScenario("Endor", false);
        var operational = scn.GetDSCard("operational");
        scn.MoveCardsToDSHand(operational);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(operational);
        if (TK(29, scn.DSDecisionAvailable("Choose where to deploy"))) {
            assertEquals(1, scn.DSGetCardChoiceCount());
            scn.DSChooseCard(scn.GetDSCard("reactor"));
        }
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(scn.GetDSCard("reactor"), operational));
    }

    @Test
    public void ThatThingsOperationalMayNotDeployWithoutReactorCore() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("operational"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("operational")));
    }

    @Test
    public void ThatThingsOperationalLetsDeathStarIIMoveWithHyperspeedThree() {
        for (boolean operational : new boolean[]{false, true}) {
            var scn = GetDeathStarScenario("Endor", operational);
            var deathStarII = scn.GetDSCard("deathStarII");
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.MOVE);
            if (operational)
                assertEquals(3, scn.GetHyperspeed(deathStarII));

            assertTrue(scn.AwaitingDSMovePhaseActions());
            assertEquals(operational, scn.DSMoveAvailable(deathStarII));
            if (operational) {
                // Endor is at parsec 8, Tatooine at parsec 7
                scn.DSUseCardAction(deathStarII, "Move");
                scn.DSChooseOption("7");
                scn.DSChooseOption("Orbit Tatooine");
                scn.PassAllResponses();
                assertEquals(7, deathStarII.getParsec());
            }
        }
    }

    private VirtualTableScenario GetForceLossScenario(String orbited, boolean occupied, int sites) {
        var scn = GetDeathStarScenario(orbited, true);
        if (occupied) {
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetDSCard("tie2"));
        }
        if (sites >= 1)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        if (sites >= 2)
            scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"), scn.GetDSFiller(2));
        // a battleground site that is not related to the orbited system
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ThatThingsOperationalMakesOpponentLoseTwoPlusRelatedBattlegroundSitesOccupied() {
        for (int sites = 0; sites <= 2; ++sites) {
            var scn = GetForceLossScenario("Tatooine", true, sites);
            var operational = scn.GetDSCard("operational");
            int lost = scn.GetLSLostPileCount();
            assertTrue(scn.DSCardActionAvailable(operational, "lose " + (2 + sites) + " Force"));
            scn.DSUseCardAction(operational, "lose " + (2 + sites) + " Force");
            scn.PassAllResponses();
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + 2 + sites, scn.GetLSLostPileCount());

            // once per control phase
            scn.LSPass();
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertFalse(scn.DSCardActionAvailable(operational));
        }
    }

    @Test
    public void ThatThingsOperationalForceLossHappensAtEndOfControlPhaseIfNotUsed() {
        var scn = GetForceLossScenario("Tatooine", true, 1);
        int lost = scn.GetLSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 3, scn.GetLSLostPileCount());
    }

    @Test
    public void ThatThingsOperationalForceLossNeedsOccupiedSystemOtherThanEndor() {
        var unoccupied = GetForceLossScenario("Tatooine", false, 2);
        assertTrue(unoccupied.AwaitingDSControlPhaseActions());
        assertFalse(unoccupied.DSCardActionAvailable(unoccupied.GetDSCard("operational")));

        var endor = GetForceLossScenario("Endor", true, 0);
        assertTrue(endor.AwaitingDSControlPhaseActions());
        assertFalse(endor.DSCardActionAvailable(endor.GetDSCard("operational")));
    }

    private VirtualTableScenario GetAttackScenario(String weapon) {
        var scn = GetDeathStarScenario("Endor", true);
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetDSCard("reactor"), xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        if (weapon != null)
            scn.AttachCardsTo(xwing, scn.GetLSCard(weapon));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private void Attack(VirtualTableScenario scn, PhysicalCardImpl pilot, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetDSCard("operational"), "Attempt to 'blow away' Death Star II");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.LSChooseCard(pilot);
        scn.PassAllResponses();
    }

    /** Succeeded: the starships at Reactor Core may escape before Death Star II is blown away. */
    private boolean Succeeds(String weapon, String pilot, int destiny) {
        var scn = GetAttackScenario(weapon);
        Attack(scn, scn.GetLSCard(pilot), destiny);
        return scn.LSDecisionAvailable("Choose starship to move");
    }

    // Reactor Core itself adds 1 for the piloted starfighter that is there.

    @Test
    public void ThatThingsOperationalAttemptAddsPilotsAbilityAndNeedsMoreThanEight() {
        // Luke's ability 4 + 1
        assertFalse(Succeeds(null, "luke", 3));
        assertTrue(Succeeds(null, "luke", 4));
    }

    @Test
    public void ThatThingsOperationalAttemptMayUsePermanentPilotsAbility() {
        // the permanent pilot's ability 1 + 1
        assertFalse(Succeeds(null, "xwing", 6));
        assertTrue(Succeeds(null, "xwing", 7));
    }

    @Test
    public void ThatThingsOperationalAttemptAddsThreeIfArmedWithTorpedoesOrMissiles() {
        // Luke's ability 4 + 3 + 1
        assertFalse(Succeeds("torpedoes", "luke", 0));
        assertTrue(Succeeds("torpedoes", "luke", 1));
        assertFalse(Succeeds("missiles", "luke", 0));
        assertTrue(Succeeds("missiles", "luke", 1));
    }

    @Test
    public void ThatThingsOperationalAttemptIsOncePerOpponentsControlPhase() {
        var scn = GetAttackScenario(null);
        var operational = scn.GetDSCard("operational");
        Attack(scn, scn.GetLSCard("luke"), 3);
        assertFalse(scn.GetDSCard("deathStarII").isBlownAway());

        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(operational));

        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(operational));

        // not during Dark's control phase either
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(operational));
    }

    @Test
    public void ThatThingsOperationalAttemptNeedsStarfighterAtReactorCore() {
        var scn = GetDeathStarScenario("Endor", true);
        scn.MoveCardsToLocation(scn.GetDSCard("capacitors"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("operational")));
    }

    @Test
    public void ThatThingsOperationalSuccessfulAttemptLetsStarshipEscapeAndDoublesForceLoss() {
        var scn = GetAttackScenario(null);
        var xwing = scn.GetLSCard("xwing");
        int lost = scn.GetDSLostPileCount();
        Attack(scn, scn.GetLSCard("luke"), 4);
        while (scn.LSDecisionAvailable("Choose starship to move")) {
            scn.LSChooseCard(xwing);
            scn.PassAllResponses();
        }
        // twice (2 for each of the 4 Dark Side icons on Death Star II locations), and the two sectors and the Epic Event are lost
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        while (scn.DSDecisionAvailable("Lost Pile")) {
            scn.DSDecided(scn.DSGetADParamAsList("cardId").getFirst());
            scn.PassAllResponses();
        }

        assertTrue(scn.GetDSCard("deathStarII").isBlownAway());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("operational"));
        assertEquals(lost + 2 * (2 * 4) + 3, scn.GetDSLostPileCount());
        assertInZone(Zone.AT_LOCATION, xwing);
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 9_135 " + n + " " + b); return b; }
}
