package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eisley", "1_133");
                    put("cantina", "1_128");
                    put("jundland", "1_130");
                    put("alien", "6_18");
                    put("unique", "1_4");
                    put("ship", "1_147");
                    put("rebel", "1_28");
                    put("filler", "1_19");
                    put("system", "1_127");
                    put("card", "106_1");
                }},
                new HashMap<>() {{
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
    public void ArleilSchousStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Arleil Schous", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        assertEquals(Species.DEFEL, card.getSpecies());
    }


    private VirtualTableScenario justDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("alien"), scn.GetLSCard("unique"), scn.GetLSCard("rebel"));
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("eisley"));
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        assertEquals(force - 4, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ArleilSchousWhenDeployedMayTakeNonUniqueAlienIntoHand() {
        var scn = GetScenario();
        scn = justDeployed();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take card into hand");
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("alien"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("alien"));
    }

    @Test
    public void ArleilSchousMayDeclineToTakeAnAlien() {
        var scn = GetScenario();
        scn = justDeployed();
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("alien"));
    }

    @Test
    public void ArleilSchousAdds2ToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("ship"));
        int power = scn.GetPower(scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ship")));
    }

    private int forceUsedToDeploy(String name, String where, String cardAt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("jundland"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetLSCard("eisley")));
        assertFalse(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetLSCard("jundland")));
        scn.MoveCardsToLocation(scn.GetLSCard(cardAt), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(name), scn.GetLSCard(where));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ArleilSchousYourAliensDeployMinus1ToSameAndAdjacentTatooineSite() {
        var scn = GetScenario();
        assertEquals(1, forceUsedToDeploy("alien", "eisley", "eisley"));
        assertEquals(1, forceUsedToDeploy("alien", "eisley", "cantina"));
        assertEquals(2, forceUsedToDeploy("alien", "cantina", "jundland"));
    }

    @Test
    public void ArleilSchousOtherCharactersPayTheUsualCost() {
        var scn = GetScenario();
        assertEquals(1, forceUsedToDeploy("rebel", "eisley", "eisley"));
    }
    /** Passes responses until the player is offered an action of the card, and returns if that happened. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, null)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
