package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_3");
                    put("han", "1_11");
                    put("speeder", "1_149");
                    put("pistol", "1_154");
                    put("binoculars", "1_35");
                    put("memorial", "1_45");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("bantha", "1_307");
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void Asp707StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(0, card.getPower(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AUTOMATION);
        }});
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int LSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        if (target != null) {
            scn.LSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.DSPass();
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void Asp707MakesYourVehiclesAndDevicesDeployForOneLessHere() {
        var scn = GetScenario();
        //test1: vehicle (2) and device (1) are each 1 less
        //test2: a weapon (1) is not
        var asp = scn.GetLSCard("card");
        var han = scn.GetLSCard("han");
        var speeder = scn.GetLSCard("speeder");
        var binoculars = scn.GetLSCard("binoculars");
        var pistol = scn.GetLSCard("pistol");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, asp, han);
        scn.MoveCardsToLSHand(speeder, binoculars, pistol);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        assertEquals(1, LSForceSpentToDeploy(scn, speeder, site)); //test1
        assertEquals(0, LSForceSpentToDeploy(scn, binoculars, han)); //test1
        assertEquals(1, LSForceSpentToDeploy(scn, pistol, han)); //test2
    }

    @Test
    public void Asp707DoesNotDiscountVehiclesElsewhereOrOpponentsVehicles() {
        var scn = GetScenario();
        //test1: opponent's Bantha pays its full 1
        //test2: your landspeeder pays its full 2 at another site
        var asp = scn.GetLSCard("card");
        var speeder = scn.GetLSCard("speeder");
        var cantina = scn.GetLSCard("cantina");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, asp);
        scn.MoveCardsToDSHand(bantha);
        scn.MoveCardsToLSHand(speeder);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(site, asp);
        scn.EnsureDSForcePile(5);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(bantha, site);
        assertEquals(1, before - scn.GetDSForcePileCount()); //test1
        scn.MoveCardsToLocation(cantina, asp);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertEquals(2, LSForceSpentToDeploy(scn, speeder, site)); //test2
    }

    @Test
    public void Asp707PlacesVehicleOrWeaponPresentOnReserveDeckOnceInYourControlPhase() {
        var scn = GetScenario();
        //test1: vehicle, carried weapon and carried device may be chosen; not characters, not opponent's vehicle
        //test2: only once
        var asp = scn.GetLSCard("card");
        var han = scn.GetLSCard("han");
        var speeder = scn.GetLSCard("speeder");
        var pistol = scn.GetLSCard("pistol");
        var binoculars = scn.GetLSCard("binoculars");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, asp, han, speeder, bantha);
        scn.AttachCardsTo(han, pistol, binoculars);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(asp));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(asp);
        assertTrue(scn.LSHasCardChoicesAvailable(speeder, pistol, binoculars)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(han, asp, bantha));
        scn.LSChooseCard(pistol);
        scn.PassAllResponses();
        assertEquals(pistol, scn.GetTopOfLSReserveDeck());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(asp)); //test2
    }

    @Test
    public void Asp707StackedOnCrashSiteMemorialMakesItImmuneToAlter() {
        var scn = GetScenario();
        var asp = scn.GetLSCard("card");
        var memorial = scn.GetLSCard("memorial");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(alter));
        scn.StackCardsOn(memorial, asp);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
