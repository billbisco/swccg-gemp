package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_40");
                    put("luke", "1_19");
                    put("racer", "11_47");
                    put("arena", "11_44");
                    put("boonta", "11_24");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("attack", "11_81");
                    put("dsracer", "11_98");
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
    public void TooCloseForComfortStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void VaderSwingsAtLuke(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, scn.GetLSCard("luke"));
        scn.AttachCardsTo(vader, scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PrepareDSDestiny(7);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
    }

    @Test
    public void TooCloseForComfortUsedLetsTargetingContinueWhenOpponentUsesTwoForce() {
        var scn = GetScenario();
        //test1: 2 Force used, Luke is still hit
        VaderSwingsAtLuke(scn);
        int before = scn.GetDSForcePileCount();
        scn.DSChoose("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(2, before - scn.GetDSForcePileCount()); //test1
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(scn.GetLSCard("card"), scn.GetTopOfLSUsedPile());
    }

    @Test
    public void TooCloseForComfortUsedCancelsTargetingWhenOpponentDeclinesToPay() {
        var scn = GetScenario();
        VaderSwingsAtLuke(scn);
        int before = scn.GetDSForcePileCount();
        scn.DSChoose("Cancel targeting");
        scn.PassAllResponses();
        assertEquals(before, scn.GetDSForcePileCount());
        assertFalse(scn.GetLSCard("luke").isHit());
        assertTrue(scn.IsActiveBattle());
    }

    /** A podrace with a race destiny on Light Side's Podracer; Dark Side plays its Interrupt on it. */
    private void RaceInterruptIsPlayed(VirtualTableScenario scn, PhysicalCardImpl attack, String text) {
        var arena = scn.GetLSCard("arena");
        var racer = scn.GetLSCard("racer");
        var boonta = scn.GetLSCard("boonta");
        var destiny = scn.GetLSFiller(1);
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(attack);
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, racer, scn.GetDSCard("dsracer"));
        scn.AttachCardsTo(arena, boonta);
        scn.gameState().setPodraceStarted(boonta);
        scn.EnsureDSForcePile(3);
        scn.StackCardsOn(racer, destiny);
        destiny.setRaceDestinyForPlayer(VirtualTableScenario.LS);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(attack, text);
        scn.DSChooseCard(racer);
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
    public void TooCloseForComfortLostCancelsHitRacer() {
        var scn = GetScenario();
        //test1: Hit Racer is canceled and the Podracer not damaged
        var card = scn.GetLSCard("card");
        var attack = scn.GetDSCard("attack");
        RaceInterruptIsPlayed(scn, attack, "Target a Podracer");
        PassUntilLSMayPlay(scn, card);
        scn.LSPlayCard(card, "Cancel");
        scn.PassAllResponses();
        assertEquals(card, scn.GetTopOfLSLostPile());
        assertEquals(attack, scn.GetTopOfDSLostPile()); //test1
        assertFalse(scn.GetLSCard("racer").isDamaged());
    }
}
