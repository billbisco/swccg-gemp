package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("center", "7_78"); // The Planet That It's Farthest From
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("drazin", "221_15");
                    put("lando", "217_13"); // Lando Calrissian, Vader's Broker
                    put("igar", "8_94"); // Commander Igar ([Endor] leader)
                    put("endorstorm", "8_111"); // Sergeant Barich ([Endor], no leader)
                    put("motti", "1_166"); // Colonel Wullf Yularen (a leader, not [Endor])
                    put("droid", "5_132"); // Blasted Droid
                    put("endor", "8_159"); // Endor: Back Door
                    put("hyst", "11_61"); // Rachalt Hyst (armed with a weapon: Force drain +1 here)
                    put("rifle", "1_312"); // Blaster Rifle
                    put("bespin", "5_164"); // Bespin
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CorporalDrazinStatsAreCorrect() {
        /**
         * Title: Corporal Drazin
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Imperial, Endor, Warrior, Virtual Set 21
         * Keywords: Stormtrooper, Guard
         * Set: Virtual Set 21
         * Lore: Stormtrooper assigned to Commander Igar's honor guard. Accompanied Vader on Drazin's homeworld of Bespin. Shot C-3PO there.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("drazin").getBlueprint();

        assertEquals("Corporal Drazin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Stormtrooper assigned to Commander Igar's honor guard. Accompanied Vader on Drazin's homeworld of Bespin. Shot C-3PO there.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
            add(Keyword.GUARD);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int Cost(boolean endor) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveCardsToDSHand(scn.GetDSCard("drazin"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        return DSPays(scn, "drazin", endor ? scn.GetDSCard("endor") : scn.GetDSStartingLocation());
    }

    @Test
    public void CorporalDrazinDeploysMinusOneToEndor() {
        assertEquals(1, Cost(true));
        assertEquals(2, Cost(false));
    }

    private VirtualTableScenario Fire(boolean drazinHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lando"), scn.GetDSCard("igar"), scn.GetDSCard("endorstorm"), scn.GetDSCard("motti"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(drazinHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("drazin"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        return scn;
    }

    @Test
    public void CorporalDrazinProtectsYourLandoAndEndorLeadersFromWeaponsHere() {
        //test1: protected; test2: others are not; test3: not when Drazin is elsewhere
        var scn = Fire(true);
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("lando"), scn.GetDSCard("igar"))); //test1
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("endorstorm"), scn.GetDSCard("motti"), scn.GetDSCard("drazin"))); //test2
        scn = Fire(false);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("lando"), scn.GetDSCard("igar"))); //test3
    }

    private int DrainAtCloudCity(boolean cancelModifiers, boolean drazinHere) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("hyst"));
        scn.AttachCardsTo(scn.GetDSCard("hyst"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLocation(drazinHere ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("drazin"));
        if (cancelModifiers) {
            scn.MoveCardsToLSHand(scn.GetLSCard("center"));
            LSReady(scn, 2);
            scn.LSDeployCard(scn.GetLSCard("center"));
            scn.LSChooseCard(scn.GetLSCard("tatooine"));
            scn.LSChooseCard(scn.GetDSCard("bespin"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("tatooine"), scn.GetLSCard("center")));
        }
        scn.SkipToDSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetLSStartingLocation());
    }

    @Test
    public void CorporalDrazinKeepsForceDrainModifiersFromBeingCanceledAtHisCloudCitySite() {
        //test1: Rachalt Hyst's bonus; test2: canceled by The Planet That It's Farthest From; test3: not with Drazin here
        int bonus = DrainAtCloudCity(false, false); //test1
        assertEquals(bonus - 1, DrainAtCloudCity(true, false)); //test2
        assertEquals(bonus, DrainAtCloudCity(true, true)); //test3
    }

    @Test
    public void CorporalDrazinTakesBlastedDroidIntoHandOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("drazin"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("droid"));
        scn.DSUseCardAction(scn.GetDSCard("drazin"), "Blasted Droid");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("droid"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("drazin"), "Blasted Droid"));
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }
}
