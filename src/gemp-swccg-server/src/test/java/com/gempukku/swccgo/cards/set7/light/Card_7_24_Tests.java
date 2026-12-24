package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_24_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("operative", "7_24");
                    put("wookiee", "7_50");
                    put("forest", "7_121");
                    put("farm", "7_120");
                    put("kashyyyk", "2_64");
                    put("jungle", "7_122");
                    put("tatdune", "1_130");
                    put("trooper", "1_28");
                }},
                new HashMap<>(),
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
    public void KashyyykOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("operative").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
    }

    private void PutForestOnKashyyyk(VirtualTableScenario scn) {
        var forest = scn.GetLSCard("forest");
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(forest, scn.gameState().getLocationPlacement(scn.game(), forest, Title.Kashyyyk, null).getFirst());
    }

    @Test
    public void KashyyykOperativeAddsOneToYourForceDrainsAtKashyyykSite() {
        var scn = GetScenario();
        //test1: an operative does not control a site on his own planet alone, so a Rebel trooper helps
        var operative = scn.GetLSCard("operative");
        var forest = scn.GetLSCard("forest");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        PutForestOnKashyyyk(scn);
        scn.MoveCardsToLocation(forest, operative, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(forest); //test1
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void KashyyykOperativeDoesNotAddToForceDrainAtOtherKashyyykSite() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var forest = scn.GetLSCard("forest");
        var farm = scn.GetLSCard("farm");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        PutForestOnKashyyyk(scn);
        scn.MoveLocationToTable(farm, scn.gameState().getLocationPlacement(scn.game(), farm, Title.Kashyyyk, null).getFirst());
        scn.MoveCardsToLocation(forest, operative);
        scn.MoveCardsToLocation(farm, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(farm);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void KashyyykOperativeDoesNotAddToForceDrainAwayFromKashyyyk() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");

        scn.StartGame();
        PutForestOnKashyyyk(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void KashyyykOperativeAddsOneToForfeitAtKashyyykSiteAndToPowerWithYourWookieeOnKashyyyk() {
        var scn = GetScenario();
        //test1: forfeit without a Wookiee
        //test2: a Wookiee elsewhere does not count
        //test3: a Wookiee on Kashyyyk adds power
        //test4: nothing away from Kashyyyk
        var operative = scn.GetLSCard("operative");
        var wookiee = scn.GetLSCard("wookiee");
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        PutForestOnKashyyyk(scn);
        scn.MoveCardsToLocation(forest, operative);
        assertEquals(3 + 1, scn.GetForfeit(operative)); //test1
        assertEquals(1, scn.GetPower(operative));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wookiee);
        assertEquals(1, scn.GetPower(operative)); //test2
        scn.MoveCardsToLocation(forest, wookiee);
        assertEquals(1 + 1, scn.GetPower(operative)); //test3
        assertEquals(3 + 1, scn.GetForfeit(operative));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        assertEquals(1, scn.GetPower(operative)); //test4
        assertEquals(3, scn.GetForfeit(operative));
    }

    @Test
    public void KashyyykOperativeDeploysSiteToKashyyykFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: a site that belongs to another planet may not be chosen
        //test2: once per deploy phase
        var operative = scn.GetLSCard("operative");
        var forest = scn.GetLSCard("forest");
        var farm = scn.GetLSCard("farm");
        var jungle = scn.GetLSCard("jungle");
        var tatdune = scn.GetLSCard("tatdune");

        scn.StartGame();
        PutForestOnKashyyyk(scn);
        scn.MoveCardsToLocation(forest, operative);
        scn.MoveCardsToBottomOfLSReserveDeck(farm, jungle, tatdune);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(operative, "Deploy site from Reserve Deck");
        assertTrue(scn.LSHasCardChoicesAvailable(farm, jungle));
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(farm);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, farm.getZone());
        assertTrue(scn.IsRelatedTo(farm, forest));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(operative, "Deploy site")); //test2
    }

    @Test
    public void KashyyykOperativeCannotDeploySiteAwayFromKashyyyk() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");

        scn.StartGame();
        PutForestOnKashyyyk(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(operative, "Deploy site"));
    }
}
