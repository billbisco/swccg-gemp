package com.gempukku.swccgo.cards.set103.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Gold Leader In Gold 1 */
public class Card_103_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "103_1"); // Gold Leader In Gold 1
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GoldLeaderInGold1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gold Leader In Gold 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REBEL_LEADER_PACK, card.getExpansionSet());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_WING);
        }});
    }
    @Test
    public void GoldLeaderInGold1PermanentPilotDutchProvidesAbilityTwoAddsPowerAndDrawsBattleDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("card")));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GoldLeaderInGold1BattleDestinyIsNotAddedIfAbleToDrawOtherwise() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("leia"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GoldLeaderInGold1HoldsOnePilotOrPassenger() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("leia"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("card"), scn.GetLSCard("leia")));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }
}
