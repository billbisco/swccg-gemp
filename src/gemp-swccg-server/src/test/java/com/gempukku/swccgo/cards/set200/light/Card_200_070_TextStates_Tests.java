package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Han's Heavy Blaster Pistol (V): the first published text (200_70o) and the errata texts of 2020 (200_70o1) and 2024 (200_70o2) against today's card (200_70). */
public class Card_200_070_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        return table(cards("pistol=" + id, "han=1_11", "tk422=7_48", "beckett=213_42", "smuggler=2_3", "luke=1_19"),
                cards("vader=1_168", "tagge=1_178", "motti=1_164", "greedo=204_42", "storm=1_194", "gun=1_317", "mynock=4_110"));
    }

    @Test
    public void HansHeavyBlasterPistolOlderTexts() {
        identity("200_70o", "Printed", "Deploy on Han (except TK-422), even as a 'react.' May target a character or creature for free. Draw destiny. Target hit, its forfeit = 0, and opponent loses 1 Force if destiny +1 > defense value. Once during your control phase, may fire using 1 Force.",
                Icon.WEAPON, Icon.VIRTUAL_SET_0);
        identity("200_70o1", "PC-E1", "Deploy on Beckett or non-spy Han. May target a character. Draw destiny. Target hit, and its forfeit = 0, if destiny +2 > defense value. If on Han, may fire once during your control phase, and may place this weapon in Used Pile to cancel a weapon destiny targeting Han.",
                Icon.WEAPON, Icon.VIRTUAL_SET_0);
        identity("200_70o2", "PC-E3", "Deploy on Han or a smuggler. Greedo's gametext is canceled here. May target a character. Draw destiny. Target hit if destiny +2 > defense value. If hit by Han or Beckett, target's forfeit = 0. If on Han (unless Undercover), may fire once during your control phase.",
                Icon.WEAPON, Icon.VIRTUAL_SET_0);
    }

    private boolean deploysOn(String id, String character) {
        var scn = start(id);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("pistol"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        if (!scn.LSDeployAvailable(scn.GetLSCard("pistol"))) return false;
        scn.LSDeployCard(scn.GetLSCard("pistol"));
        pick(scn, LS, scn.GetLSCard(character));
        settle(scn);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(character), scn.GetLSCard("pistol")));
        return true;
    }

    @Test
    public void HansHeavyBlasterPistolOlderTextsDeployOnDifferentCharacters() {
        for (String id : List.of("200_70o", "200_70o1", "200_70o2", "200_70")) {
            assertTrue(deploysOn(id, "han"));
            assertEquals(id.equals("200_70o2"), deploysOn(id, "smuggler"));
            assertEquals(id.equals("200_70o1") || id.equals("200_70o2"), deploysOn(id, "beckett"));
            assertEquals(id.equals("200_70o2") || id.equals("200_70"), deploysOn(id, "tk422")); //a spy, and the exception of the first text
            assertFalse(deploysOn(id, "luke"));
        }
    }

    @Test
    public void HansHeavyBlasterPistolOriginalMayDeployAsAReact() {
        for (String id : List.of("200_70o", "200_70o1", "200_70")) {
            var scn = start(id);
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(scn.GetLSCard("pistol"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            assertEquals(id.equals("200_70o"), offeredUntil(scn, LS, scn.GetLSCard("pistol"), "react", () -> scn.IsActiveBattle() && scn.IsReachedPowerSegment()));
        }
    }

    /** Fires in battle at the target; reports whether it was hit. */
    private VirtualTableScenario fire(String id, String character, String target, int destiny) {
        var scn = start(id);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("tagge"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard("pistol"));
        stepTo(scn, LS, Phase.BATTLE);
        scn.LSInitiateBattle(site);
        passUntil(scn, LS, scn.GetLSCard("pistol"), "Fire");
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("pistol"), "Fire");
        pick(scn, LS, scn.GetDSCard(target));
        settle(scn);
        return scn;
    }

    @Test
    public void HansHeavyBlasterPistolOriginalAddsOneToDestinyAndCostsOpponentOneForce() {
        //test1: destiny 2 + 1 misses defense value 3, + 2 hits; test2: the hit costs opponent 1 Force only with the first text
        for (String id : List.of("200_70o", "200_70o1", "200_70o2")) {
            assertEquals(!id.equals("200_70o"), fire(id, "han", "tagge", 2).GetDSCard("tagge").isHit()); //test1
            var scn = fire(id, "han", "tagge", 3);
            assertTrue(scn.GetDSCard("tagge").isHit());
            assertEquals(0, scn.GetForfeit(scn.GetDSCard("tagge")));
            assertEquals(id.equals("200_70o") ? 1 : 0, scn.GetDSLostPileCount()); //test2
        }
    }

    @Test
    public void HansHeavyBlasterPistolDecember2024TextResetsForfeitOnlyIfHitByHanOrBeckett() {
        assertEquals(0, fire("200_70o2", "beckett", "tagge", 3).GetForfeit(fire("200_70o2", "beckett", "tagge", 3).GetDSCard("tagge")));
        var scn = fire("200_70o2", "smuggler", "tagge", 3);
        assertTrue(scn.GetDSCard("tagge").isHit());
        assertTrue(scn.GetForfeit(scn.GetDSCard("tagge")) > 0);
    }

    @Test
    public void HansHeavyBlasterPistolFiresInEachOfYourControlPhases() {
        //test1: first control phase; test2: once; test3: again next turn (today's card: once per game); test4: 1 Force only for the first text
        for (String id : List.of("200_70o", "200_70o1", "200_70o2", "200_70")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("tagge"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
            stepTo(scn, LS, Phase.CONTROL);
            int force = scn.GetLSForcePileCount();
            scn.PrepareLSDestiny(0);
            scn.LSUseCardAction(scn.GetLSCard("pistol"), "Fire"); //test1
            pick(scn, LS, scn.GetDSCard("tagge"));
            settle(scn);
            assertEquals(id.equals("200_70o") ? 1 : 0, force - scn.GetLSForcePileCount()); //test4
            stepTo(scn, LS, Phase.CONTROL);
            if (scn.GetLSTurnCount() == 1) assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("pistol"), "Fire")); //test2
            stepTo(scn, DS, Phase.CONTROL);
            stepTo(scn, LS, Phase.CONTROL);
            assertEquals(!id.equals("200_70"), scn.LSCardActionAvailable(scn.GetLSCard("pistol"), "Fire")); //test3
        }
    }

    @Test
    public void HansHeavyBlasterPistolFirstErrataCancelsWeaponDestinyTargetingHan() {
        for (String id : List.of("200_70o1", "200_70o2", "200_70o")) {
            var scn = start(id);
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
            scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
            stepTo(scn, DS, Phase.BATTLE);
            scn.DSActivateForceCheat(3);
            scn.DSInitiateBattle(site);
            passUntil(scn, DS, scn.GetDSCard("gun"), "Fire");
            scn.PrepareDSDestiny(7);
            scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
            pick(scn, DS, scn.GetLSCard("han"));
            boolean offered = offeredUntil(scn, LS, scn.GetLSCard("pistol"), "Cancel weapon destiny", () -> scn.GetLSCard("han").isHit());
            assertEquals(id.equals("200_70o1"), offered);
            if (!offered) continue;
            scn.LSUseCardAction(scn.GetLSCard("pistol"), "Cancel weapon destiny");
            settle(scn);
            assertFalse(scn.GetLSCard("han").isHit());
            assertInZone(Zone.USED_PILE, scn.GetLSCard("pistol"));
        }
    }

    @Test
    public void HansHeavyBlasterPistolGreedoAndBattleCancellation() {
        for (String id : List.of("200_70o", "200_70o1", "200_70o2", "200_70")) {
            var scn = start(id);
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("greedo"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
            stepTo(scn, LS, Phase.BATTLE);
            assertEquals(id.equals("200_70o2") || id.equals("200_70"), scn.GetDSCard("greedo").isGameTextCanceled());
            scn.LSInitiateBattle(site);
            assertEquals(id.equals("200_70"), querying(scn).mayNotCancelBattle(scn.gameState(), DS, site));
        }
    }
}
