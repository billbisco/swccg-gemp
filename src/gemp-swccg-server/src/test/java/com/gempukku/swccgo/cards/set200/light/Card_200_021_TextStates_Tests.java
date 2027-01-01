package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Luke Skywalker, Rebel Scout (V): the first published text (200_21o) against today's card (200_21). */
public class Card_200_021_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        return table(cards("luke=" + id, "forest=8_72", "blaster=1_152", "trooper=1_28", "lost=1_5", "ben=1_21"), cards("vader=1_168", "motti=1_164", "storm=1_194", "gun=1_317"));
    }

    @Test
    public void LukeSkywalkerRebelScoutOriginalTextAndStats() {
        var card = identity("200_21o", "Printed", "[Pilot] 2. Deploys -2 to a forest. Luke's weapon destiny draws are +1. At same site, opponent must first use 1 Force to fire a weapon. During opponent's draw phase, if alone on Endor, may retrieve 1 Force. Immune to attrition < 5.",
                Icon.REBEL, Icon.REFLECTIONS_II, Icon.PILOT, Icon.WARRIOR, Icon.DEATH_STAR_II, Icon.VIRTUAL_SET_0);
        characterStats(card, 6, 6, 6, 7);
        characterStats(LIBRARY.getSwccgoCardBlueprint("200_21"), 6, 6, 6, 9);
    }

    @Test
    public void LukeSkywalkerRebelScoutOriginalDeploysTwoLessToForest() {
        for (String id : List.of("200_21o", "200_21")) {
            var scn = start(id);
            scn.MoveLocationToTable(scn.GetLSCard("forest"));
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(7);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(scn.GetLSCard("luke"));
            scn.LSChooseCard(scn.GetLSCard("forest"));
            scn.PassAllResponses();
            assertEquals(id.endsWith("o") ? 4 : 6, force - scn.GetLSForcePileCount());
        }
    }

    @Test
    public void LukeSkywalkerRebelScoutOriginalRetrievesOneForceInOpponentsDrawPhaseIfAloneOnEndor() {
        //test1: alone on Endor; test2: with another; test3: elsewhere; test4: today's card
        for (int test = 1; test <= 4; test++) {
            var scn = start(test == 4 ? "200_21" : "200_21o");
            scn.MoveLocationToTable(scn.GetLSCard("forest"));
            scn.MoveCardsToLocation(test == 3 ? scn.GetLSStartingLocation() : scn.GetLSCard("forest"), scn.GetLSCard("luke"));
            if (test == 2) scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("trooper"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
            stepTo(scn, DS, Phase.DRAW);
            scn.DSPass();
            assertEquals(test == 1, scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Retrieve 1 Force"));
            if (test != 1) continue;
            scn.LSUseCardAction(scn.GetLSCard("luke"), "Retrieve 1 Force");
            scn.PassAllResponses();
            assertEquals(0, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void LukeSkywalkerRebelScoutOriginalHasFixedPowerAndImmunity() {
        for (String id : List.of("200_21o", "200_21")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            assertEquals(id.endsWith("o") ? 6 : 7, scn.GetPower(scn.GetLSCard("luke")));
            assertEquals(id.endsWith("o") ? 5 : 6, immunity(scn, scn.GetLSCard("luke")), E);
        }
    }

    @Test
    public void LukeSkywalkerRebelScoutOriginalStillAddsOneToHisWeaponDestinyAndTaxesWeapons() {
        var scn = start("200_21o");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("motti"), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
        assertEquals(1, querying(scn).getExtraForceRequiredToFireWeapon(scn.gameState(), scn.GetDSCard("gun")));
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("motti").isHit()); //3 + 1 > 3
    }

    @Test
    public void LukeSkywalkerRebelScoutOriginalIsNotTakenIntoHandWhenDrawnForDestiny() {
        for (String id : List.of("200_21o", "200_21")) {
            var scn = start(id);
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("ben"), scn.GetDSCard("vader"));
            stepTo(scn, LS, Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"));
            assertEquals(!id.endsWith("o"), offeredUntil(scn, LS, scn.GetLSCard("luke"), "Take into hand",
                    () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle()));
        }
    }
}
