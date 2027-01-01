package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Jabba The Hutt (V): the first published text (200_84o) against today's card (200_84). */
public class Card_200_084_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        return table(cards("luke=1_19", "blaster=1_152"), cards("jabba=" + id, "boss=6_98", "vigo=10_53", "storm=1_194", "chamber=6_162", "scum=6_149", "crumb=6_122"));
    }

    @Test
    public void JabbaTheHuttOriginalText() {
        var card = identity("200_84o", "Printed", "While with your alien leader, Jabba is immune to attrition and may not be targeted by Interrupts or weapons. May [download] one Scum And Villainy. During battle, may use 1 Force to double the power of one other non-[Maintenance] alien present.",
                Icon.ALIEN, Icon.JABBAS_PALACE, Icon.VIRTUAL_SET_0);
        characterStats(card, 4, 3, 4, 7);
    }

    @Test
    public void JabbaTheHuttOriginalIsImmuneToAttritionAndNotTargetedByWeaponsWhileWithYourAlienLeader() {
        for (String companion : List.of("boss", "storm")) {
            var scn = start("200_84o");
            boolean leader = Filters.alien_leader.accepts(scn.game(), scn.GetDSCard(companion));
            assertEquals(companion.equals("boss"), leader);
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"), scn.GetDSCard(companion), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
            assertEquals(leader, querying(scn).hasAnyImmunityToAttrition(scn.gameState(), scn.GetDSCard("jabba")));
            stepTo(scn, LS, Phase.BATTLE);
            scn.LSActivateForceCheat(3);
            scn.LSInitiateBattle(site);
            passUntil(scn, LS, scn.GetLSCard("blaster"), "Fire");
            scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
            for (int i = 0; i < 10 && !mayChoose(scn, LS, scn.GetDSCard(companion)); i++) step(scn);
            assertEquals(!leader, mayChoose(scn, LS, scn.GetDSCard("jabba")));
        }
    }

    @Test
    public void JabbaTheHuttOriginalDeploysScumAndVillainyFromAnywhereAndHasNoImmunityOfHisOwn() {
        for (String id : List.of("200_84o", "200_84")) {
            var scn = start(id);
            scn.MoveLocationToTable(scn.GetDSCard("chamber"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(id.endsWith("o"), scn.DSCardActionAvailable(scn.GetDSCard("jabba"), "Deploy Scum"));
            if (id.endsWith("o")) {
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("scum"));
                scn.DSUseCardAction(scn.GetDSCard("jabba"), "Deploy Scum");
                pick(scn, DS, scn.GetDSCard("scum"));
                settle(scn);
                assertTrue(scn.GetDSCard("scum").getZone().isInPlay());
            }
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("jabba"));
            assertEquals(id.endsWith("o") ? 0 : 4, immunity(scn, scn.GetDSCard("jabba")), E);
        }
    }

    @Test
    public void JabbaTheHuttOriginalDoesNotRetrieveSalaciousCrumb() {
        for (String id : List.of("200_84o", "200_84")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("crumb"));
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(!id.endsWith("o"), scn.DSCardActionAvailable(scn.GetDSCard("jabba"), "OH-HO-HO!"));
        }
    }

    @Test
    public void JabbaTheHuttOriginalDoublesPowerOfAnotherAlienForOneForce() {
        var scn = start("200_84o");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("vigo"), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        int power = scn.GetPower(scn.GetDSCard("vigo")), force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("jabba"), "Double");
        pick(scn, DS, scn.GetDSCard("vigo"));
        scn.PassAllResponses();
        assertEquals(2 * power, scn.GetPower(scn.GetDSCard("vigo")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
