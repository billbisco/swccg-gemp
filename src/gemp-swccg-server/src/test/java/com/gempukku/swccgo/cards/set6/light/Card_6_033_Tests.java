package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pucumir", "6_33");
                    put("gasminer", "5_8");
                    put("trooper", "1_28");
                    put("squadleader", "2_18");
                    put("luke", "1_19");
                    put("walkway2", "7_114");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void PucumirThryssStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pucumir").getBlueprint();

        assertEquals("Pucumir Thryss", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAS_MINER);
        }});
    }

    /** Light Side Force drain at the site with Pucumir at the other site. */
    private int DrainTotal(VirtualTableScenario scn, PhysicalCardImpl drainSite, PhysicalCardImpl pucumirsSite) {
        var pucumir = scn.GetLSCard("pucumir");
        var luke = scn.GetLSCard("luke");
        var walkway2 = scn.GetLSCard("walkway2");
        scn.StartGame();
        scn.MoveLocationToTable(walkway2);
        scn.MoveCardsToLocation(drainSite, luke);
        scn.MoveCardsToLocation(pucumirsSite, pucumir);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(drainSite);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void PucumirThryssAddsOneToYourForceDrainsAtCloudCitySitesWhileOnCloudCity() {
        var scn = GetScenario();
        //test1: at another Cloud City site with 1 Dark Side icon
        var site = scn.GetLSCard("walkway2");
        assertEquals(1 + 1, DrainTotal(scn, scn.GetLSStartingLocation(), site)); //test1
    }

    @Test
    public void PucumirThryssDoesNotAddToForceDrainsWhileNotOnCloudCityOrAtOtherSites() {
        var scn = GetScenario();
        //test1: he is on Tatooine
        //test2: the drain is on Tatooine
        assertEquals(1, DrainTotal(scn, scn.GetLSStartingLocation(), scn.GetDSStartingLocation())); //test1
        assertEquals(1, DrainTotalAtMarketplace()); //test2
    }

    /** Force drain at Marketplace while Pucumir is on Cloud City. */
    private int DrainTotalAtMarketplace() {
        var scn = GetScenario();
        return DrainTotal(scn, scn.GetDSStartingLocation(), scn.GetLSStartingLocation());
    }

    /** Total battle destiny when the given card (destiny as printed) is drawn, Pucumir being at the given site. */
    private int TotalDestiny(VirtualTableScenario scn, PhysicalCardImpl destiny, PhysicalCardImpl pucumirsSite) {
        var pucumir = scn.GetLSCard("pucumir");
        var trooper = scn.GetLSCard("trooper");
        var squadleader = scn.GetLSCard("squadleader");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader, luke, trooper, squadleader);
        scn.MoveCardsToLocation(pucumirsSite, pucumir);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(destiny);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void PucumirThryssAddsFourToDestinyOfYourMinerDrawnForBattleDestinyWhileOnCloudCity() {
        var scn = GetScenario();
        var gasminer = scn.GetLSCard("gasminer");

        assertEquals(2 + 4, TotalDestiny(scn, gasminer, scn.GetLSStartingLocation()));
    }

    @Test
    public void PucumirThryssDoesNotAddToDestinyOfOtherCardsDrawnForBattleDestiny() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");

        assertEquals(3, TotalDestiny(scn, jawa, scn.GetLSStartingLocation()));
    }

    @Test
    public void PucumirThryssDoesNotAddToDestinyOfYourMinerWhileNotOnCloudCity() {
        var scn = GetScenario();
        var gasminer = scn.GetLSCard("gasminer");

        assertEquals(2, TotalDestiny(scn, gasminer, scn.GetDSStartingLocation()));
    }

    @Test
    public void PucumirThryssDeploysNonUniqueRebelToSameCloudCitySiteFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var pucumir = scn.GetLSCard("pucumir");
        var gasminer = scn.GetLSCard("gasminer");
        var trooper = scn.GetLSCard("trooper");
        var squadleader = scn.GetLSCard("squadleader");
        var luke = scn.GetLSCard("luke");
        var walkway2 = scn.GetLSCard("walkway2");
        //test1: neither a unique Rebel nor an alien
        //test2: only to his site
        //test3: once per phase
        scn.StartGame();
        scn.MoveLocationToTable(walkway2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), pucumir);
        scn.MoveCardsToBottomOfLSReserveDeck(squadleader, trooper, luke, gasminer);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSUseCardAction(pucumir, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(squadleader, trooper));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, luke)); //test1
        assertFalse(Selectable(scn, VirtualTableScenario.LS, gasminer));
        scn.LSChooseCard(squadleader);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), squadleader); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(pucumir, "Deploy card from Reserve Deck")); //test3
    }

    @Test
    public void PucumirThryssCannotDeployFromReserveDeckWhileNotOnCloudCity() {
        var scn = GetScenario();
        var pucumir = scn.GetLSCard("pucumir");
        var squadleader = scn.GetLSCard("squadleader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), pucumir);
        scn.MoveCardsToBottomOfLSReserveDeck(squadleader);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(pucumir, "Deploy card from Reserve Deck"));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
