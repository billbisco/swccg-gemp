package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Bodhi Rook: original text (2018). */
public class Card_206_001_TextStates_Tests {
    @Test
    public void BodhiRookOriginalText() {
        info("206_1o", "Printed", LocalDate.of(2018, 7, 8),
                "[Pilot] 2, 3: Rogue One or a stolen starship. May be deployed simultaneously with a piloted starship from hand to a system even without presence or Force icons. If about to be lost, your Rebel or Rebel starship at a related location may make a regular move.");
    }

    @Test
    public void BodhiRookDeploysWithAPilotedStarshipToASystemWithoutPresenceOrForceIcons() {
        for (String id : new String[]{"206_1o", "206_1"}) {
            // Corellian Corvette has a permanent pilot, so it is a piloted starship; Kuat has no Light Side icon
            var scn = scenario("L:bodhi=" + id, "L:corvette=1_140", "D:system=7_286", "D:x=1_194");
            var bodhi = scn.GetLSCard("bodhi");
            var corvette = scn.GetLSCard("corvette");
            var system = scn.GetDSCard("system");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLSHand(bodhi, corvette);
            toPhase(scn, scn.LS, Phase.DEPLOY, 10);
            assertEquals(0, scn.GetIconCount(system, Icon.LIGHT_FORCE));
            assertFalse(id, scn.LSCardPlayAvailable(corvette));
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.LSCardActionAvailable(bodhi, "Deploy with a starship"));
            if (original) {
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(bodhi, "Deploy with a starship");
                scn.LSChooseCard(corvette);
                stepUntil(scn, () -> corvette.getAtLocation() != null && bodhi.getAttachedTo() != null);
                assertEquals(system, corvette.getAtLocation());
                assertTrue(scn.IsAboard(corvette, bodhi));
                assertEquals(force - Math.round(corvette.getBlueprint().getDeployCost()) - 2, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void BodhiRookMayNotPeekAtOpponentsHand() {
        for (String id : new String[]{"206_1o", "206_1"}) {
            var scn = scenario("L:bodhi=" + id, "D:vader=1_168", "D:x=1_194");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("x"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("bodhi"), scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            assertEquals(id, !id.endsWith("o"), scn.LSCardActionAvailable(scn.GetLSCard("bodhi"), "Peek"));
        }
    }
}
