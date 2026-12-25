package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_4_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("found", "4_51");
                    put("son", "4_1");
                    put("trooper", "1_28");
                    put("han", "1_11");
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
    public void FoundSomeoneYouHaveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("found").getBlueprint();

        assertEquals("Found Someone You Have", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void FoundSomeoneYouHaveFindsMissingCharacterForThreeForceWithAbilityMoreThanFour() {
        var scn = GetScenario();
        var found = scn.GetLSCard("found");
        var son = scn.GetLSCard("son");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), son);
        scn.MoveCardsToLocation(site, trooper);
        scn.MakeCardGoMissing(trooper);
        scn.MoveCardsToLSHand(found);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(found, "Find missing");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertFalse(trooper.isMissing());
        assertAtLocation(site, trooper);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    private void examineLostPile(VirtualTableScenario scn, PhysicalCardImpl top) {
        var found = scn.GetLSCard("found");

        scn.StartGame();
        scn.MoveCardsToLSHand(found);
        scn.MoveCardsToTopOfLSLostPile(top);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(found, "Examine");
        scn.PassAllResponses();
        System.out.println("DBG "+scn.GetCurrentPlayer().charAt(0)+scn.GetCurrentPhase()+" "+scn.DescribeDecision("Dark Side Player")+" / "+scn.DescribeDecision("Light Side Player"));
        if (scn.LSDecisionAvailable("evealed") || scn.LSDecisionAvailable("op card")) {
            scn.LSDismissRevealedCards();
            scn.PassAllResponses();
        }
        if (scn.DSDecisionAvailable("evealed") || scn.DSDecisionAvailable("op card")) {
            scn.DSDismissRevealedCards();
            scn.PassAllResponses();
        }
        System.out.println("DBG "+scn.GetCurrentPlayer().charAt(0)+scn.GetCurrentPhase()+" "+scn.DescribeDecision("Dark Side Player")+" / "+scn.DescribeDecision("Light Side Player"));
    }

    @Test
    public void FoundSomeoneYouHaveTakesTopCardOfLostPileIntoHandOnlyIfCharacterOfAbilityLessThanThree() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        examineLostPile(scn, trooper);
        assertInHand(trooper);

        var scn2 = GetScenario();
        examineLostPile(scn2, scn2.GetLSCard("han"));
        assertInZone(Zone.LOST_PILE, scn2.GetLSCard("han"));
    }
}
