package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Lord Maul */
public class Card_13_074o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("naboo", "12_78"); // Naboo
                    put("courtyard", "12_81"); // Theed Palace Courtyard
                    put("disarmed", "1_48"); // Disarmed
                    put("lsaber", "1_155"); // Jedi Lightsaber
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "13_74o");
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void LordMaulPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lord Maul", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.REFLECTIONS_III);
            add(Icon.SITH);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceUsedToDeployTo(boolean naboo) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveLocationToTable(scn.GetLSCard("courtyard"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), naboo ? scn.GetLSCard("courtyard") : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void LordMaulPrintedDeploysForTwoLessToNaboo() {
        assertEquals(8 - 2, GetForceUsedToDeployTo(true));
        assertEquals(8, GetForceUsedToDeployTo(false));
    }

    private int GetBattleDestinyAgainst(String opponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard(opponent));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void LordMaulPrintedAddsOneToYourBattleDestiniesWhileWithQuiGon() {
        assertEquals(3 + 1, GetBattleDestinyAgainst("quigon"));
        assertEquals(3, GetBattleDestinyAgainst("luke"));
    }

    @Test
    public void LordMaulPrintedIsImmuneToAttritionLessThanFiveOrSixIfArmedWithLightsaber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("saber"));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }

    @Test
    public void LordMaulPrintedIsImmuneToDisarmed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lsaber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("disarmed")));
    }
}
