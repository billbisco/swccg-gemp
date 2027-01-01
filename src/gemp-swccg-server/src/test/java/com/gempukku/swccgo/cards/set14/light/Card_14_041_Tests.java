package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boomers", "14_41");
                    put("fambaa", "14_59");
                    put("booma", "14_63");
                    put("kaadu", "14_61");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("walker", "3_157");
                    put("vader", "1_168");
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
    public void BigBoomersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("boomers").getBlueprint();

        assertEquals("Big Boomers!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BigBoomersMakesOpponentUseOneForceIfMoreThanOneCardInForcePile() {
        var scn = GetScenario();
        //test1: not with one card in the Force Pile
        //test2: with two: one of them is used
        var boomers = scn.GetLSCard("boomers");

        scn.StartGame();
        scn.MoveCardsToLSHand(boomers);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(boomers, "Make opponent use 1 Force")); //test1
        scn.DSActivateForceCheat(1);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(boomers, "Make opponent use 1 Force")); //test2
        int used = scn.GetDSUsedPileCount();
        scn.LSPlayCard(boomers, "Make opponent use 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount());
        assertEquals(used + 1, scn.GetDSUsedPileCount());
        assertInZone(Zone.USED_PILE, boomers);
    }

    @Test
    public void BigBoomersTakesFambaaOrBoomaIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var boomers = scn.GetLSCard("boomers");
        var fambaa = scn.GetLSCard("fambaa");
        var booma = scn.GetLSCard("booma");
        var kaadu = scn.GetLSCard("kaadu");

        scn.StartGame();
        scn.MoveCardsToLSHand(boomers);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(fambaa, booma, kaadu);
        scn.LSPlayCard(boomers, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(booma);
        scn.PassAllResponses();
        assertInHand(booma);
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void BigBoomersCancelsWeaponDestinyOfYourBoomaToCauseRedraw() {
        var scn = GetScenario();
        //destiny 7 would do nothing against two targets; the re-drawn 1 makes one of them lost
        var boomers = scn.GetLSCard("boomers");
        var fambaa = scn.GetLSCard("fambaa");
        var booma = scn.GetLSCard("booma");
        var luke = scn.GetLSCard("luke");
        var walker = scn.GetDSCard("walker");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(boomers);
        scn.MoveCardsToLocation(dsLocation, fambaa, luke, walker, vader);
        scn.BoardAsPilot(fambaa, luke);
        scn.AttachCardsTo(fambaa, booma);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(booma);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.GetLSAvailableActions().contains("Cancel destiny and cause re-draw"));
        scn.LSPlayCard(boomers, "Cancel destiny and cause re-draw");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(walker, vader));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vader);
        assertInZone(Zone.USED_PILE, boomers);
    }
}
