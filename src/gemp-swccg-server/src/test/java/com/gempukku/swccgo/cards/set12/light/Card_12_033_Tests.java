package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "12_22");
                    put("throne", "12_83");
                    put("card", "12_33");
                }},
                new HashMap<>() {{
                    put("argente", "12_116");
                    put("tagge", "1_178");
                    put("vader", "1_168");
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
    public void YaneStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Yane", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.HANDMAIDEN);
            add(Keyword.MUSICIAN);
        }});
    }


    private int forceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl site, String name) {
        scn.MoveCardsToDSHand(scn.GetDSCard(name));
        scn.DSActivateForceCheat(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(name), site);
        assertAtLocation(site, scn.GetDSCard(name));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void YaneOpponentsRepublicCharacterDeploysPlus1ToHerTheedPalaceSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("card"));
        assertEquals(4, forceUsedToDeploy(scn, scn.GetLSCard("throne"), "argente"));
    }

    @Test
    public void YaneOpponentsNonRepublicCharacterPaysTheUsualCost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("card"));
        assertEquals(3, forceUsedToDeploy(scn, scn.GetLSCard("throne"), "tagge"));
    }

    @Test
    public void YaneDoesNotChangeDeployCostElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("card"));
        assertEquals(3, forceUsedToDeploy(scn, scn.GetDSStartingLocation(), "argente"));
    }

    @Test
    public void YaneDeployCostAndForfeitChangeAtSameSiteAsAmidalaOnly() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(site, scn.GetLSCard("amidala"));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("card")));
        assertEquals(4, forceUsedToDeploy(scn, site, "argente"));
    }

    @Test
    public void YaneForfeitIsPlus3AtTheedPalaceSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("card"));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("card")));
    }

    private VirtualTableScenario forfeitedInBattle(int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.DrainLSForcePileTo(force);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void YaneMayUse2ForceToPlaceHerInUsedPileWhenJustLostInBattle() {
        var scn = GetScenario();
        scn = forfeitedInBattle(2);
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void YaneStaysInLostPileWhenDeclined() {
        var scn = GetScenario();
        scn = forfeitedInBattle(2);
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSForcePileCount());
    }

    @Test
    public void YaneMayNotBePlacedInUsedPileWithOnly1Force() {
        var scn = GetScenario();
        scn = forfeitedInBattle(1);
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("card")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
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
