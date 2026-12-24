package com.gempukku.swccgo.cards.set301.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** City In The Clouds / You Truly Belong Here With Us: the first published text (301_2o) against today's card (301_2). */
public class Card_301_002_TextStates_Tests extends ModernTextStateSupport {
    /** The objective deploys Bespin and the Casino; reports whether Weather Vane was offered. */
    private boolean vaneOffered;

    private VirtualTableScenario start(String id) {
        vaneOffered = false;
        var light = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("objective=" + id, "bespin=5_76", "plaza=5_79", "quarters=5_80", "sector=5_77", "vane=5_30");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 40 && scn.GetCurrentPhase() == Phase.PLAY_STARTING_CARDS && scn.LSGetDecision() != null; i++) {
                    if (mayChoose(scn, LS, scn.GetLSCard("vane"))) vaneOffered = true;
                    if (mayChoose(scn, LS, scn.GetLSCard("bespin"))) scn.LSChooseCard(scn.GetLSCard("bespin"));
                    else if (mayChoose(scn, LS, scn.GetLSCard("plaza"))) scn.LSChooseCard(scn.GetLSCard("plaza"));
                    else if (scn.LSDecisionAvailable("Weather Vane")) scn.LSPass();
                    else break;
                }
            }
        };
        return table(cards("luke=1_19", "leia=1_17", "xwing=1_146", "pilot=1_27"), cards("storm=1_194"), light, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSShields, StartingSetup.NoDSShields);
    }

    @Test
    public void CityInTheCloudsOriginalTextBothSides() {
        identity("301_2o", "Printed", "Deploy Bespin system and a Cloud City battleground site. While this side up, once per turn, may use 1 Force to [download] a Cloud City battleground site. Flip this card if you control two Cloud City battleground sites and occupy Bespin system, and opponent controls no Cloud City sites.",
                Icon.OBJECTIVE, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_P);
        var back = LIBRARY.getSwccgoCardBlueprint("301_2o_BACK");
        assertEquals("You Truly Belong Here With Us", back.getTitle());
        assertEquals("While this side up, once per game, may [download] Cloud City Celebration. Once during your control phase, may use 2 Force to [upload] one Interrupt. Once per turn, may move your character as a 'react' to a battle or Force drain at a Cloud City site. Flip this card if opponent controls more Cloud City sites than you.", back.getGameText());
    }

    @Test
    public void CityInTheCloudsOriginalDoesNotDeployWeatherVane() {
        var scn = start("301_2o");
        assertFalse(vaneOffered);
        assertTrue(scn.GetLSCard("bespin").getZone().isInPlay());
        assertTrue(scn.GetLSCard("plaza").getZone().isInPlay());
        start("301_2");
        assertTrue(vaneOffered);
    }

    @Test
    public void CityInTheCloudsOriginalDownloadsBattlegroundSiteButNotCloudSector() {
        for (String id : new String[]{"301_2o", "301_2"}) {
            var scn = start(id);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("quarters"), scn.GetLSCard("sector"));
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("objective"), "Deploy Cloud City battleground");
            for (int i = 0; i < 10 && !mayChoose(scn, LS, scn.GetLSCard("quarters")); i++) step(scn);
            assertEquals(!id.endsWith("o"), mayChoose(scn, LS, scn.GetLSCard("sector")));
            scn.LSChooseCard(scn.GetLSCard("quarters"));
            for (int i = 0; i < 10 && !scn.GetLSCard("quarters").getZone().isInPlay(); i++) {
                if (scn.LSDecisionAvailable("side")) scn.LSChoose("Right");
                else step(scn);
            }
            assertTrue(scn.GetLSCard("quarters").getZone().isInPlay());
            assertEquals(1, force - scn.GetLSForcePileCount());
        }
    }

    @Test
    public void CityInTheCloudsOriginalFlipsToItsOwnBack() {
        var scn = start("301_2o");
        scn.MoveLocationToTable(scn.GetLSCard("quarters"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("quarters"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
        stepTo(scn, LS, Phase.DEPLOY);
        assertEquals("You Truly Belong Here With Us", scn.GetLSCard("objective").getBlueprint().getTitle());
        assertEquals("Printed", scn.GetLSCard("objective").getBlueprint().getTextState().label());
    }
}
