package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("none", "4_28");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bossk", "4_92");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("fett", "5_91");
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
    public void NoDisintegrationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("none").getBlueprint();

        assertEquals("No Disintegrations!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void NoDisintegrationsDeploysForTwoForce() {
        var scn = GetScenario();
        var none = scn.GetLSCard("none");
        scn.StartGame();
        scn.MoveCardsToLSHand(none);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(none);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, none);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    /** Dark Side battles and Light Side forfeits its character. */
    private VirtualTableScenario Forfeits(String victim, String... darkSide) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("none"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(victim));
        for (String name : darkSide)
        scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard(victim));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void NoDisintegrationsMakesOpponentLoseThreeForceIfRebelOfAbilityMoreThanTwoIsLostInBattleWithBountyHunter() {
        //test1: without Vader the bounty hunter stays
        //test2: Rebel of ability 1; test3: no bounty hunter
        var scn = Forfeits("luke", "bossk", "trooper");
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 3, scn.GetDSLostPileCount());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bossk")); //test1
        assertFalse(Forfeits("rebel", "bossk", "trooper").AwaitingDSForceLossPayment()); //test2
        assertFalse(Forfeits("luke", "vader", "trooper").AwaitingDSForceLossPayment()); //test3
    }

    @Test
    public void NoDisintegrationsAlsoMakesOneBountyHunterOfYourChoiceLostIfVaderOnTable() {
        var scn = Forfeits("luke", "bossk", "fett", "vader");
        var bossk = scn.GetDSCard("bossk");
        var fett = scn.GetDSCard("fett");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(bossk, fett));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(fett);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(fett));
        assertAtLocation(scn.GetDSStartingLocation(), bossk);
    }
}
