package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eisley", "1_133");
                    put("cantina", "1_128");
                    put("jundland", "1_130");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("alien", "5_105");
                    put("unique", "1_172");
                    put("ship", "1_302");
                    put("rebel", "1_194");
                    put("filler", "1_179");
                    put("card", "106_11");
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
    public void ChallBekanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Chall Bekan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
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
        assertEquals(Species.MORSEERIAN, card.getSpecies());
    }


    private VirtualTableScenario justDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("alien"), scn.GetDSCard("unique"), scn.GetDSCard("rebel"));
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("eisley"));
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("card")));
        assertEquals(force - 4, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ChallBekanWhenDeployedMayTakeNonUniqueAlienIntoHand() {
        var scn = GetScenario();
        scn = justDeployed();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand");
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("alien"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("alien"));
    }

    @Test
    public void ChallBekanMayDeclineToTakeAnAlien() {
        var scn = GetScenario();
        scn = justDeployed();
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("alien"));
    }

    @Test
    public void ChallBekanAdds2ToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("ship"));
        int power = scn.GetPower(scn.GetDSCard("ship"));
        scn.BoardAsPilot(scn.GetDSCard("ship"), scn.GetDSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("ship")));
    }

    private int forceUsedToDeploy(String name, String where, String cardAt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("jundland"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetLSCard("eisley")));
        assertFalse(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetLSCard("jundland")));
        scn.MoveCardsToLocation(scn.GetLSCard(cardAt), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(name));
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(name), scn.GetLSCard(where));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ChallBekanYourAliensDeployMinus1ToSameAndAdjacentTatooineSite() {
        var scn = GetScenario();
        assertEquals(1, forceUsedToDeploy("alien", "eisley", "eisley"));
        assertEquals(1, forceUsedToDeploy("alien", "eisley", "cantina"));
        assertEquals(2, forceUsedToDeploy("alien", "cantina", "jundland"));
    }

    @Test
    public void ChallBekanOtherCharactersPayTheUsualCost() {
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
