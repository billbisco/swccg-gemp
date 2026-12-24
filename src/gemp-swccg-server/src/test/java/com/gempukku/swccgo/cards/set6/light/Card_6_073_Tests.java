package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Revealed */
public class Card_6_073_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revealed", "6_73");
                    put("luke", "1_19"); // Luke Skywalker
                    put("ruins", "1_139"); // Yavin 4 War Room
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan
                    put("spy2", "1_184"); // Labria
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RevealedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("revealed").getBlueprint();
        
        assertEquals("Revealed", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side deploys Garindan for 1 Force to the Yavin 4 site, which has no [Dark Side Force]. */
    private void DarkSideDeploysSpy(VirtualTableScenario scn) {
        var revealed = scn.GetLSCard("revealed");
        var ruins = scn.GetLSCard("ruins");
        var garindan = scn.GetDSCard("garindan");
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToDSHand(garindan);
        scn.MoveCardsToLSHand(revealed);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.DSDeployCard(garindan);
        scn.DSChooseCard(ruins);
        scn.PassResponses("PLAY");
        scn.PassResponses("Use 2 Force");
    }

    /** Light Side is never offered the Interrupt while the deployment finishes. */
    private void CheckNotOffered(VirtualTableScenario scn) {
        var revealed = scn.GetLSCard("revealed");
        while (!scn.AwaitingLSDeployPhaseActions()) {
            assertFalse(scn.LSGetDecision() != null && scn.LSCardPlayAvailable(revealed));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(scn.LSCardPlayAvailable(revealed));
    }

    @Test
    public void RevealedReturnsASpyJustDeployedToASiteWithoutOpponentsPresenceOrForceIconsToHand() {
        var scn = GetScenario();
        //test1: the Force used stays used
        //test2: may not deploy again this turn
        var revealed = scn.GetLSCard("revealed");
        var garindan = scn.GetDSCard("garindan");
        scn.StartGame();
        DarkSideDeploysSpy(scn);
        scn.LSExpectDecision("just deployed");
        int used = scn.GetDSUsedPileCount();
        scn.LSPlayCard(revealed);
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertInHand(garindan);
        assertInZone(Zone.LOST_PILE, revealed);
        assertEquals(used, scn.GetDSUsedPileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(garindan)); //test2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(garindan));
    }

    @Test
    public void RevealedMayNotReturnASpyDeployedWhereOpponentHasPresence() {
        var scn = GetScenario();
        var ruins = scn.GetLSCard("ruins");
        var garindan = scn.GetDSCard("garindan");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToLocation(ruins, trooper);
        DarkSideDeploysSpy(scn);
        assertAtLocation(ruins, garindan);
        CheckNotOffered(scn);
    }

    @Test
    public void RevealedMayNotReturnASpyDeployedWhereOpponentHasForceIcons() {
        var scn = GetScenario();
        var revealed = scn.GetLSCard("revealed");
        var garindan = scn.GetDSCard("garindan");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(garindan);
        scn.MoveCardsToLSHand(revealed);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.DSDeployCard(garindan);
        scn.DSChooseCard(dstart);
        scn.PassResponses("PLAY");
        scn.PassResponses("Use 2 Force");
        assertAtLocation(dstart, garindan);
        CheckNotOffered(scn);
    }

    @Test
    public void RevealedPlacesOneOpponentsUndercoverSpyInUsedPile() {
        var scn = GetScenario();
        //test1: only the undercover spy may be chosen
        var revealed = scn.GetLSCard("revealed");
        var garindan = scn.GetDSCard("garindan");
        var spy2 = scn.GetDSCard("spy2");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(revealed);
        scn.MoveCardsToLocation(dstart, garindan, spy2);
        scn.MakeCardGoUndercover(garindan);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(revealed, "undercover spy");
        assertTrue(scn.LSHasCardChoiceAvailable(garindan)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(spy2));
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, garindan);
        assertInZone(Zone.LOST_PILE, revealed);
    }

    @Test
    public void RevealedMayNotTargetASpyWhoIsNotUndercover() {
        var scn = GetScenario();
        var revealed = scn.GetLSCard("revealed");
        var garindan = scn.GetDSCard("garindan");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(revealed);
        scn.MoveCardsToLocation(dstart, garindan);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(revealed));
    }
}
