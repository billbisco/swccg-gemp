package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

/** Imperial Detention (Virtual Set D, former id 200_98): the first published text (702_200098o) against the last one (702_200098). */
public class Card_702_200098_TextStates_Tests extends ModernTextStateSupport {
    @Test
    public void ImperialDetentionOriginalText() {
        identity("702_200098o", "Printed", "Plays on table. For opponent to deploy a character, starship, or vehicle for free (except by that card's own game text), opponent must first use 2 Force.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
    }

    @Test
    public void ImperialDetentionOriginalLetsIMustBeAllowedToSpeakTargetAnyTatooineSite() {
        for (String id : List.of("702_200098o", "702_200098")) {
            var scn = table(cards("speak=200_41", "luke=1_19", "han=1_11"), cards("shield=" + id, "storm=1_194"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("speak"));
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            stepTo(scn, LS, Phase.CONTROL);
            scn.EnsureLSForcePile(5);
            stepTo(scn, LS, Phase.DEPLOY);
            scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("han"));
            scn.LSDeployCard(scn.GetLSCard("luke"));
            scn.LSChooseCard(scn.GetDSStartingLocation());
            assertEquals(id.endsWith("o"), offeredUntil(scn, LS, scn.GetLSCard("speak"), "Take card into hand", scn::AwaitingDSDeployPhaseActions));
        }
    }

    @Test
    public void ImperialDetentionOriginalCostsTwoForceForFreeDeployment() {
        for (boolean shield : new boolean[]{true, false}) {
            var scn = table(cards("luke=1_19"), cards("shield=702_200098o"));
            if (shield) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
            assertEquals(shield ? 2 : 0, querying(scn).getExtraForceRequiredToDeployToTarget(scn.gameState(), scn.GetLSCard("luke"), scn.GetLSStartingLocation(), null, null, true));
        }
    }
}
