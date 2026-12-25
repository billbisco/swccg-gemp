package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("card", "106_14");
                    put("mouse", "1_193");
                    put("cylinder", "1_250");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                15, 15,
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
    public void ForcedServitudeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void ForcedServitudeDeploysOnOpponentsLocationAndIsCanceledWhenOpponentControlsIt() {
        var scn = GetScenario();
        //test1: not on your own site
        //test2: canceled once Light Side controls the site
        var servitude = scn.GetDSCard("card");
        var chasm = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(servitude);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(servitude);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test1
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), servitude));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, servitude); //test2
    }

    private void LSDrainsForTwoAtCantina(VirtualTableScenario scn, boolean withServitude) {
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        if (withServitude) {
            scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        }
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("mouse"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void ForcedServitudeLetsDroidLostFromHandSatisfyForceLossUpToItsForfeit() {
        //test1: a droid of forfeit 3 covers the whole drain of 2
        //test2: another card covers 1
        //test3: without Forced Servitude the droid covers 1
        var scn = GetScenario();
        LSDrainsForTwoAtCantina(scn, true);
        scn.DSChooseCard(scn.GetDSCard("mouse"));
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment()); //test1
        var scn2 = GetScenario();
        LSDrainsForTwoAtCantina(scn2, true);
        scn2.DSChooseCard(scn2.GetDSCard("trooper"));
        scn2.PassAllResponses();
        assertTrue(scn2.AwaitingDSForceLossPayment()); //test2
        var scn3 = GetScenario();
        LSDrainsForTwoAtCantina(scn3, false);
        scn3.DSChooseCard(scn3.GetDSCard("mouse"));
        scn3.PassAllResponses();
        assertTrue(scn3.AwaitingDSForceLossPayment()); //test3
    }

    /** Luke drains at the Cantina while Imperial Code Cylinder is in hand; the droid is at the given site. */
    private boolean CylinderMayCancelDrain(VirtualTableScenario scn, PhysicalCardImpl droidSite) {
        var cantina = scn.GetLSCard("cantina");
        var cylinder = scn.GetDSCard("cylinder");
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(droidSite, scn.GetDSCard("mouse"));
        scn.MoveCardsToDSHand(cylinder);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        return scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(cylinder, "Force drain");
    }

    @Test
    public void ForcedServitudeLetsImperialCodeCylinderCancelForceDrainWhereYouHaveADroid() {
        //test1: the droid is there
        //test2: the droid is at another site
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(CylinderMayCancelDrain(scn, scn.GetLSCard("cantina"))); //test1
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("cylinder"), "Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetDSLostPileCount());
        var scn2 = GetScenario();
        scn2.StartGame();
        scn2.MoveLocationToTable(scn2.GetLSCard("cantina"));
        scn2.AttachCardsTo(scn2.GetLSStartingLocation(), scn2.GetDSCard("card"));
        assertFalse(CylinderMayCancelDrain(scn2, scn2.GetDSStartingLocation())); //test2
    }
}
