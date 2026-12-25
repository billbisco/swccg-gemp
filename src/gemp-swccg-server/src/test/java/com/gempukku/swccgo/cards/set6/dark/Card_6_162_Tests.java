package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jabba's Palace: Audience Chamber */
public class Card_6_162_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("revolution", "1_62"); // Revolution
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("scum", "6_149"); // Scum And Villainy
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "6_162"); // Jabba's Palace: Audience Chamber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JabbasPalaceAudienceChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Palace: Audience Chamber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
    }

    private VirtualTableScenario GetChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void JabbasPalaceAudienceChamberDeploysAnAlienHereFromReserveDeckOncePerGame() {
        var scn = GetChamber();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("boba"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void JabbasPalaceAudienceChamberLightCancelsScumAndVillainyForFourForceIfInControl() {
        var scn = GetChamber();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("scum"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.LSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("scum"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("scum").getZone().isInPlay());
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void JabbasPalaceAudienceChamberIsImmuneToRevolution() {
        var scn = GetChamber();
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }
}
