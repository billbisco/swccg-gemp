package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tracking", "7_108");
                    put("endor", "8_68");
                    put("hoth", "3_55");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("forest", "8_161");
                    put("chamber", "6_162");
                    put("nysad", "6_117");
                    put("vader", "1_168");
                    put("kessel", "1_288");
                    put("hold", "1_283");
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
    public void TheyreTrackingUsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tracking").getBlueprint();

        assertEquals("They're Tracking Us", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DeployLocation(VirtualTableScenario scn, PhysicalCardImpl location) {
        var tracking = scn.GetLSCard("tracking");
        var endor = scn.GetLSCard("endor");
        var hoth = scn.GetLSCard("hoth");
        scn.StartGame();
        scn.MoveCardsToLSHand(tracking);
        scn.MoveCardsToDSHand(location);
        scn.MoveCardsToBottomOfLSReserveDeck(endor, hoth);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(location);
    }

    private void ReactWithNysad(VirtualTableScenario scn, int darkForce) {
        var tracking = scn.GetLSCard("tracking");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var nysad = scn.GetDSCard("nysad");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, luke, vader);
        scn.MoveCardsToDSHand(nysad);
        scn.MoveCardsToLSHand(tracking);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(10);
        scn.DrainDSForcePileTo(darkForce);
        scn.LSInitiateBattle(chamber);
        scn.DSPlayCard(nysad);
        scn.DSChooseCard(chamber);
        scn.PassForceUseResponses();
        scn.LSPlayCard(tracking);
        scn.PassAllResponses();
    }

    @Test
    public void TheyreTrackingUsDeploysSystemRelatedToPlanetSiteJustDeployedByOpponent() {
        var scn = GetScenario();
        //test1: only the Endor system
        var tracking = scn.GetLSCard("tracking");
        var endor = scn.GetLSCard("endor");
        var forest = scn.GetDSCard("forest");

        DeployLocation(scn, forest);
        scn.LSPlayCard(tracking);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(endor);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, endor);
    }

    @Test
    public void TheyreTrackingUsCannotBePlayedWhenOpponentDeploysSystem() {
        var scn = GetScenario();
        var tracking = scn.GetLSCard("tracking");
        var kessel = scn.GetDSCard("kessel");

        DeployLocation(scn, kessel);
        assertInZone(Zone.LOCATIONS, kessel);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(tracking));
    }

    @Test
    public void TheyreTrackingUsCancelsReactWhenOpponentDoesNotUseTwoForce() {
        var scn = GetScenario();
        var nysad = scn.GetDSCard("nysad");

        ReactWithNysad(scn, 8);
        scn.DSChoose("Cancel 'react'");
        scn.PassAllResponses();
        assertInHand(nysad);
    }

    @Test
    public void TheyreTrackingUsDoesNotCancelReactWhenOpponentUsesTwoForce() {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("chamber");
        var nysad = scn.GetDSCard("nysad");

        ReactWithNysad(scn, 8);
        scn.DSChoose("Use 2 Force");
        scn.PassAllResponses();
        assertAtLocation(chamber, nysad);
    }

    @Test
    public void TheyreTrackingUsCancelsReactWhenOpponentHasNoTwoForceLeft() {
        var scn = GetScenario();
        var nysad = scn.GetDSCard("nysad");

        ReactWithNysad(scn, 4);
        scn.PassAllResponses();
        assertInHand(nysad);
    }
}
