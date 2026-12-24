package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1115_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("yarna", "1108_24");
                    put("peace", "1112_2");
                    put("hut", "4_88");
                    put("blaster", "1_152");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("combo", "1115_37");
                    put("nalhutta", "6_168");
                    put("rancor", "6_139");
                    put("pit", "6_166");
                }},
                25, 25,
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
    public void ComboStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();
        assertEquals("Abyssin Ornament & Wounded Wookiee", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ComboDeploysNalHuttaFromReserveDeck() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var nalhutta = scn.GetDSCard("nalhutta");
        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(nalhutta);
        assertTrue(scn.DSCardPlayAvailable(combo, "Deploy Nal Hutta from Reserve Deck"));
        scn.DSPlayCard(combo, "Deploy Nal Hutta from Reserve Deck");
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(nalhutta)) {
            scn.DSChooseCard(nalhutta);
            scn.PassAllResponses();
        }
        assertTrue(nalhutta.getZone() == Zone.AT_LOCATION || nalhutta.getZone() == Zone.LOCATIONS);
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private VirtualTableScenario RancorAtPit(String protection) {
        var scn = GetScenario();
        scn.StartGame();
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetDSCard("rancor"), scn.GetLSCard("luke"));
        if (protection.equals("yarna"))
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("yarna"));
        else {
            scn.MoveLocationToTable(scn.GetLSCard("hut"));
            scn.AttachCardsTo(scn.GetLSCard("hut"), scn.GetLSCard("peace"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        return scn;
    }

    private void MakeImmune(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("combo"), "immune");
        assertTrue(scn.LSDecisionAvailable("Optional responses"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeLetsCreatureAtPitAttackDespiteYarna() {
        var scn = RancorAtPit("yarna");
        MakeImmune(scn);
        assertTrue(RancorMayAttack(scn));
        assertTrue(RancorMayAttack(scn));
        assertFalse(RancorMayAttack(scn));
    }

    /** Checks Dark's battle phase, then goes on to Dark's next control phase. */
    private boolean RancorMayAttack(VirtualTableScenario scn) {
        var pit = scn.GetDSCard("pit");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(pit, luke);
        scn.SkipToPhase(Phase.BATTLE);
        boolean mayAttack = scn.DSCardActionAvailable(scn.GetDSCard("rancor"), "Initiate attack");
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        return mayAttack;
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeUnplayedLeavesYarnasProtection() {
        var scn = RancorAtPit("yarna");
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rancor"), "Initiate attack"));
    }

    private boolean AtPeaceMayCancelAttack(boolean immune) {
        var scn = RancorAtPit("peace");
        if (immune)
            MakeImmune(scn);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "Initiate attack");
        return Offered(scn, scn.LS, scn.GetLSCard("peace"));
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeStopsAtPeaceFromCancelingAttackAtPit() {
        assertFalse(AtPeaceMayCancelAttack(true));
        assertTrue(AtPeaceMayCancelAttack(false));
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeCancelsTargetingOfRancorByCharacterWeapon() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var rancor = scn.GetDSCard("rancor");
        scn.MoveCardsToLocation(site, rancor, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(rancor, "Initiate attack");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(rancor);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("combo")));
        scn.DSPlayCard(scn.GetDSCard("combo"), "Cancel attempt to target");
        scn.PassAllResponses();
        assertFalse(rancor.isHit());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("combo"));
    }

    private void NalHuttaCosts(boolean rancorOnTable, int cost) {
        var scn = GetScenario();
        scn.StartGame();
        if (rancorOnTable)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rancor"));
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.EnsureDSForcePile(cost);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("nalhutta"));
        scn.DSPlayCard(scn.GetDSCard("combo"), "Deploy Nal Hutta");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("nalhutta"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("nalhutta"));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeDeploysNalHuttaForOneForce() {
        NalHuttaCosts(false, 1);
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeDeploysNalHuttaForTwoForceWithRancorOnTable() {
        NalHuttaCosts(true, 2);
    }
}
