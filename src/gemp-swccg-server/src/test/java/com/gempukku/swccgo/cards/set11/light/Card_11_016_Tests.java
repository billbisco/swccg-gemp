package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Brisky Morning Munchen */
public class Card_11_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jarjar", "11_4"); // Jar Jar Binks
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "11_16"); // Brisky Morning Munchen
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
    public void BriskyMorningMunchenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Brisky Morning Munchen", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void BriskyMorningMunchenDeploysJarJarFromReserveDeckOncePerGame() {
        var scn = GetStarted();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy Jar Jar");
        scn.LSChooseCard(scn.GetLSCard("jarjar"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jarjar"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy Jar Jar"));
    }

    @Test
    public void BriskyMorningMunchenHoldsAJustLostJarJarUntilYouUseThreeForce() {
        var scn = GetStarted();
        var site = scn.GetDSStartingLocation();
        var jarjar = scn.GetLSCard("jarjar");
        scn.MoveCardsToLocation(site, jarjar, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.LSChooseCard(jarjar);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), jarjar));
        while (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayBattleDamageFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take Jar Jar");
        scn.PassAllResponses();
        assertInHand(jarjar);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
