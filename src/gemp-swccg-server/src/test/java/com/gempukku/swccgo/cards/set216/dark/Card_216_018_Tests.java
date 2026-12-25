package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Shield Gate */
public class Card_216_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scarif", "209_23"); // Scarif
                    put("beach", "209_24"); // Scarif: Beach
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "216_18"); // Shield Gate
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ShieldGateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Shield Gate", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void ShieldGateDeploysOnScarifSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("scarif"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetLSCard("scarif"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("scarif"), scn.GetDSCard("card")));
    }

    private boolean IsBlownAwayAfterForceDrain(int destiny, boolean occupyBeach) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("scarif"));
        scn.MoveLocationToTable(scn.GetLSCard("beach"));
        scn.AttachCardsTo(scn.GetLSCard("scarif"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("scarif"), scn.GetLSCard("xwing"));
        if (occupyBeach) scn.MoveCardsToLocation(scn.GetLSCard("beach"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("scarif"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("blow away")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetDSCard("card"), "blow away");
        scn.PassAllResponses();
        return scn.GetDSCard("card").getZone() == Zone.OUT_OF_PLAY;
    }

    @Test
    public void ShieldGateIsBlownAwayWhenDestinyPlusScarifLocationsOpponentOccupiesExceedsEight() {
        assertFalse(IsBlownAwayAfterForceDrain(7, false));
        assertTrue(IsBlownAwayAfterForceDrain(7, true));
        assertFalse(IsBlownAwayAfterForceDrain(6, true));
    }
}
