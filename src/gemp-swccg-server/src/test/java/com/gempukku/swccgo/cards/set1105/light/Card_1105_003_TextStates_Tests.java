package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Bron Burs (V), printed text of the slip: blaster rifle free on him, any weapon, docking bays. */
public class Card_1105_003_TextStates_Tests {
    @Test
    public void BronBursPrintedTextBlasterRifleDeploysFreeOnHimAndAnyWeaponGivesImmunity() {
        for (String id : new String[]{"1105_3o", "1105_3"}) {
            var scn = scenario("L:bron=" + id, "L:rifle=1_153", "L:pistol=1_152", "D:x=1_194");
            var bron = scn.GetLSCard("bron");
            var rifle = scn.GetLSCard("rifle");
            var pistol = scn.GetLSCard("pistol");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bron);
            scn.AttachCardsTo(bron, pistol);
            assertEquals(id, id.endsWith("o") ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bron), 0.001);
            scn.MoveCardsToLSHand(rifle, pistol);
            toPhase(scn, scn.LS, Phase.DEPLOY, 4);
            scn.LSPlayCard(rifle);
            stepUntil(scn, () -> selectable(scn, scn.LS, bron) || rifle.getAttachedTo() != null);
            if (rifle.getAttachedTo() == null)
                scn.LSChooseCard(bron);
            again(scn, scn.LS);
            assertTrue(scn.IsAttachedTo(bron, rifle));
            assertEquals(id, id.endsWith("o") ? 4 : 2, scn.GetLSForcePileCount());
        }
    }

    @Test
    public void BronBursPrintedTextCancelsDarkSideDockingBayTextExceptTransit() {
        for (String id : new String[]{"1105_3o", "1105_3"}) {
            // Death Star II: Docking Bay: "Your TIEs deploy -1 here. Your docking bay transit from here is free."
            // Death Star: Docking Bay 327 (Light): Dark Side text "Your docking bay transit from here requires 1 Force."
            var scn = scenario("L:bron=" + id, "D:free=9_145", "L:one=1_124", "D:trooper=1_194", "D:tie=1_304");
            var bron = scn.GetLSCard("bron");
            var free = scn.GetDSCard("free");
            var one = scn.GetLSCard("one");
            var trooper = scn.GetDSCard("trooper");
            var tie = scn.GetDSCard("tie");
            scn.StartGame();
            scn.MoveLocationToTable(free);
            scn.MoveLocationToTable(one);
            var mq = scn.game().getModifiersQuerying();
            float tieCost = mq.getDeployCost(scn.gameState(), tie, tie, free, false, null, false, 0, null, false);
            assertEquals(tie.getBlueprint().getDeployCost() - 1, tieCost, 0.001);
            scn.MoveCardsToLocation(free, bron);
            scn.SkipToPhase(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertEquals(id, original, free.isLocationGameTextCanceledForPlayer(scn.DS));
            assertFalse(free.isLocationGameTextCanceledForPlayer(scn.LS));
            assertEquals(id, tieCost + (original ? 1 : 0), mq.getDeployCost(scn.gameState(), tie, tie, free, false, null, false, 0, null, false), 0.001);
            assertEquals(0, mq.getDockingBayTransitCost(scn.gameState(), trooper, free, one, 0), 0.001);
            scn.MoveCardsToLocation(one, bron);
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.DEPLOY);
            assertEquals(id, original, one.isLocationGameTextCanceledForPlayer(scn.DS));
            assertEquals(1, mq.getDockingBayTransitCost(scn.gameState(), trooper, one, free, 0), 0.001);
        }
    }
}
