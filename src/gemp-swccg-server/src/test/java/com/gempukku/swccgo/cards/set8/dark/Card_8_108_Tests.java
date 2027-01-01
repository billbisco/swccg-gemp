package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Navy Trooper Fenson */
public class Card_8_108_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("scout", "3_16"); // Rebel Scout
                    put("wicket", "8_32"); // Wicket
                    put("landing", "8_77"); // Endor: Rebel Landing Site (Forest)
                    put("edge", "1_101"); // On The Edge
                    put("offEdge", "5_59"); // Off The Edge
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "8_108"); // Navy Trooper Fenson
                    put("bunker", "8_160"); // Endor: Bunker
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_164"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NavyTrooperFensonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Navy Trooper Fenson", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
        }});
    }

    /** The Force you use to deploy this character to this site while Fenson is at Bunker or elsewhere. */
    private int GetForceUsed(String character, String site, boolean fensonAtBunker) {
        var scn = GetScenario();
        var clearing = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetLSCard("landing"));
        scn.MoveCardsToLocation(fensonAtBunker ? scn.GetDSCard("bunker") : clearing, scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(site.equals("landing") ? scn.GetLSCard("landing") : site.equals("walkway") ? scn.GetLSStartingLocation() : clearing);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void NavyTrooperFensonAddsTwoToDeployCostOfOpponentsCharactersToEndorSitesWhileAtBunker() {
        assertEquals(3, GetForceUsed("han", "clearing", false));
        assertEquals(3 + 2, GetForceUsed("han", "clearing", true));
    }

    @Test
    public void NavyTrooperFensonDoesNotAffectDeployCostToRebelLandingSiteOrOtherPlanets() {
        assertEquals(3, GetForceUsed("han", "landing", true));
        assertEquals(3, GetForceUsed("han", "walkway", true));
    }

    @Test
    public void NavyTrooperFensonDoesNotAffectDeployCostOfEwoksSpiesOrScouts() {
        assertEquals(3, GetForceUsed("wicket", "clearing", true));
        assertEquals(3, GetForceUsed("leia", "clearing", true)); // spy
        assertEquals(2, GetForceUsed("scout", "clearing", true));
    }

    /** Luke survives On The Edge after you chose 5 and drew destiny 6. */
    private int GetForceRetrievedWithOnTheEdge(boolean withFenson) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        if (withFenson)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.MoveCardsToLSHand(scn.GetLSCard("edge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(scn.GetLSCard("edge"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.LSDecided(5);
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        return 8 + 1 - scn.GetLSLostPileCount();
    }

    @Test
    public void NavyTrooperFensonSubtractsThreeFromForceRetrievedWithOnTheEdge() {
        assertEquals(5, GetForceRetrievedWithOnTheEdge(false));
        assertEquals(5 - 3, GetForceRetrievedWithOnTheEdge(true));
    }

    /** Han (destiny 1) goes Off The Edge with a destiny draw of 6. */
    private int GetForceRetrievedWithOffTheEdge(boolean withFenson) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        if (withFenson)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.MoveCardsToLSHand(scn.GetLSCard("offEdge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(scn.GetLSCard("offEdge"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        return 8 + 1 - scn.GetLSLostPileCount();
    }

    @Test
    public void NavyTrooperFensonSubtractsThreeFromForceRetrievedWithOffTheEdge() {
        assertEquals(5, GetForceRetrievedWithOffTheEdge(false));
        assertEquals(5 - 3, GetForceRetrievedWithOffTheEdge(true));
    }
}
