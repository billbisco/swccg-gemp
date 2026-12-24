package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("defer", "12_43");
                    put("senator", "12_8");
                    put("senator2", "12_11");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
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
    public void IWillNotDeferStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("defer").getBlueprint();

        assertEquals("I Will Not Defer", card.getTitle());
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
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void IWillNotDeferPlacingSenatorHereAddsTwoToNextForceDrainAtBattlegroundOnly() {
        var scn = GetScenario();
        //test1: the first Force drain at a battleground is +2; no second senator may be placed
        //test2: the next one is not
        var defer = scn.GetLSCard("defer");
        var senator = scn.GetLSCard("senator");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(defer);
        scn.MoveCardsToLSHand(senator, scn.GetLSCard("senator2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(defer);
        scn.LSChooseCard(senator);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(defer, senator));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(defer));
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1 + 2, scn.GetForceDrainTotal()); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }

    /** Dark Side initiates a battle; says whether Light Side may use I Will Not Defer, and uses it. */
    private boolean ActivatesTwo(String stacked) {
        var scn = GetScenario();
        var defer = scn.GetLSCard("defer");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(defer);
        if (!stacked.isEmpty())
        scn.StackCardsOn(defer, scn.GetLSCard(stacked));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        int force = scn.GetLSForcePileCount();
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(defer);
            if (offeredNow) {
                scn.LSUseCardAction(defer);
                scn.LSDecided(2);
                scn.PassAllResponses();
                assertEquals(force + 2, scn.GetLSForcePileCount());
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void IWillNotDeferWithPeaceAgendaHereMayActivateTwoForceWhenOpponentInitiatesBattle() {
        //test1: peace agenda here; test2: nothing here
        assertTrue(ActivatesTwo("senator")); //test1
        assertFalse(ActivatesTwo("")); //test2
    }
}
