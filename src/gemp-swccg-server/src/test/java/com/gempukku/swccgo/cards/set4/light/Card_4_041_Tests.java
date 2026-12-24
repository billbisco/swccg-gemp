package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wars", "4_41");
                    put("luke", "1_19");
                    put("tibrin", "6_87");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void WarsNotMakeOneGreatStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wars").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void WarsNotMakeOneGreatDeploysOnAnyLocation() {
        var scn = GetScenario();
        //test1: your site, opponent's site and a system
        //test2: free, and attached to the location
        var wars = scn.GetLSCard("wars");
        var tibrin = scn.GetLSCard("tibrin");
        scn.StartGame();
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLSHand(wars);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(wars);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation(), tibrin)); //test1
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), wars)); //test2
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** The Effect is on Cloud City; Luke and Vader stand at the Marketplace. */
    private void WarsElsewhere(VirtualTableScenario scn) {
        var wars = scn.GetLSCard("wars");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
    }

    @Test
    public void WarsNotMakeOneGreatMakesYourBattlesAnywhereCostOneMore() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        WarsElsewhere(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(site));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(site));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void WarsNotMakeOneGreatMakesOpponentsBattlesAnywhereCostOneMore() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        WarsElsewhere(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCanInitiateBattle(site));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(site));
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void WarsNotMakeOneGreatMakesYourForceDrainsAnywhereCostOne() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLocation(site, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        assertTrue(scn.LSForceDrainAvailable(site));
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void WarsNotMakeOneGreatStopsForceDrainOfPlayerWithoutForce() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLocation(site, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(site));
        scn.DrainLSForcePileTo(0);
        scn.LSPass();
        scn.DSPass();
        assertFalse(scn.LSForceDrainAvailable(site));
    }

    @Test
    public void WarsNotMakeOneGreatMakesOpponentsForceDrainsAnywhereCostOne() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLocation(site, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void WarsNotMakeOneGreatIsCanceledIfOpponentControlsThisLocation() {
        var scn = GetScenario();
        //test1: stays while opponent only controls another site
        //test2: canceled when opponent controls its site
        var wars = scn.GetLSCard("wars");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), wars)); //test1
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, wars); //test2
    }

    @Test
    public void WarsNotMakeOneGreatIsNotCanceledWhileYouOccupyThisLocation() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), wars));
    }

    @Test
    public void WarsNotMakeOneGreatIsNotCanceledWhenYouControlThisLocation() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), wars);
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), wars));
    }
}
