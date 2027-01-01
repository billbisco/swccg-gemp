package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** What Chance Do We Have? */
public class Card_206_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "206_6"); // What Chance Do We Have?
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WhatChanceDoWeHaveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("What Chance Do We Have?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side is about to lose the given amount of Force to a card of Dark Side's, not a Force drain, in Dark Side's control phase. */
    private VirtualTableScenario GetForceLoss(boolean occupying, boolean opponentOccupiesMore, int amount) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        if (occupying) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        if (opponentOccupiesMore) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new LoseForceEffect(new TopLevelGameTextAction(scn.GetDSCard("vader"), scn.DS, scn.GetDSCard("vader").getCardId()), scn.LS, amount));
        return scn;
    }

    @Test
    public void WhatChanceDoWeHaveReducesForceLossByNumberOfBattlegroundsOccupied() {
        var scn = GetForceLoss(true, false, 3);
        int life = scn.GetLSLifeForceRemaining();
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reduce Force loss by 1")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reduce Force loss by 1");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void WhatChanceDoWeHaveIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void WhatChanceDoWeHaveDoesNotReduceForceLossWhenOpponentOccupiesMoreBattlegrounds() {
        var scn = GetForceLoss(true, true, 3);
        int life = scn.GetLSLifeForceRemaining();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 3, scn.GetLSLifeForceRemaining());
    }
}
