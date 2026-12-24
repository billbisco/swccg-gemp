package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sai'torr Kal Fas (V): the first published text (200_45o) against today's card (200_45). */
public class Card_200_045_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("fas=" + id, "luke=1_19", "luke2=1_19", "saber=5_90", "trooper=1_28", "blaster=1_152"), cards("storm=1_194"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("fas"));
        return scn;
    }

    @Test
    public void SaitorrKalFasOriginalText() {
        identity("200_45o", "Printed", "Deploy on table. During your deploy phase, if you just deployed a unique character, may [download] a matching weapon on that character. (Immune to Alter.)",
                Icon.EFFECT, Icon.VIRTUAL_SET_0);
    }

    @Test
    public void SaitorrKalFasOriginalDeploysMatchingWeaponOnUniqueCharacterJustDeployed() {
        //test1: offered when Luke deploys; test2: deployed on Luke; test3: only once each deploy phase, and not for a non-unique character
        var scn = start("200_45o");
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        stepTo(scn, LS, Phase.DEPLOY);
        String weapon = "saber";
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(weapon));
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        assertFalse(offeredUntil(scn, LS, scn.GetLSCard("fas"), "Deploy matching weapon", scn::AwaitingDSDeployPhaseActions)); //test3
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        assertTrue(offeredUntil(scn, LS, scn.GetLSCard("fas"), "Deploy matching weapon", scn::AwaitingDSDeployPhaseActions)); //test1
        scn.LSUseCardAction(scn.GetLSCard("fas"), "Deploy matching weapon");
        pick(scn, LS, scn.GetLSCard(weapon));
        stepUntil(scn, scn::AwaitingDSDeployPhaseActions);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard(weapon))); //test2
    }

    @Test
    public void SaitorrKalFasOriginalDoesNothingForCharacterAlreadyOnTable() {
        for (String id : List.of("200_45o", "200_45")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(8);
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(!id.endsWith("o"), scn.LSCardActionAvailable(scn.GetLSCard("fas")));
        }
    }
}
