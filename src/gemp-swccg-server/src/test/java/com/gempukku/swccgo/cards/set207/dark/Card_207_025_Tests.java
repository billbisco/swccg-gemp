package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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
import static org.junit.Assert.assertTrue;

/** Establish Secret Base */
public class Card_207_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "207_25"); // Establish Secret Base
                    put("bunker", "8_160"); // Bunker
                    put("trooper", "1_194"); // Stormtrooper
                    put("backdoor", "8_159"); // Back Door
                    put("endor", "8_157"); // Endor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EstablishSecretBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Establish Secret Base", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private VirtualTableScenario GetSetUp(boolean control) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        if (control)
            scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void EstablishSecretBaseDeploysOnBunkerIfYouControlItAndMayDeployEndorSiteOncePerTurn() {
        var scn = GetSetUp(false);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
        scn = GetSetUp(true);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("bunker"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), scn.GetDSCard("card")));
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Endor site");
        scn.DSChooseCard(scn.GetDSCard("backdoor"));
        scn.DSDecided(0); //either side of the Bunker
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("backdoor"));
    }

    @Test
    public void EstablishSecretBaseIsPlacedInUsedPileIfOpponentControlsBunker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void EstablishSecretBaseYourForceGenerationAtEndorSystemMayNotBeCanceled() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToForceGenerationCancel(scn.gameState(), VirtualTableScenario.DS, scn.GetDSCard("endor"), scn.GetLSCard("luke")));
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToForceGenerationCancel(scn.gameState(), VirtualTableScenario.DS, scn.GetDSCard("endor"), scn.GetLSCard("luke")));
    }
}
