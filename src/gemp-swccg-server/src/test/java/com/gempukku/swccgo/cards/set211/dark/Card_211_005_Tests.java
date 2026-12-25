package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ree-Yees */
public class Card_211_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("barrier", "1_105"); // Rebel Barrier
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "211_5"); // Ree-Yees
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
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
    public void ReeYeesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ree-Yees", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.BOUNTY_HUNTER);
        }});
        assertEquals(Species.GRAN, card.getSpecies());
    }

    @Test
    public void ReeYeesMakesBountyHunterHereImmuneToRebelBarrier() {
        var scn = GetScenario();


        assertFalse(RebelBarrierIsPlayableOn(scn, "dengar"));
    }

    @Test
    public void ReeYeesDoesNotProtectStormtrooperFromRebelBarrier() {
        var scn = GetScenario();


        assertTrue(RebelBarrierIsPlayableOn(scn, "trooper"));
    }

    @Test
    public void ReeYeesMayActivateForceWhenDrawingDestinyOfThree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        DrawBattleDestiny(scn, 3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card);
        scn.DSChooseOption("Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ReeYeesMayDrawBottomCardOfUsedPileWhenDrawingDestinyOfThree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        DrawBattleDestiny(scn, 3);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(card);
        scn.DSChooseOption("Used Pile");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
    }

    @Test
    public void ReeYeesOffersNothingWhenDrawingAnotherDestiny() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        DrawBattleDestiny(scn, 4);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("esponses") && scn.DSCardActionAvailable(card));
    }

    private boolean RebelBarrierIsPlayableOn(VirtualTableScenario scn, String characterName) {
        var character = scn.GetDSCard(characterName);
        var barrier = scn.GetLSCard("barrier");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(character);
        scn.MoveCardsToLSHand(barrier);
        scn.EnsureDSForcePile(5);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(character);
        scn.DSChooseCard(dsSite);
        scn.PassForceUseResponses();
        return scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(barrier);
    }

    private void DrawBattleDestiny(VirtualTableScenario scn, int destiny) {
        var card = scn.GetDSCard("card");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, scn.GetDSCard("trooper"), scn.GetDSCard("dengar"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(destiny);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.DSChooseYes();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("esponses") && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }
}
