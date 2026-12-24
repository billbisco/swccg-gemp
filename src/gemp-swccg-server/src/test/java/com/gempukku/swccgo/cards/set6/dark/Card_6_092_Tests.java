package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Amanaman */
public class Card_6_092_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("trooper3", "1_28"); // Rebel Trooper
                    put("trooper4", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("amanaman", "6_92");
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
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
    public void AmanamanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("amanaman").getBlueprint();
        
        assertEquals("Amanaman", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.AMANIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side battles; Light Side must forfeit to attrition or battle damage. */
    private void Battles(VirtualTableScenario scn, PhysicalCardImpl... rebels) {
        var amanaman = scn.GetDSCard("amanaman");
        var motti = scn.GetDSCard("motti");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dstart, amanaman, motti);
        scn.MoveCardsToLocation(dstart, rebels);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        scn.SkipToDamageSegment(true);
    }

    @Test
    public void AmanamanBeheadsAnOpposingCharacterForfeitedWherePresentForTwoForceOncePerBattle() {
        var scn = GetScenario();
        //test1: out of play for 2 Force
        //test2: once per battle
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var amanaman = scn.GetDSCard("amanaman");
        scn.StartGame();
        Battles(scn, trooper, trooper2);
        int force = scn.GetDSForcePileCount();
        scn.LSChooseCard(trooper);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(amanaman)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(amanaman);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, trooper); //test1
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSChooseCard(trooper2);
        while (!(trooper2.getZone() == Zone.LOST_PILE || trooper2.getZone() == Zone.TOP_OF_LOST_PILE)) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(amanaman));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void AmanamanMayNotBeheadADroid() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var droid = scn.GetLSCard("droid");
        var amanaman = scn.GetDSCard("amanaman");
        scn.StartGame();
        Battles(scn, droid, trooper);
        scn.LSChooseCard(droid);
        while (!(scn.AwaitingLSBattleDamagePayment())) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(amanaman));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, droid);
    }

    @Test
    public void AmanamanAddsNumberOfBeheadedVictimsToAttritionInBattlesAtSameSite() {
        var scn = GetScenario();
        //test1: no victims yet: destiny of 1
        //test2: destiny of 1 + 1 victim
        var trooper = scn.GetLSCard("trooper");
        var trooper3 = scn.GetLSCard("trooper3");
        var amanaman = scn.GetDSCard("amanaman");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        Battles(scn, trooper);
        assertEquals(1, scn.GetUnpaidLSAttrition()); //test1
        scn.LSChooseCard(trooper);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(amanaman)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(amanaman);
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(dstart, trooper3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        scn.SkipToDamageSegment(true);
        assertEquals(1 + 1, scn.GetUnpaidLSAttrition()); //test2
    }
}
