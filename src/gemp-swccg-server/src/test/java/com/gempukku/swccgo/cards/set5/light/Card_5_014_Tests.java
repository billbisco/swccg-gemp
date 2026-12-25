package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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

/** Lando's Wrist Comlink */
public class Card_5_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "5_3"); // Cloud City Trooper
                    put("lobot", "5_6"); // Lobot
                    put("plain", "1_28"); // Rebel Trooper
                    put("casino", "7_111"); // Cloud City: Casino
                    put("card", "5_14"); // Lando's Wrist Comlink
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LandosWristComlinkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando's Wrist Comlink", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Luke with the comlink at the Chasm Walkway (Cloud City) or the Marketplace; Dark Side initiates a battle there. */
    private VirtualTableScenario Initiate(boolean cloudCity) {
        var scn = GetScenario();
        scn.StartGame();
        var site = cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"), scn.GetLSCard("lobot"), scn.GetLSCard("plain"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void LandosWristComlinkLobotAndCloudCityTroopersMayDeployAsAReact() {
        var scn = Initiate(true);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("trooper"), scn.GetLSCard("lobot")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("plain")));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        var elsewhere = Initiate(false);
        assertFalse(ResponseSteps.isOfferedInResponses(elsewhere, elsewhere.GetLSCard("card")));
    }

    /** Dark Side initiates a battle against Luke; the troopers and Lobot are at another Cloud City site next to it. */
    @Test
    public void LandosWristComlinkLobotAndCloudCityTroopersMayMoveAsAReact() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        var casino = scn.GetLSCard("casino");
        scn.MoveLocationToTable(casino);
        assertTrue(scn.IsAdjacentTo(site, casino));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(casino, scn.GetLSCard("trooper"), scn.GetLSCard("lobot"), scn.GetLSCard("plain"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Move");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("trooper"), scn.GetLSCard("lobot")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("plain")));
        scn.LSChooseCard(scn.GetLSCard("lobot"));
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard("lobot"));
        assertAtLocation(casino, scn.GetLSCard("trooper"));
    }
}
