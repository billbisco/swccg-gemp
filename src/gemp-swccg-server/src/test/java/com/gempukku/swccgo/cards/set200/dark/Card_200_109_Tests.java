package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Coarse And Rough And Irritating */
public class Card_200_109_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "200_109"); // Coarse And Rough And Irritating
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoarseAndRoughAndIrritatingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coarse And Rough And Irritating", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void CoarseAndRoughAndIrritatingStacksTwoCardsFromReserveDeckFaceUpWhenDeployed() {
        var scn = GetDeployed();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(2, scn.GetStackedCards(scn.GetDSCard("card")).size());
        for (var stacked : scn.GetStackedCards(scn.GetDSCard("card"))) assertInZone(Zone.STACKED, stacked);
    }

    private VirtualTableScenario GetBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.DS, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void CoarseAndRoughAndIrritatingStopsBattleDestinyBeingModifiedAndLimitsEachPlayerToOneDraw() {
        var scn = GetBattle();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        assertInHand(scn.GetDSFiller(1));
        assertEquals(1, scn.GetStackedCards(scn.GetDSCard("card")).size());
        assertEquals(1, scn.GetLSBattleDestinyLimit());
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void CoarseAndRoughAndIrritatingLetsVaderAddToBattleDestinyWhenNotUsed() {
        var scn = GetBattle();
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
    }
}
