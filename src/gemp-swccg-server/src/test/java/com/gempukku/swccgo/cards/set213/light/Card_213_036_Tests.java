package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Chewbacca (V) */
public class Card_213_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_36"); // Chewbacca
                    put("falcon", "1_143"); // Millennium Falcon
                    put("ywing", "1_147"); // Y-wing
                    put("han", "1_11"); // Han Solo
                    put("houjix", "2_50"); // Houjix
                    put("kessel", "1_126"); // Kessel
                    put("run", "1_52"); // Kessel Run
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("lost", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ChewbaccaVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Chewbacca", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REBEL);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.CHEWIE);
        }});
    }

    @Test
    public void ChewbaccaVAddsThreeToPowerOfFalcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("falcon"))); // the Falcon has power 3
    }

    @Test
    public void ChewbaccaVAddsTwoToPowerOfOtherStarships() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ywing")));
    }

    @Test
    public void ChewbaccaVMakesOwnDejariksDestinyPlusTwoDuringBattleHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLSHand(scn.GetLSCard("houjix"));
        assertEquals(1, scn.game().getModifiersQuerying().getDestiny(scn.gameState(), scn.GetLSCard("houjix")), VirtualTableScenario.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(3, scn.game().getModifiersQuerying().getDestiny(scn.gameState(), scn.GetLSCard("houjix")), VirtualTableScenario.epsilon);
    }

    @Test
    public void ChewbaccaVDeploysAsReactForTwoLessToSameLocationAsHan() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void ChewbaccaVDeploysAsReactForOneLessElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    /** Dark Side tries to retrieve 1 Force while Light Side has or has not completed a Kessel Run. */
    private VirtualTableScenario GetRetrieval(boolean completed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        if (completed) scn.game().getModifiersQuerying().completedUtinniEffect(scn.LS, scn.GetLSCard("run"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new RetrieveForceEffect(new TopLevelGameTextAction(scn.GetDSCard("vader"), scn.DS, scn.GetDSCard("vader").getCardId()), scn.DS, 1));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ChewbaccaVCancelsOpponentsForceRetrievalAfterCompletedKesselRun() {
        var scn = GetRetrieval(true);
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ChewbaccaVLeavesOpponentsForceRetrievalWithoutCompletedKesselRun() {
        var scn = GetRetrieval(false);
        assertEquals(0, scn.GetDSLostPileCount());
    }
}
