package com.gempukku.swccgo.cards.set215.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "215_11");
                    put("leia", "8_8");
                    put("chewie", "10_3");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("red6", "2_72");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("kylo", "204_43");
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
    public void HanSoloOptimisticGeneralStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("han").getBlueprint();

        assertEquals("Han Solo, Optimistic General", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_15);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.SCOUT);
            add(Keyword.GENERAL);
        }});
    }

    @Test
    public void HanSoloOptimisticGeneralAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var red6 = scn.GetLSCard("red6");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, red6);
        scn.BoardAsPilot(red6, han);
        assertEquals(6, scn.GetPower(red6));
    }

    @Test
    public void HanSoloOptimisticGeneralCancelsKylosGameTextHereOnly() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var kylo = scn.GetDSCard("kylo");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, kylo);
        scn.MoveCardsToLocation(elsewhere, han);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(kylo.isGameTextCanceled());
        scn.MoveCardsToLocation(site, han);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(kylo.isGameTextCanceled());
    }

    @Test
    public void HanSoloOptimisticGeneralRevealsTopTwoCardsWhenDeployedAndTakesOneIntoHand() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(luke, trooper);
        scn.LSDeployCard(han);
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(han, "Reveal top two cards");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSPass();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke);
        assertEquals(trooper, scn.GetTopOfLSReserveDeck());
    }

    private VirtualTableScenario BattleBeside(String companion) {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, stormtrooper, scn.GetLSCard(companion));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void HanSoloOptimisticGeneralDrawsBattleDestinyIfUnableToOtherwise() {
        assertEquals(1, BattleBeside("trooper").GetLSBattleDestinyCount());
    }

    @Test
    public void HanSoloOptimisticGeneralMayAddDestinyToTotalPowerWithChewieOrEndorLeiaOnly() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        assertTrue(BattleBeside("leia").LSActionAvailable("Add one destiny to total power"));
        assertTrue(BattleBeside("chewie").LSActionAvailable("Add one destiny to total power"));
        assertFalse(BattleBeside("trooper").LSActionAvailable("Add one destiny to total power"));
    }
}
