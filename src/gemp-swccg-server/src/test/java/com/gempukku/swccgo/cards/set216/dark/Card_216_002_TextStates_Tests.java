package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.legacy.MissionTestSupport;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;

/** Alien Mob: original text (2021). */
public class Card_216_002_TextStates_Tests {
    @Test
    public void AlienMobOriginalText() {
        info("216_2o", "Printed", LocalDate.of(2021, 9, 3),
                "This card has your Rep's species. When deployed, may retrieve a Rep or place a Rep stacked on your Objective in Used Pile. Once per turn, if Fearless And Inventive on table and you just retrieved Force, may place top card of Used Pile on Force Pile.");
    }

    @Test
    public void AlienMobRetrievesARepWhenDeployed() {
        for (String id : new String[]{"216_2o", "216_2"}) {
            var scn = scenario("D:mob=" + id, "D:rep=2_104", "D:copy=2_104", "L:x=1_28");
            var mob = scn.GetDSCard("mob");
            scn.StartGame();
            scn.gameState().setRep(scn.DS, scn.GetDSCard("rep"));
            scn.MoveCardsToDSHand(mob);
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("copy"));
            toPhase(scn, scn.DS, Phase.DEPLOY, 8);
            scn.DSDeployCard(mob);
            scn.DSChooseCard(scn.GetDSStartingLocation());
            stepUntil(scn, () -> offered(scn, scn.DS, mob, "Retrieve") || scn.AwaitingLSDeployPhaseActions());
            assertEquals(id, id.endsWith("o"), offered(scn, scn.DS, mob, "Retrieve"));
            if (id.endsWith("o")) {
                scn.DSUseCardAction(mob, "Retrieve");
                stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
                assertEquals(Zone.USED_PILE, zone(scn.GetDSCard("copy")));
            }
        }
    }

    @Test
    public void AlienMobNeedsFearlessAndInventiveToPlaceTheTopUsedCardOnForcePile() {
        for (String id : new String[]{"216_2o", "216_2"}) {
            for (boolean fearless : new boolean[]{true, false}) {
                var scn = scenario("D:mob=" + id, "D:rep=2_104", "D:a=1_194", "D:b=1_194", "L:x=1_28");
                var mob = scn.GetDSCard("mob");
                scn.StartGame();
                scn.gameState().setRep(scn.DS, scn.GetDSCard("rep"));
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mob);
                if (fearless) {
                    // Stands in for the back of Court Of The Vile Gangster, which would flip back at once
                    MissionTestSupport.putOnTable(scn, 9601, scn.DS, new AbstractNormalEffect(Side.DARK, 3, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Fearless_And_Inventive, Uniqueness.UNIQUE, ExpansionSet.PREMIERE, Rarity.C1) {
                    });
                }
                scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("a"), scn.GetDSCard("b"));
                scn.SkipToPhase(Phase.CONTROL);
                var action = new TopLevelGameTextAction(mob, mob.getCardId());
                scn.DSExecuteAdHocEffect(mob, new RetrieveForceEffect(action, scn.DS, 1));
                stepUntil(scn, () -> offered(scn, scn.DS, mob, "Place top card") || scn.AwaitingLSControlPhaseActions());
                assertEquals(id + " " + fearless, !id.endsWith("o") || fearless, offered(scn, scn.DS, mob, "Place top card"));
            }
        }
    }
}
