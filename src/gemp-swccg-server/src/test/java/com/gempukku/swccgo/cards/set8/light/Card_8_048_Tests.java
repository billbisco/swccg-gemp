package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jam", "8_48");
                    put("ewok", "8_13");
                    put("ewok2", "8_13");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("atst", "8_171");
                    put("skiff", "6_173");
                    put("bike", "8_169");
                    put("forest", "8_161");
                    put("dense", "8_162");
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
    public void EwokLogJamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jam").getBlueprint();

        assertEquals("Ewok Log Jam", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String TARGET = "Target vehicle";
    private static final String TAKE = "Take destiny card into hand";

    private void passOneAtATimeUntil(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 12 && !scn.GetCurrentDecision().getText().contains(text); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSExpectDecision(text);
    }

    /** Dark Side deploys the vehicle to an Endor or Tatooine site while Light Side holds the interrupt. */
    private VirtualTableScenario deployed(String vehicle, boolean toEndor, int ewoks) {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");
        scn.MoveCardsToDSHand(scn.GetDSCard(vehicle));
        scn.MoveCardsToLSHand(scn.GetLSCard("jam"));
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        if (ewoks > 0) {
            scn.MoveCardsToLocation(forest, scn.GetLSCard("ewok"));
        }
        if (ewoks > 1) {
            scn.MoveCardsToLocation(forest, scn.GetLSCard("ewok2"));
        }
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(vehicle));
        scn.DSChooseCard(toEndor ? forest : scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean atstLost(int destiny, int ewoks) {
        var scn = deployed("atst", true, ewoks);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("jam"), TARGET);
        scn.LSChooseCard(scn.GetDSCard("atst"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("jam"));
        return scn.GetDSLostPile().contains(scn.GetDSCard("atst"));
    }

    @Test
    public void EwokLogJamVehicleIsLostIfTotalDestinyMinusOneExceedsDefenseValue() {
        //armor of 4
        assertTrue(atstLost(6, 0));
        assertFalse(atstLost(5, 0));
    }

    @Test
    public void EwokLogJamAddsOneForEachOfYourEwoksPresent() {
        assertTrue(atstLost(4, 2));
        assertFalse(atstLost(4, 1));
    }

    @Test
    public void EwokLogJamMayTargetTransportVehicleButNotOtherVehicles() {
        assertTrue(deployedMayBeTargeted("skiff"));
        assertFalse(deployedMayBeTargeted("bike"));
    }

    private boolean deployedMayBeTargeted(String vehicle) {
        var scn = deployed(vehicle, true, 0);
        return scn.LSCardPlayAvailable(scn.GetLSCard("jam"), TARGET);
    }

    @Test
    public void EwokLogJamMayNotTargetVehicleDeployedToSiteOffEndor() {
        var scn = deployed("atst", false, 0);
        scn.LSExpectDecision("PLAY");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("jam")));
    }

    @Test
    public void EwokLogJamMayTargetVehicleThatJustMovedToEndorSite() {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");
        var dense = scn.GetDSCard("dense");
        var atst = scn.GetDSCard("atst");
        scn.MoveCardsToLSHand(scn.GetLSCard("jam"));
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(dense);
        scn.MoveCardsToLocation(forest, atst);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(atst, dense);
        scn.PrepareLSDestiny(6);
        passOneAtATimeUntil(scn, "Moved");
        scn.LSPlayCard(scn.GetLSCard("jam"), TARGET);
        scn.LSChooseCard(atst);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(atst));
    }

    @Test
    public void EwokLogJamLosesOneForceToTakeBattleDestinyJustDrawnIntoHand() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("jam"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(5);
        scn.LSChooseYes();
        passOneAtATimeUntil(scn, "Just drew");
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("jam"), TAKE);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInHand(scn.GetLSDestiny(5));
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("jam"));
    }

    @Test
    public void EwokLogJamMayTakeWeaponDestinyJustDrawnIntoHand() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("jam"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.PrepareLSDestiny(5);
        scn.LSChooseCard(scn.GetDSFiller(1));
        passOneAtATimeUntil(scn, "Just drew");
        scn.LSPlayCard(scn.GetLSCard("jam"), TAKE);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInHand(scn.GetLSDestiny(5));
        assertTrue(scn.GetDSFiller(1).isHit());
    }
}
