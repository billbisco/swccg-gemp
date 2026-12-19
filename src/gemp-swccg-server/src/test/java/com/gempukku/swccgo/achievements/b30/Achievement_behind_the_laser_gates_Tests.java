package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Behind The Laser Gates (behind-the-laser-gates), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Jedi or Dark Jedi wins a duel or lightsaber combat at Naboo: Theed Palace Generator or Naboo:
 * Theed Palace Generator Core."
 * <p>
 * Naboo: Theed Palace Generator (13_76) and Naboo: Theed Palace Generator Core (13_77). Darth Maul (11_54: "During your
 * control phase may lose 1 Force to duel opponent's Jedi present. Both players draw 2 destiny. Loser is lost.") duels
 * Obi-Wan Kenobi, Jedi Knight (13_33). Lightsaber combat comes from the back of We'll Handle This / Duel Of The Fates
 * (13_46), put on the table flipped with its deploy text done; totals are destiny only, each player draws 2, the last
 * card stacked is drawn first.
 */
public class Achievement_behind_the_laser_gates_Tests {
    private static final String ID = "behind-the-laser-gates";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("obi", "13_33");
                }},
                new HashMap<>() {{
                    put("generator", "13_76");
                    put("core", "13_77");
                    put("maul", "11_54");
                    put("vader", "1_168");
                }});
        scn.StartGame();
        return scn;
    }

    /** Maul duels Obi-Wan at {@code site} in Dark's control phase: Dark draws 6 then 5, Light 0 then 1. Obi-Wan is lost. */
    private static void maulWinsADuelAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.MoveCardsToLocation(site, maul, obi);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(5), scn.GetDSDestiny(6));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));
        scn.DSUseCardAction(maul, "Duel a Jedi");
        scn.DSExpectDecision("Choose Jedi");
        scn.DSChooseCard(obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Control action or Pass");
        assertEquals(Zone.TOP_OF_LOST_PILE, obi.getZone());
        assertEquals(Zone.AT_LOCATION, maul.getZone());
    }

    @Test
    public void BehindTheLaserGatesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Behind The Laser Gates", row.name());
        assertEquals("Your Jedi or Dark Jedi wins a duel or lightsaber combat at Naboo: Theed Palace Generator or Naboo: Theed Palace Generator Core.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void MaulWinningADuelAtTheGeneratorEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var generator = scn.GetDSCard("generator");
        scn.MoveLocationToTable(generator);

        maulWinsADuelAt(scn, generator);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Naboo: Theed Palace Generator", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ObiWanWinningLightsaberCombatAtTheGeneratorCoreEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var core = scn.GetDSCard("core");
        var obi = scn.GetLSCard("obi");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(core);
        scn.MoveCardsToLocation(core, obi, vader);
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, "13_46");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.LS, true, false, false);
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        // Light draws 4 then 2 (6). Dark draws 3 then 2 (5).
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(2), scn.GetDSDestiny(3));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(2), scn.GetLSDestiny(4));

        scn.LSUseCardAction(objective, "Initiate lightsaber combat");
        scn.LSExpectDecision("Choose Jedi");
        scn.LSChooseCard(obi);
        scn.LSExpectDecision("Choose Dark Jedi");
        scn.LSChooseCard(vader);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Naboo: Theed Palace Generator Core", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MaulWinningADuelAtTheMarketplaceDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        maulWinsADuelAt(scn, scn.GetDSStartingLocation());

        awards.AssertNobodyEarned(ID);
    }
}
