package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Noble Sacrifice */
public class Card_1_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_99"); // Noble Sacrifice
                    put("leia", "1_17"); // Leia Organa
                    put("chewie", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("guard", "15_161"); // Emperor's Royal Guard
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NobleSacrificeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Noble Sacrifice", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetDeployed(boolean captive) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), scn.GetDSCard("vader"));
        if (captive) scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("leia"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("guard"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4), scn.GetLSFiller(5), scn.GetLSFiller(6), scn.GetLSFiller(7));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(scn.GetDSCard("guard"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void NobleSacrificeSacrificesCharacterOfSamePowerAndRetrievesItsForfeit() {
        var scn = GetDeployed(false);
        scn.LSChooseCard(scn.GetDSCard("guard"));
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("leia"));
        assertEquals(7 - 6 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void NobleSacrificeMaySacrificeCapturedCharacter() {
        var scn = GetDeployed(true);
        scn.LSChooseCard(scn.GetDSCard("guard"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("leia"));
        assertEquals(7 - 6 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void NobleSacrificeMayDeclineToRetrieve() {
        var scn = GetDeployed(false);
        scn.LSChooseCard(scn.GetDSCard("guard"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("leia"));
        assertEquals(7 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void NobleSacrificeNeedsYourCharacterOfSamePower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("guard"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(scn.GetDSCard("guard"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        assertFalse(scn.LSAnyActionsAvailable());
    }
}
