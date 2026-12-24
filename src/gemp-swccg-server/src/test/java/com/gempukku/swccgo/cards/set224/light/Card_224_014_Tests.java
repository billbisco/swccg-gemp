package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_224_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rushing", "224_14");
                    put("panaka", "12_2");
                    put("rifle", "1_153");
                }},
                new HashMap<>(),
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
    public void CorporalRushingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rushing").getBlueprint();

        assertEquals("Corporal Rushing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
    }

    /** Passes responses until Corporal Rushing may add to a destiny. */
    private void PassResponsesUntilRushingMayRespond(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.GetLSAvailableActions().contains("Add 1 to destiny")); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void CorporalRushingAddsOneToDestinyOnlyOncePerTurn() {
        var scn = GetScenario();
        //test1: may add to the weapon destiny
        //test2: not again to the battle destiny in the same turn
        var rushing = scn.GetLSCard("rushing");
        var panaka = scn.GetLSCard("panaka");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rushing, panaka, scn.GetDSFiller(1));
        scn.AttachCardsTo(rushing, rifle);
        scn.EnsureLSForcePile(8);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(rifle);
        scn.LSChooseCard(scn.GetDSFiller(1));
        PassResponsesUntilRushingMayRespond(scn);
        scn.LSUseCardAction(rushing, "Add 1 to destiny"); //test1
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareLSDestiny(1);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(rushing)); //test2
    }

    @Test
    public void CorporalRushingMayAddOneToBattleDestinyIfNotUsedThisTurn() {
        var scn = GetScenario();
        var rushing = scn.GetLSCard("rushing");
        var panaka = scn.GetLSCard("panaka");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rushing, panaka, scn.GetDSFiller(1));
        scn.AttachCardsTo(rushing, rifle);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareLSDestiny(1);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        PassResponsesUntilRushingMayRespond(scn);
        assertTrue(scn.LSCardActionAvailable(rushing, "Add 1 to destiny"));
    }
}
