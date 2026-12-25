package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Admiral Chiraneau */
public class Card_9_097_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "9_97"); // Admiral Chiraneau
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "2_155"); // Victory-Class Star Destroyer
                    put("destroyer3", "7_302"); // Death Squadron Star Destroyer
                    put("tie", "4_172"); // TIE Avenger
                    put("tatooine", "1_289"); // Tatooine
                    put("kessel", "1_288"); // Kessel
                    put("coruscant", "12_165"); // Coruscant
                    put("dreadnaught", "106_13"); // Dreadnaught-Class Heavy Cruiser
                    put("naboo", "12_169"); // Naboo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralChiraneauStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Admiral Chiraneau", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
        }});
    }

    @Test
    public void AdmiralChiraneauAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("destroyer")));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        assertEquals(8 + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    @Test
    public void AdmiralChiraneauAddsOneToForceDrainsWherePilotingAndAtOtherBattlegroundSystemsControlledByStarDestroyerWithinTwoParsecs() {
        var scn = GetScenario();
        //test1: here; test2: Kessel, 1 parsec away; test3: Coruscant, 7 parsecs away; test4: not controlled by a Star Destroyer
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("destroyer2"));
        scn.MoveCardsToLocation(scn.GetDSCard("coruscant"), scn.GetDSCard("destroyer3"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("dreadnaught"));
        float tatooine = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.DS);
        float kessel = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("kessel"), scn.DS);
        float coruscant = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("coruscant"), scn.DS);
        float naboo = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("naboo"), scn.DS);
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        assertEquals(tatooine + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.DS), scn.epsilon); //test1
        assertEquals(kessel + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("kessel"), scn.DS), scn.epsilon); //test2
        assertEquals(coruscant, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("coruscant"), scn.DS), scn.epsilon); //test3
        assertEquals(naboo, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("naboo"), scn.DS), scn.epsilon); //test4
    }

    @Test
    public void AdmiralChiraneauDoesNotAddToForceDrainsWhenPilotingCapitalStarshipThatIsNotStarDestroyer() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("dreadnaught"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("destroyer2"));
        float tatooine = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.DS);
        float kessel = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("kessel"), scn.DS);
        scn.BoardAsPilot(scn.GetDSCard("dreadnaught"), scn.GetDSCard("card"));
        assertEquals(5 + 3, scn.GetPower(scn.GetDSCard("dreadnaught")));
        assertEquals(tatooine, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.DS), scn.epsilon);
        assertEquals(kessel, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("kessel"), scn.DS), scn.epsilon);
    }
}
