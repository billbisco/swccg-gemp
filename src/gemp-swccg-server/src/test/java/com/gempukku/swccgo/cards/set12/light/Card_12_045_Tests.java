package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plea", "12_45");
                    put("bendon", "12_32");
                    put("bendon2", "12_34");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("nojustice", "12_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("rifle", "1_317");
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
    public void PleaToTheCourtStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("plea").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The Effect on table, a senator and a trooper in hand; Vader drains at the Marketplace. */
    private void DSDrains(VirtualTableScenario scn) {
        var plea = scn.GetLSCard("plea");
        var bendon = scn.GetLSCard("bendon");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(plea);
        scn.MoveCardsToLSHand(bendon, trooper);
        scn.MoveCardsToLocation(site, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void PleaToTheCourtPlacesSenatorHereFromHandToCancelOpponentsForceDrain() {
        var scn = GetScenario();
        //test1: the trooper may not be placed
        var plea = scn.GetLSCard("plea");
        var bendon = scn.GetLSCard("bendon");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        DSDrains(scn);
        scn.LSUseCardAction(plea);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(plea, bendon));
        assertInHand(trooper); //test1
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void PleaToTheCourtCannotCancelForceDrainWithASenatorAlreadyHere() {
        var scn = GetScenario();
        var plea = scn.GetLSCard("plea");
        var bendon2 = scn.GetLSCard("bendon2");

        scn.StartGame();
        scn.StackCardsOn(plea, bendon2);
        DSDrains(scn);
        assertFalse(scn.LSCardActionAvailable(plea));
    }

    /** With the senator on the Effect a stormtrooper fires at Luke (defense value 4) and draws a 7, with a 1 below. */
    private void DSFires(VirtualTableScenario scn, PhysicalCardImpl senator) {
        var plea = scn.GetLSCard("plea");
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetDSCard("rifle");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(plea);
        scn.StackCardsOn(plea, senator);
        scn.MoveCardsToLocation(site, stormtrooper, luke);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
    }

    private void PassUntilLightSideMayUsePlea(VirtualTableScenario scn) {
        var plea = scn.GetLSCard("plea");
        for (int i = 0; i < 30 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(plea)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    private void FinishFiringWithoutPleaBeingAvailable(VirtualTableScenario scn) {
        var plea = scn.GetLSCard("plea");
        var luke = scn.GetLSCard("luke");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(plea));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(luke.isHit());
    }

    @Test
    public void PleaToTheCourtCancelsWeaponDestinyAndCausesRedrawWithJusticeAgendaHere() {
        var scn = GetScenario();
        //test1: the 7 is replaced by a 1
        var plea = scn.GetLSCard("plea");
        var bendon = scn.GetLSCard("bendon");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        DSFires(scn, bendon);
        PassUntilLightSideMayUsePlea(scn);
        scn.LSUseCardAction(plea);
        scn.PassAllResponsesUntil("weapons segment");
        assertFalse(luke.isHit()); //test1
    }

    @Test
    public void PleaToTheCourtCannotCancelWeaponDestinyWithoutJusticeAgendaHere() {
        var scn = GetScenario();
        var nojustice = scn.GetLSCard("nojustice");

        scn.StartGame();
        DSFires(scn, nojustice);
        FinishFiringWithoutPleaBeingAvailable(scn);
    }

    @Test
    public void PleaToTheCourtCannotCancelWeaponDestinyIfYouHaveAWeaponInTheBattle() {
        var scn = GetScenario();
        var bendon = scn.GetLSCard("bendon");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        scn.AttachCardsTo(luke, blaster);
        DSFires(scn, bendon);
        FinishFiringWithoutPleaBeingAvailable(scn);
    }
}
