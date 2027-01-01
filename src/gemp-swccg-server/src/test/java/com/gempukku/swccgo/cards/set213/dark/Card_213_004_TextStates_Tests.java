package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;

/** Dryden Vos: original text (2020). */
public class Card_213_004_TextStates_Tests {
    @Test
    public void DrydenVosOriginalTextAndDeployCost() {
        assertEquals(6, info("213_4o", "Printed", LocalDate.of(2020, 11, 9),
                "Deploys -2 if Maul on table. When deployed, may [download] a weapon on Vos. While armed and present at a site, opponent may not 'react' to or from here. Immune to attrition < 5 (< 3 if with Qi'ra).").getDeployCost(), 0.001);
    }

    @Test
    public void DrydenVosDeploysForLessWithMaulOnTable() {
        var scn = scenario("D:vos=213_4o", "D:maul=12_101", "L:x=1_28");
        var vos = scn.GetDSCard("vos");
        scn.StartGame();
        scn.MoveCardsToDSHand(vos);
        toPhase(scn, scn.DS, Phase.DEPLOY, 10);
        assertEquals(6, scn.GetDeployCost(vos));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        assertEquals(4, scn.GetDeployCost(vos));
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(vos);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        settle(scn);
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void DrydenVosArmedDrawsNoBattleDestinyOfHisOwn() {
        for (String id : new String[]{"213_4o", "213_4"}) {
            var scn = scenario("D:vos=" + id, "D:rifle=1_312", "L:luke=1_19");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("vos"), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetDSCard("vos"), scn.GetDSCard("rifle"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.SkipToPowerSegment();
            stepUntil(scn, () -> scn.DSDecisionAvailable("battle destiny?") || scn.LSDecisionAvailable("battle destiny?") || scn.IsReachedDamageSegment());
            assertEquals(id, !id.endsWith("o"), scn.DSDecisionAvailable("battle destiny?"));
        }
    }
}
