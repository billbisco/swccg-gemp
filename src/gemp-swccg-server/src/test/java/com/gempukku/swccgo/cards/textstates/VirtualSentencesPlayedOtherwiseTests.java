package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.NonBattlegroundModifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * "Card with ability" includes a starship or vehicle whose permanent pilot has ability (Advanced Rulebook, "Move away -
 * Example 3"), and sentences of cards that the game played otherwise than printed.
 */
public class VirtualSentencesPlayedOtherwiseTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    /** Dark Side initiates battle against Luke and this card; is Narrow Escape offered? */
    private VirtualTableScenario narrowEscape(String id, String other, boolean[] seen) {
        var scn = scenario("L:escape=" + id, "L:luke=1_19", "L:other=" + other, "L:dock=1_129", "D:vader=1_168", "D:camp=1_292");
        var dock = scn.GetLSCard("dock");
        scn.StartGame();
        scn.MoveLocationToTable(dock);
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(dock, scn.GetLSCard("luke"), scn.GetLSCard("other"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
        scn.EnsureLSForcePile(6);
        stepUntil(scn, scn::AwaitingDSBattlePhaseActions);
        scn.DSInitiateBattle(dock);
        stepUntil(scn, () -> {
            seen[0] = offered(scn, LS, scn.GetLSCard("escape"), "");
            return seen[0] || !scn.IsActiveBattle() || scn.AwaitingDSWeaponsSegmentActions();
        });
        return scn;
    }

    @Test
    public void NarrowEscapeAlsoMovesAVehicleWithAPermanentPilotAway() {
        for (String id : new String[]{"1_98", "1_98d", "15_107"}) {
            boolean[] seen = new boolean[1];
            var scn = narrowEscape(id, "3_69", seen);
            assertTrue(id, seen[0]);
            scn.LSPlayCard(scn.GetLSCard("escape"));
            stepUntil(scn, () -> scn.LSDecisionAvailable("Choose next card to move away"));
            assertTrue(id, scn.LSHasCardChoiceAvailable(scn.GetLSCard("other")));
            assertTrue(id, scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        }
    }

    @Test
    public void NarrowEscapeMayNotBeInitiatedWithALandedStarshipWithAPermanentPilot() {
        for (String id : new String[]{"1_98", "1_98d", "15_107"}) {
            boolean[] seen = new boolean[1];
            narrowEscape(id, "1_146", seen);
            assertFalse(id, seen[0]);
        }
        // printed text: "all your characters there"
        boolean[] seen = new boolean[1];
        narrowEscape("1_98o", "1_146", seen);
        assertTrue(seen[0]);
    }

    @Test
    public void OneBeautifulThingCountsAVehicleWithAPermanentPilot() {
        for (String id : new String[]{"2261_46", "601_92"}) {
            for (boolean vehicle : new boolean[]{false, true}) {
                var scn = scenario("L:luke=1_19", "D:card=" + id, "D:tarkin=1_179", "D:female=1_191", "D:scout=8_171");
                var site = scn.GetDSStartingLocation();
                scn.StartGame();
                scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tarkin"), scn.GetDSCard("female"));
                if (vehicle) scn.MoveCardsToLocation(site, scn.GetDSCard("scout"));
                scn.MoveCardsToDSHand(scn.GetDSCard("card"));
                toPhase(scn, DS, Phase.BATTLE, 5);
                scn.DSInitiateBattle(site);
                stepUntil(scn, scn::AwaitingDSWeaponsSegmentActions);
                assertEquals(id, !vehicle, offered(scn, DS, scn.GetDSCard("card"), "Add destiny to power"));
            }
        }
    }

    @Test
    public void TheMythrolAnswersAVehicleWithAPermanentPilot() {
        for (String id : new String[]{"8_171", "1_197"}) {
            boolean ability = id.equals("8_171");
            var scn = scenario("L:x=1_28", "D:card=" + id);
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            var mythrol = onTable(scn, LS, "200_16");
            scn.MoveCardsToLocation(site, mythrol);
            scn.gameState().flipCard(scn.game(), mythrol, true);
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
            toPhase(scn, DS, Phase.DEPLOY, 8);
            scn.EnsureLSForcePile(3);
            scn.DSDeployCard(scn.GetDSCard("card"));
            boolean[] seen = new boolean[1];
            stepUntil(scn, () -> {
                if (scn.DSHasCardChoiceAvailable(site)) scn.DSChooseCard(site);
                seen[0] |= offered(scn, LS, mythrol, "Place The Mythrol out of play");
                return seen[0] || scn.GetDSCard("card").getZone() == Zone.AT_LOCATION && scn.AwaitingLSDeployPhaseActions();
            });
            assertEquals(id, ability, seen[0]);
        }
    }

    @Test
    public void ThisDealIsGettingWorseKeepsEpisodeOneStarshipsWithPermanentPilotsFromDeploying() {
        for (boolean objective : new boolean[]{false, true}) {
            for (boolean flipped : new boolean[]{false, true}) {
                var scn = scenario("L:x=1_28", "D:ship=12_184", "D:system=1_289");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                if (objective) {
                    var deal = onTable(scn, DS, "226_12");
                    if (flipped) scn.gameState().flipCard(scn.game(), deal, true);
                }
                scn.MoveCardsToDSHand(scn.GetDSCard("ship"));
                toPhase(scn, DS, Phase.DEPLOY, 15);
                assertEquals(!objective, scn.DSDeployAvailable(scn.GetDSCard("ship")));
            }
        }
    }

    @Test
    public void BanthaHerdBonusEndsWithAVehicleWithAPermanentPilotThere() {
        for (boolean vehicle : new boolean[]{false, true}) {
            var scn = scenario("L:x=1_28", "D:herd=1108_27o", "D:tusken=1_196", "D:scout=8_171");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("tusken"));
            if (vehicle) scn.MoveCardsToLocation(site, scn.GetDSCard("scout"));
            float before = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, DS);
            scn.AttachCardsTo(site, scn.GetDSCard("herd"));
            assertEquals(before + (vehicle ? 0 : 2), scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, DS), 0);
        }
    }

    @Test
    public void GalacticDominationLimitsOnlyWhatYourCardsAdd() {
        var scn = scenario("L:luke=1_19", "D:domination=1271_25", "D:squadron=2_153", "D:vader=1_168", "D:tarkin=1_179", "D:system=1_289");
        var squadron = scn.GetDSCard("squadron");
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, squadron);
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, tarkin, luke);
        int power = scn.GetPower(squadron), forfeit = scn.GetForfeit(squadron), destiny = scn.GetDestiny(squadron);
        var filter = Filters.sameCardId(squadron);
        for (PhysicalCardImpl source : new PhysicalCardImpl[]{vader, tarkin}) { // yours: +4
            scn.ApplyAdHocModifier(new PowerModifier(source, filter, 2));
            scn.ApplyAdHocModifier(new ForfeitModifier(source, filter, 2));
            scn.ApplyAdHocModifier(new DestinyModifier(source, filter, 2));
        }
        scn.ApplyAdHocModifier(new PowerModifier(luke, filter, 1)); // opponent's: +1
        scn.ApplyAdHocModifier(new ForfeitModifier(luke, filter, 1));
        scn.ApplyAdHocModifier(new DestinyModifier(luke, filter, 1));
        assertEquals(power + 5, scn.GetPower(squadron));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("domination"));
        assertEquals(power + 3, scn.GetPower(squadron));
        assertEquals(forfeit + 3, scn.GetForfeit(squadron));
        assertEquals(destiny + 3, scn.GetDestiny(squadron));
    }

    @Test
    public void SecurityPrecautionsCancelsRevolutionThere() {
        for (String id : new String[]{"1104_45", "1104_45o"}) {
            for (boolean first : new boolean[]{false, true}) {
                var scn = scenario("L:revolution=1_62", "D:precautions=" + id, "D:trooper=1_194");
                var site = scn.GetDSStartingLocation();
                var revolution = scn.GetLSCard("revolution");
                scn.StartGame();
                scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
                if (first) { // Revolution is there already
                    scn.AttachCardsTo(site, revolution);
                    scn.AttachCardsTo(site, scn.GetDSCard("precautions"));
                    stepUntil(scn, () -> zone(revolution) == Zone.LOST_PILE || scn.GetCurrentPhase() == Phase.DEPLOY);
                } else {
                    scn.AttachCardsTo(site, scn.GetDSCard("precautions"));
                    scn.MoveCardsToLSHand(revolution);
                    toPhase(scn, LS, Phase.DEPLOY, 8);
                    scn.LSDeployCard(revolution);
                    scn.LSChooseCard(site);
                    stepUntil(scn, () -> zone(revolution) == Zone.LOST_PILE || scn.AwaitingDSDeployPhaseActions());
                }
                assertEquals(id, Zone.LOST_PILE, zone(revolution));
            }
        }
    }

    @Test
    public void SecurityPrecautionsKeepsDeployCostsUnmodifiedThere() {
        for (String id : new String[]{"1104_45", "1104_45o"}) {
            var scn = scenario("L:x=1_28", "D:precautions=" + id, "D:trooper=1_194", "D:tarkin=1_179", "D:far=1_292");
            var site = scn.GetDSStartingLocation();
            var tarkin = scn.GetDSCard("tarkin");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
            scn.AttachCardsTo(site, scn.GetDSCard("precautions"));
            scn.MoveCardsToDSHand(tarkin);
            float printed = tarkin.getBlueprint().getDeployCost();
            for (int change : new int[]{2, -3}) {
                scn.ApplyAdHocModifier(new DeployCostModifier(scn.GetDSCard("trooper"), Filters.sameCardId(tarkin), change));
                assertEquals(id, printed, cost(scn, tarkin, site), 0);
                assertNotEquals(id, printed, cost(scn, tarkin, scn.GetLSStartingLocation()), 0);
            }
        }
    }

    private float cost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, target, false, null, false, 0, null, false);
    }

    @Test
    public void YarnaFirstTextDeploysALocationOnlyWithTheObjective() {
        for (boolean objective : new boolean[]{false, true}) {
            var scn = scenario("L:yarna=1108_24o", "D:x=1_194");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("yarna"));
            if (objective) onTable(scn, LS, "112_1");
            toPhase(scn, LS, Phase.DEPLOY, 4);
            assertEquals(objective, offered(scn, LS, scn.GetLSCard("yarna"), "Deploy Tatooine battleground"));
        }
    }

    @Test
    public void AsteroidsFirstTextCountsNoFieldThatIsNoBattlegroundWhenThePhaseEnds() {
        for (String id : new String[]{"1105_1o", "1105_1"}) {
            var scn = scenario("L:asteroids=" + id, "L:hoth=3_55", "L:field=4_81", "L:x1=1_146", "D:x=1_194");
            var field = scn.GetLSCard("field");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("hoth"));
            scn.MoveLocationToTable(field);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("asteroids"));
            scn.MoveCardsToLocation(field, scn.GetLSCard("x1"));
            scn.ApplyAdHocModifier(new NonBattlegroundModifier(field, field));
            scn.SkipToLSTurn(Phase.CONTROL);
            int life = scn.GetDSLifeForceRemaining();
            scn.LSPass();
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.DEPLOY);
            assertEquals(id, life - (id.endsWith("o") ? 0 : 1), scn.GetDSLifeForceRemaining());
        }
    }

    @Test
    public void PadmeFirstTextCountsAlsoOpponentsSkywalkerAtABattleground() {
        for (String id : new String[]{"1111_13o", "1111_13"}) {
            for (boolean yours : new boolean[]{true, false}) {
                var scn = scenario("L:padme=" + id, "D:x=1_194");
                scn.StartGame();
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onTable(scn, yours ? LS : DS, "1_17"));
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("padme"));
                scn.SkipToPhase(Phase.DRAW);
                int life = scn.GetDSLifeForceRemaining();
                stepUntil(scn, () -> scn.GetCurrentPlayer().equals(LS));
                // current text: "for each Skywalker occupying a battleground"
                assertEquals(id, life - (yours || id.endsWith("o") ? 1 : 0), scn.GetDSLifeForceRemaining());
            }
        }
    }
}
