package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("been", "14_28");
                    put("chambers", "14_49");
                    put("entrance", "14_50");
                    put("warrior", "12_7");
                    put("jarjar", "11_4");
                    put("luke", "1_19");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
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
    public void RepBeenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("been").getBlueprint();

        assertEquals("Rep Been", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GUNGAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Generation(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), site, scn.LS);
    }

    @Test
    public void RepBeenDeploysForOneLessToUnderwaterSite() {
        var scn = GetScenario();
        //test1: free at the underwater site
        //test2: 1 Force at another site
        var been = scn.GetLSCard("been");
        var chambers = scn.GetLSCard("chambers");

        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        scn.MoveCardsToLSHand(been);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(been);
        assertTrue(scn.LSHasCardChoiceAvailable(chambers)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation())); //test2
        scn.LSChooseCard(chambers);
        scn.PassAllResponses();
        assertAtLocation(chambers, been);
    }

    @Test
    public void RepBeenYourForceGenerationIsPlusOneForEachGunganPresentWhileAtBossNassChambers() {
        var scn = GetScenario();
        //test1: Rep Been himself
        //test2: a second Gungan
        //test3: not another character
        var been = scn.GetLSCard("been");
        var chambers = scn.GetLSCard("chambers");
        var warrior = scn.GetLSCard("warrior");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        assertEquals(2, Generation(scn, chambers), scn.epsilon);
        scn.MoveCardsToLocation(chambers, been);
        assertEquals(3, Generation(scn, chambers), scn.epsilon); //test1
        scn.MoveCardsToLocation(chambers, warrior);
        assertEquals(4, Generation(scn, chambers), scn.epsilon); //test2
        scn.MoveCardsToLocation(chambers, luke);
        assertEquals(4, Generation(scn, chambers), scn.epsilon); //test3
    }

    @Test
    public void RepBeenTakesUnderwaterSiteIntoHandOncePerGameWhileAtBossNassChambers() {
        var scn = GetScenario();
        //test1: only an underwater site
        //test2: once per game
        var been = scn.GetLSCard("been");
        var chambers = scn.GetLSCard("chambers");
        var entrance = scn.GetLSCard("entrance");
        var hallway = scn.GetLSCard("hallway");

        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        scn.MoveCardsToLocation(chambers, been);
        scn.MoveCardsToBottomOfLSReserveDeck(entrance, hallway);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(been, "Take card into hand");
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(entrance);
        scn.PassAllResponses();
        assertInHand(entrance);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(been)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(been));
    }

    @Test
    public void RepBeenCannotTakeSiteWhileElsewhere() {
        var scn = GetScenario();
        var been = scn.GetLSCard("been");
        var chambers = scn.GetLSCard("chambers");

        scn.StartGame();
        scn.MoveLocationToTable(chambers);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), been);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(been));
    }
}
