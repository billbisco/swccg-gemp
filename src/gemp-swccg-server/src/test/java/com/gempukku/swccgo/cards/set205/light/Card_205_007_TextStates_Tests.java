package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Han, Chewie, And The Falcon (V): the 2018 and May 2020 texts. */
public class Card_205_007_TextStates_Tests {
    @Test
    public void HanChewieAndTheFalconOlderTextsAndStats() {
        var o = info("205_7o", "Printed", LocalDate.of(2018, 7, 8),
                "Permanent pilots are •Han and •Chewie, who provide total ability of 5. Attempts here to \"blow away\" any Death Star are +2. Immune to Come With Me, Lateral Damage, Life Debt, and attrition < 6.");
        assertEquals(5, o.getDeployCost(), 0.001);
        assertEquals(7, o.getPower(), 0.001);
        assertEquals(5, o.getManeuver(), 0.001);
        assertEquals(6, o.getHyperspeed(), 0.001);
        assertEquals(8, o.getForfeit(), 0.001);
        var o1 = info("205_7o1", "PC-E1", LocalDate.of(2020, 3, 22),
                "May add 2 passengers. Permanent pilots are •Han and •Chewie, who provide total ability of 5. While in battle, adds one destiny to total power. Immune to Come With Me, Life Debt, and attrition < 5.");
        assertEquals(6, o1.getDeployCost(), 0.001);
        assertEquals(8, o1.getPower(), 0.001);
        assertEquals(6, o1.getManeuver(), 0.001);
        assertEquals(7, o1.getHyperspeed(), 0.001);
    }

    @Test
    public void HanChewieAndTheFalconCapacityImmunityAndDestinyToPowerByText() {
        for (String id : new String[]{"205_7o", "205_7o1", "205_7"}) {
            var scn = scenario("L:falcon=" + id, "L:tibrin=6_87", "D:devastator=1_301");
            var falcon = scn.GetLSCard("falcon");
            var system = scn.GetLSCard("tibrin");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, falcon, scn.GetDSCard("devastator"));
            assertEquals(id, id.endsWith("o1") ? 2 : 0, scn.GetPassengerCapacity(falcon));
            assertEquals(id, id.endsWith("o1") ? 5 : 6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), falcon), 0.001);
            assertEquals(id, id.endsWith("o"), immune(scn, falcon, Title.Lateral_Damage));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(system);
            assertEquals(id, id.endsWith("o") ? 0 : 1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
        }
    }

    @Test
    public void HanChewieAndTheFalconAddsTwoToAttemptsToBlowAwayDeathStarHere() {
        for (String id : new String[]{"205_7o", "205_7"}) {
            var scn = scenario("L:falcon=" + id, "L:deathstar=7_117", "L:tibrin=6_87", "L:attack=2_42", "D:x=1_194");
            var falcon = scn.GetLSCard("falcon");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("deathstar"));
            scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
            scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), falcon);
            assertEquals(10, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), scn.GetLSCard("attack"), 10), 0.001);
            scn.MoveCardsToLocation(scn.GetLSCard("deathstar"), falcon);
            assertEquals(id, id.endsWith("o") ? 12 : 10, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), scn.GetLSCard("attack"), 10), 0.001);
        }
    }

    @Test
    public void HanChewieAndTheFalconAttackRunHereNeedsTwoLess() {
        // The lowest total of two destinies that 'blows away' Death Star with the Falcon as lead starfighter
        assertEquals(lowestDestinyThatBlowsAwayDeathStar("205_7") - 2, lowestDestinyThatBlowsAwayDeathStar("205_7o"));
    }

    private static int lowestDestinyThatBlowsAwayDeathStar(String id) {
        for (int total = 4; total <= 14; ++total) {
            var scn = scenario("L:falcon=" + id, "L:attackRun=2_42", "L:warRoom=1_139", "L:trench=2_62", "L:deathStar=7_117", "L:torpedoes=1_158", "D:x=1_194");
            var falcon = scn.GetLSCard("falcon");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
            scn.MoveLocationToTable(scn.GetLSCard("deathStar"));
            scn.MoveLocationToTable(scn.GetLSCard("trench"));
            scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("attackRun"));
            scn.MoveCardsToLocation(scn.GetLSCard("deathStar"), falcon);
            scn.AttachCardsTo(falcon, scn.GetLSCard("torpedoes"));
            scn.SkipToLSTurn(Phase.MOVE);
            scn.PrepareLSDestiny(total / 2);
            scn.PrepareLSDestiny(total - total / 2);
            scn.LSUseCardAction(scn.GetLSCard("attackRun"));
            scn.PassAllResponses();
            scn.LSExpectDecision("Choose provide cover action");
            scn.PassResponses("Choose provide cover action");
            scn.PassAllResponses();
            if (scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true)))
                return total;
        }
        throw new AssertionError("Death Star was never 'blown away'");
    }

    @Test
    public void HanChewieAndTheFalconAttemptToBlowAwayDeathStarIIHereIsPlusTwo() {
        // Destiny + 3 (highest ability of the permanent pilots) + 1 (Reactor Core) has to be more than 8
        for (int destiny = 1; destiny <= 6; ++destiny) {
            assertEquals("printed, destiny " + destiny, destiny + 3 + 1 + 2 > 8, blowsAwayDeathStarII("205_7o", destiny));
            assertEquals("current, destiny " + destiny, destiny + 3 + 1 > 8, blowsAwayDeathStarII("205_7", destiny));
        }
    }

    private static boolean blowsAwayDeathStarII(String id, int destiny) {
        var scn = scenario("L:falcon=" + id, "D:operational=9_135", "D:deathStarII=9_142", "D:reactor=9_146", "D:capacitors=9_143", "D:endor=8_157");
        var falcon = scn.GetLSCard("falcon");
        var operational = scn.GetDSCard("operational");
        scn.StartGame();
        for (String location : new String[]{"endor", "deathStarII", "capacitors", "reactor"})
            scn.MoveLocationToTable(scn.GetDSCard(location));
        scn.AttachCardsTo(scn.GetDSCard("reactor"), operational);
        scn.MoveCardsToLocation(scn.GetDSCard("reactor"), falcon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(operational, "Attempt to 'blow away' Death Star II");
        // the starfighter, then its permanent pilot
        for (int i = 0; i < 2; ++i) {
            if (selectable(scn, scn.LS, falcon))
                scn.LSChooseCard(falcon);
        }
        // If it succeeds, starships there may first escape
        stepUntil(scn, () -> scn.LSDecisionAvailable("Choose starship to move") || scn.GetDecidingPlayer().equals(scn.DS) && scn.AwaitingDSControlPhaseActions());
        return scn.LSDecisionAvailable("Choose starship to move");
    }
}
