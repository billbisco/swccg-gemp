package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("prey", "1_146");
                    put("capital", "9_74");
                }},
                new HashMap<>() {{
                    put("slug", "4_112");
                    put("hoth", "3_143");
                    put("bigone", "4_156");
                    put("belly", "4_157");
                }},
                10, 10,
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
    public void SpaceSlugStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("slug").getBlueprint();

        assertEquals("Space Slug", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getSpecialDefenseValue(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.SPACE); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Hoth, the Big One and its Belly, the Space Slug and the opponent's starfighter at the Big One. */
    private VirtualTableScenario SlugAndPrey() {
        var scn = GetScenario();
        var bigone = scn.GetDSCard("bigone");
        scn.StartGame();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(bigone);
        scn.MoveLocationToTable(scn.GetDSCard("belly"));
        scn.MoveCardsToLocation(bigone, scn.GetDSCard("slug"), scn.GetLSCard("prey"));
        return scn;
    }

    private void Attack(VirtualTableScenario scn, int destiny1, int destiny2) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(destiny1);
        scn.PrepareDSDestiny(destiny2);
        scn.DSUseCardAction(scn.GetDSCard("slug"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
    }

    @Test
    public void SpaceSlugDeploysOnlyAtBigOne() {
        var scn = GetScenario();
        var slug = scn.GetDSCard("slug");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("bigone"));
        scn.MoveCardsToDSHand(slug);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(2);
        scn.DSDeployCard(slug);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("bigone"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bigone"), slug);
    }

    @Test
    public void SpaceSlugEatsDefeatedStarfighterIfOpponentOfVictimChooses() {
        var scn = SlugAndPrey();
        //test1: two destiny, 2 + 3, is more than defense value 4
        Attack(scn, 2, 3);
        scn.DSExpectDecision("instead of eaten?");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("prey")); //test1
    }

    @Test
    public void SpaceSlugRelocatesDefeatedStarfighterToBellyIfOpponentOfVictimChooses() {
        var scn = SlugAndPrey();
        Attack(scn, 2, 3);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("belly"), scn.GetLSCard("prey"));
    }

    @Test
    public void SpaceSlugDoesNotDefeatStarfighterIfTotalOfTwoDestinyIsEqualToDefenseValue() {
        var scn = SlugAndPrey();
        Attack(scn, 2, 2);
        assertAtLocation(scn.GetDSCard("bigone"), scn.GetLSCard("prey"), scn.GetDSCard("slug"));
    }

    @Test
    public void SpaceSlugDoesNotAttackCapitalStarship() {
        var scn = SlugAndPrey();
        var slug = scn.GetDSCard("slug");
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("prey"));
        scn.MoveCardsToLocation(scn.GetDSCard("bigone"), scn.GetLSCard("capital"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(slug, "Initiate attack"));
    }

    @Test
    public void SpaceSlugMayCloseOrOpenMouthOncePerTurn() {
        var scn = SlugAndPrey();
        //test1: closed; no second action that turn
        //test2: may open it in the next turn
        var slug = scn.GetDSCard("slug");
        assertFalse(slug.isMouthClosed());
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(slug, "Close mouth");
        scn.PassAllResponses();
        assertTrue(slug.isMouthClosed()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(slug, "mouth"));
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("prey"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        scn.DSUseCardAction(slug, "Open mouth");
        scn.PassAllResponses();
        assertFalse(slug.isMouthClosed()); //test2
    }
}
