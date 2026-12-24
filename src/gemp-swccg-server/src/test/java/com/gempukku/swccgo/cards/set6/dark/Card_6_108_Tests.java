package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

public class Card_6_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hermi", "6_108");
                    put("advosze", "2_82");
                    put("blaster", "1_317");
                    put("rifle", "1_312");
                    put("aurras", "13_53");
                    put("warrior", "1_194");
                    put("knife", "1_314");
                    put("trooper", "1_194");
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
    public void HermiOdleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hermi").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BARAGWIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    private void LSBattles(VirtualTableScenario scn, PhysicalCardImpl hermisSite) {
        var luke = scn.GetLSCard("luke");
        var hermi = scn.GetDSCard("hermi");
        var blaster = scn.GetDSCard("blaster");
        var rifle = scn.GetDSCard("rifle");
        var aurras = scn.GetDSCard("aurras");
        var warrior = scn.GetDSCard("warrior");
        var knife = scn.GetDSCard("knife");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, luke);
        scn.MoveCardsToLocation(hermisSite, hermi);
        scn.MoveCardsToBottomOfDSReserveDeck(blaster, rifle, aurras, knife);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
    }

    @Test
    public void HermiOdleReactsByDeployingNonUniqueBlasterForFreeOnHermiFromReserveDeck() {
        var scn = GetScenario();
        //test1: any non-unique blaster, but no unique one or other weapon
        //test2: free, on Hermi
        var hermi = scn.GetDSCard("hermi");
        var blaster = scn.GetDSCard("blaster");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        LSBattles(scn, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(hermi));
        scn.DSUseCardAction(hermi, "Deploy blaster as 'react'");
        assertTrue(scn.DSHasCardChoicesAvailable(blaster, rifle)); //test1
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hermi, blaster)); //test2
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void HermiOdleCannotReactWhenNotInTheBattle() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");

        scn.StartGame();
        LSBattles(scn, scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.DSCardActionAvailable(hermi));
    }

    @Test
    public void HermiOdleCannotReactToBattleYouInitiate() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var hermi = scn.GetDSCard("hermi");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi, luke);
        scn.MoveCardsToBottomOfDSReserveDeck(blaster);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.DSCardActionAvailable(hermi));
    }

    private void ReadyToTransfer(VirtualTableScenario scn) {
        var hermi = scn.GetDSCard("hermi");
        var rifle = scn.GetDSCard("rifle");
        scn.AttachCardsTo(hermi, rifle);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void HermiOdleLetsCharacterWeaponsTransferFreeWhenPresentWithYourAdvosze() {
        var scn = GetScenario();
        //test1: with no Force at all
        var hermi = scn.GetDSCard("hermi");
        var advosze = scn.GetDSCard("advosze");
        var rifle = scn.GetDSCard("rifle");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi, advosze, warrior);
        ReadyToTransfer(scn);
        scn.DSTransferCard(rifle);
        scn.DSChooseCard(warrior);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warrior, rifle)); //test1
    }

    @Test
    public void HermiOdleDoesNotLetWeaponsTransferFreeWithoutAdvosze() {
        var scn = GetScenario();
        //test1: an Advosze at another site does not help
        var hermi = scn.GetDSCard("hermi");
        var advosze = scn.GetDSCard("advosze");
        var rifle = scn.GetDSCard("rifle");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi, warrior);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), advosze);
        ReadyToTransfer(scn);
        assertFalse(scn.DSTransferAvailable(rifle)); //test1
    }

    @Test
    public void HermiOdleDoesNotLetWeaponsAtOtherSiteTransferFree() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var advosze = scn.GetDSCard("advosze");
        var blaster = scn.GetDSCard("blaster");
        var warrior = scn.GetDSCard("warrior");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi, advosze);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), warrior, trooper);
        scn.AttachCardsTo(warrior, blaster);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSTransferAvailable(blaster));
    }
}
