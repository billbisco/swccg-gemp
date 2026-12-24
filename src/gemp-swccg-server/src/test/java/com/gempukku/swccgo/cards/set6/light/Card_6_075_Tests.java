package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_75");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("prison", "208_54");
                    put("trooper", "1_194");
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
    public void SomeoneWhoLovesYouStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void HanForfeitedInBattle(VirtualTableScenario scn, boolean withLeia) {
        var han = scn.GetLSCard("han");
        var card = scn.GetLSCard("card");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, scn.GetDSCard("vader"));
        if (withLeia) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        }
        scn.MoveCardsToLSHand(card);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(han);
    }

    /** Passes responses until the player may play the card (or use its text). */
    private void PassUntilLSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40; ++i) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSGetDecision() instanceof CardActionSelectionDecision && scn.LSCardActionAvailable(card)) {
                return;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        fail();
    }

    @Test
    public void SomeoneWhoLovesYouPlacesJustLostHanInUsedPileWhenLeiaOnTable() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var card = scn.GetLSCard("card");
        HanForfeitedInBattle(scn, true);
        PassUntilLSMayPlay(scn, card);
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(han));
        assertFalse(scn.GetLSLostPile().contains(han));
    }

    @Test
    public void SomeoneWhoLovesYouIsNotOfferedForJustLostHanWithoutLeia() {
        var scn = GetScenario();
        HanForfeitedInBattle(scn, false);
        for (int i = 0; i < 20 && !scn.AwaitingLSBattlePhaseActions(); ++i) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSGetDecision() instanceof CardActionSelectionDecision) {
                assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
    }

    @Test
    public void SomeoneWhoLovesYouReleasesCaptiveHanWhereLeiaIsPresent() {
        var scn = GetScenario();
        //test1: not while Leia is elsewhere
        //test2: released once she is there
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var fett = scn.GetDSCard("fett");
        var card = scn.GetLSCard("card");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, fett);
        scn.CaptureCardWith(fett, han);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(card)); //test1
        scn.MoveCardsToLocation(site, leia);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChoose("Rally");
        scn.PassAllResponses();
        assertFalse(han.isCaptive()); //test2
    }

    @Test
    public void SomeoneWhoLovesYouCancelsForceDrainAtPrisonOnly() {
        var scn = GetScenario();
        //test1: not at another site
        //test2: at the Interrogation Room
        var prison = scn.GetDSCard("prison");
        var card = scn.GetLSCard("card");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(prison, scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSExpectDecision("response");
        assertFalse(scn.LSCardPlayAvailable(card)); //test1
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        int before = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(prison);
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(before, scn.GetLSLostPileCount()); //test2
    }
}
