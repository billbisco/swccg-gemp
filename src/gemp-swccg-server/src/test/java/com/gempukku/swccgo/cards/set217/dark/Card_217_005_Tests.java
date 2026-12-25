package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Burg */
public class Card_217_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "217_5"); // Burg
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BurgStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Burg", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_17);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
        assertEquals(Species.DEVARONIAN, card.getSpecies());
    }

    @Test
    public void BurgOncePerBattleMayUseOneForceToBePowerPlusTwoAndOpponentMayUseOneForceToMakeItMinusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("card"), "power -2");
        scn.PassAllResponses();
        assertEquals(6 - 2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "power +2");
        scn.PassAllResponses();
        assertEquals(6 - 2 + 2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card"), "power -2"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "power +2"));
    }

    private VirtualTableScenario GetEndOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        while (scn.DSGetMultipleChoices() == null || scn.DSGetMultipleChoices().size() != 2)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void BurgAtEndOfYourTurnUsesOneForceOrIsPlacedInUsedPile() {
        var scn = GetEndOfTurn();
        int force = scn.GetDSForcePileCount();
        scn.DSChooseOption("Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn = GetEndOfTurn();
        scn.DSChooseOption("Used Pile");
        scn.PassAllResponses();
        assertNotAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
    }
}
