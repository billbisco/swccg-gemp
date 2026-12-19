package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Mos Eisley Alien Community (mos-eisley-alien-community), People, 1 point, Generic.
 * Catalog wording: "Your Arleil Schous or Chall Bekan takes a non-unique alien into hand from your Reserve Deck when
 * deployed."
 * <p>
 * Arleil Schous (Light) and Chall Bekan (Dark), Official Tournament Sealed Deck: "When deployed, you may take one
 * non-unique alien into hand from Reserve Deck; reshuffle." Each deploys to Dark's Tatooine: Marketplace with a
 * non-unique alien (Talz for Light, Rodian for Dark) on top of its Reserve Deck.
 */
public class Achievement_mos_eisley_alien_community_Tests {
    private static final String ID = "mos-eisley-alien-community";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("arleil", "106_1");     // Arleil Schous (Defel)
                    put("talz", "1_31");        // Talz, non-unique alien
                }},
                new HashMap<>() {{
                    put("chall", "106_11");     // Chall Bekan (Morseerian)
                    put("rodian", "2_104");     // Rodian, non-unique alien
                }});
    }

    @Test
    public void MosEisleyAlienCommunityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mos Eisley Alien Community", row.name());
        assertEquals("Your Arleil Schous or Chall Bekan takes a non-unique alien into hand from your Reserve Deck when deployed.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ArleilTakingTalzIntoHandEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var arleil = scn.GetLSCard("arleil");
        var talz = scn.GetLSCard("talz");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSHand(arleil);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        // After the activate phase, so the Talz is still in the Reserve Deck.
        scn.MoveCardsToTopOfLSReserveDeck(talz);

        scn.LSDeployCard(arleil);
        scn.LSChooseCard(marketplace);
        // Responses to the Force used and to the deploy pass; then Light uses Arleil's "when deployed" trigger.
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("just deployed");
        scn.LSUseCardAction(arleil, "Take card into hand from Reserve Deck");
        scn.LSChooseCard(talz);
        scn.PassAllResponses();

        assertEquals(Zone.HAND, talz.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ChallBekanTakingARodianIntoHandEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chall = scn.GetDSCard("chall");
        var rodian = scn.GetDSCard("rodian");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSHand(chall);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(rodian);

        scn.DSDeployCard(chall);
        scn.DSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("just deployed");
        scn.DSUseCardAction(chall, "Take card into hand from Reserve Deck");
        scn.DSChooseCard(rodian);
        scn.PassAllResponses();

        assertEquals(Zone.HAND, rodian.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ArleilDeployedWithoutTakingACardDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var arleil = scn.GetLSCard("arleil");
        var talz = scn.GetLSCard("talz");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSHand(arleil);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(talz);

        // Arleil deploys, but Light passes on his "may take" trigger.
        scn.LSDeployCard(arleil);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_RESERVE_DECK, talz.getZone());
        awards.AssertNobodyEarned(ID);
    }
}
