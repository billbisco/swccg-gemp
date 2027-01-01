package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_39_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pile", "4_39");
                    put("jungle", "4_86");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cave", "4_158");
                    put("warrior", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("dsalter", "1_234");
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
    public void StonePileStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pile").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private void DeployStonePile(VirtualTableScenario scn, PhysicalCardImpl site) {
        var pile = scn.GetLSCard("pile");
        var jungle = scn.GetLSCard("jungle");
        var cave = scn.GetDSCard("cave");
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLSHand(pile);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pile);
        assertTrue(scn.LSHasCardChoicesAvailable(jungle, cave));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, pile));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void StonePileDeploysOnAnyDagobahSiteForTwoForceAndStacksTwoCardsFromOpponentsHandFaceDown() {
        var scn = GetScenario();
        var pile = scn.GetLSCard("pile");
        var cave = scn.GetDSCard("cave");
        var warrior = scn.GetDSCard("warrior");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToDSHand(vader, tarkin, warrior);
        DeployStonePile(scn, cave);
        assertEquals(2, scn.GetStackedCards(pile).size());
        assertEquals(1, scn.GetDSHandCount());
        for (var card : scn.GetStackedCards(pile)) {
            assertEquals(scn.DS, card.getOwner());
            assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
        }
    }

    @Test
    public void StonePileStacksOnlyCardInOpponentsHandWhenThereIsJustOne() {
        var scn = GetScenario();
        var pile = scn.GetLSCard("pile");
        var jungle = scn.GetLSCard("jungle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSHand(vader);
        DeployStonePile(scn, jungle);
        assertEquals(1, scn.GetStackedCards(pile).size());
        assertTrue(scn.IsStackedOn(pile, vader));
    }

    @Test
    public void StonePileIsCanceledAndReturnsCardsWhenOpponentOccupiesTheSite() {
        var scn = GetScenario();
        //test1: Light Side occupying the site too does not help
        //test2: both cards go back to Dark Side's hand
        var pile = scn.GetLSCard("pile");
        var jungle = scn.GetLSCard("jungle");
        var luke = scn.GetLSCard("luke");
        var warrior = scn.GetDSCard("warrior");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToDSHand(vader, tarkin);
        DeployStonePile(scn, jungle);
        assertEquals(0, scn.GetDSHandCount());
        scn.MoveCardsToLocation(jungle, luke, warrior);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pile); //test1
        assertInHand(vader, tarkin); //test2
        assertEquals(2, scn.GetDSHandCount());
    }

    @Test
    public void StonePileStaysWhileOpponentOccupiesOtherDagobahSite() {
        var scn = GetScenario();
        var pile = scn.GetLSCard("pile");
        var jungle = scn.GetLSCard("jungle");
        var cave = scn.GetDSCard("cave");
        var warrior = scn.GetDSCard("warrior");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToDSHand(vader, tarkin);
        DeployStonePile(scn, jungle);
        scn.MoveCardsToLocation(cave, warrior);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, pile));
        assertEquals(2, scn.GetStackedCards(pile).size());
    }

    @Test
    public void StonePileReturnsCardsWhenItLeavesTableOtherwise() {
        var scn = GetScenario();
        var pile = scn.GetLSCard("pile");
        var jungle = scn.GetLSCard("jungle");
        var warrior = scn.GetDSCard("warrior");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var dsalter = scn.GetDSCard("dsalter");

        scn.StartGame();
        scn.MoveCardsToDSHand(vader, tarkin);
        DeployStonePile(scn, jungle);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.MoveCardsToDSHand(dsalter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(dsalter);
        scn.DSChooseCard(pile);
        scn.DSChooseCard(warrior);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pile);
        assertInHand(vader, tarkin);
    }
}
