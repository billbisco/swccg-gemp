package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Do. Or Do Not. There Is No Try. (do-or-do-not-there-is-no-try), Plays group, 3 points, Generic.
 * Catalog wording: "You take a card into hand from your Used Pile or your Force Pile."
 * <p>
 * Light plays Tunnel Vision (4_67: search your Force Pile and take one card into hand) or Jedi Levitation (4_53: use
 * X Force, search your Used Pile and take one card into hand); Dark plays Blow Parried (13_58, USED: take top card of
 * Force Pile into hand). The normal draw from the Force Pile is not a card's action and does not count.
 */
public class Achievement_do_or_do_not_there_is_no_try_Tests {
    private static final String ID = "do-or-do-not-there-is-no-try";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("tunnel", "4_67");
                    put("levitation", "4_53");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("blow", "13_58");
                }});
    }

    @Test
    public void DoOrDoNotCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Do. Or Do Not. There Is No Try.", row.name());
        assertEquals("You take a card into hand from your Used Pile or your Force Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TunnelVisionTakingFromTheForcePileEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var tunnel = scn.GetLSCard("tunnel");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(tunnel);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
        var handBefore = scn.GetLSHandCount();

        scn.LSPlayCard(tunnel);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to take into hand");
        var taken = scn.LSGetCardChoices().getFirst();
        scn.LSDecided(taken);
        scn.PassAllResponses();

        // Tunnel Vision left the hand, one Force Pile card came in.
        assertEquals(handBefore, scn.GetLSHandCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void JediLevitationTakingFromTheUsedPileEarnsItForLight() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var levitation = scn.GetLSCard("levitation");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        // After Dark's end-of-turn re-circulation, so the card stays in the Used Pile.
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(levitation);
        scn.SkipToPhase(Phase.DEPLOY);
        // X = 7 - Luke's ability 4 = 3.
        scn.LSActivateForceCheat(5);

        var handBefore = scn.GetLSHandCount();

        scn.LSPlayCard(levitation);
        scn.PassAllResponses();
        // The Used Pile is searched face down: Light takes the first card offered.
        scn.LSExpectDecision("Choose card to take into hand");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();

        // Jedi Levitation left the hand, one Used Pile card came in.
        assertEquals(handBefore, scn.GetLSHandCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BlowParriedTakingTheTopCardOfTheForcePileEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var blow = scn.GetDSCard("blow");
        scn.MoveCardsToDSHand(blow);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        var top = scn.GetTopOfDSForcePile();

        scn.DSPlayCard(blow, "Take top card");
        scn.PassAllResponses();

        assertEquals(Zone.HAND, top.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheNormalDrawFromTheForcePileDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B19Table.darkDrawPhase(scn, 3);

        B19Table.darkDraws(scn);
        scn.LSPass();
        B19Table.darkDraws(scn);

        awards.AssertNobodyEarned(ID);
    }
}
