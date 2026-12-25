package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** IG-88 (V), printed text of the slip: deploy 2, immunity by the highest ability at the site, no canceling of weapon destiny. */
public class Card_1105_040_TextStates_Tests {
    @Test
    public void IG88PrintedTextImmunityFollowsHighestAbilityAtSameSite() {
        for (String id : new String[]{"1105_40o", "1105_40"}) {
            var scn = scenario("D:ig88=" + id, "L:luke=1_19", "D:vader=1_168");
            var ig88 = scn.GetDSCard("ig88");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            boolean original = id.endsWith("o");
            assertEquals(id, original ? 2 : 4, scn.GetDeployCost(ig88));
            scn.MoveCardsToLocation(site, ig88);
            var mq = scn.game().getModifiersQuerying();
            assertEquals(id, original ? 0 : 5, mq.getImmunityToAttritionLessThan(scn.gameState(), ig88), 0.001);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
            assertEquals(id, original ? 4 : 5, mq.getImmunityToAttritionLessThan(scn.gameState(), ig88), 0.001);
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            assertEquals(id, original ? 6 : 5, mq.getImmunityToAttritionLessThan(scn.gameState(), ig88), 0.001);
        }
    }

    @Test
    public void IG88PrintedTextDefenseValueWhileEscortingAndImmunities() {
        for (String id : new String[]{"1105_40o", "1105_40"}) {
            var scn = scenario("D:ig88=" + id, "D:other=1220_9", "L:luke=1_19", "L:bolt=1_38", "L:threepio=1_5");
            var ig88 = scn.GetDSCard("ig88");
            var bolt = scn.GetLSCard("bolt");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, ig88, scn.GetLSCard("threepio"));
            boolean original = id.endsWith("o");
            for (String title : new String[]{"Ambush", "Wookiee Strangle", "Restraining Bolt"}) // assassin droids are immune to the bolt anyway
                assertEquals(id + " " + title, original || title.equals("Restraining Bolt"), immune(scn, ig88, title));
            int defense = scn.GetDefense(ig88);
            scn.CaptureCardWith(ig88, scn.GetLSCard("luke"));
            assertEquals(id, defense + (original ? 2 : 0), scn.GetDefense(ig88));
            // Restraining Bolt may be deployed on any other droid
            scn.MoveCardsToLSHand(bolt);
            toPhase(scn, scn.LS, Phase.DEPLOY, 6);
            scn.LSPlayCard(bolt);
            stepUntil(scn, () -> selectable(scn, scn.LS, scn.GetLSCard("threepio")) || zone(bolt) != Zone.HAND && zone(bolt) != Zone.VOID);
            assertFalse(id, selectable(scn, scn.LS, ig88));
        }
    }

    @Test
    public void IG88PrintedTextMayNotCancelWeaponDestinyTargetingHim() {
        for (String id : new String[]{"1105_40o", "1105_40"}) {
            var scn = scenario("D:ig88=" + id, "L:luke=1_19", "L:blaster=1_152");
            var ig88 = scn.GetDSCard("ig88");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, ig88, scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
            scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
            stepUntil(scn, () -> selectable(scn, scn.LS, ig88));
            scn.LSChooseCard(ig88);
            boolean[] mayCancel = new boolean[1];
            stepUntil(scn, () -> (mayCancel[0] |= offered(scn, scn.DS, ig88, "Cancel weapon destiny")) || scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(id, !id.endsWith("o"), mayCancel[0]);
        }
    }
}
