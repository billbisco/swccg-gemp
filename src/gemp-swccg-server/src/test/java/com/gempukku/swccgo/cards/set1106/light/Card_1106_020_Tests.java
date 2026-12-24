package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DefaultLSGroundLocation);
    }

    private VirtualTableScenario GetScenario(StartingSetup objective) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "1_5");
                    put("chewie", "2_3");
                    put("lando", "5_5");
                    put("leia", "1_17");
                    put("sense", "1_109");
                    put("artoo", "2_14");
                    put("luke", "1_19");
                    put("seeking", "1106_20");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                objective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SeekingAnAudienceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("seeking").getBlueprint();

        assertEquals("Seeking An Audience", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SeekingAnAudienceDeploysOnTable() {
        var scn = GetScenario();
        var seeking = scn.GetLSCard("seeking");

        scn.StartGame();
        scn.MoveCardsToLSHand(seeking);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(seeking));
        scn.LSPlayCard(seeking);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, seeking);
    }

    /** With the objective on table, in the given phase of your turn and with the five named characters in Reserve Deck. */
    private VirtualTableScenario readyWithObjective(Phase phase) {
        var scn = GetScenario(StartingSetup.ProfitObjective);
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("seeking"));
        scn.SkipToLSTurn(phase);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("threepio"), scn.GetLSCard("chewie"), scn.GetLSCard("lando"),
                scn.GetLSCard("leia"), scn.GetLSCard("artoo"), scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void SeekingAnAudienceDeploysOneOfFiveCharactersFromReserveDeckOncePerDeployPhase() {
        var scn = readyWithObjective(Phase.DEPLOY);
        var seeking = scn.GetLSCard("seeking");
        var chewie = scn.GetLSCard("chewie");

        scn.LSUseCardAction(seeking, "Deploy card from Reserve Deck");
        for (String name : new String[]{"threepio", "chewie", "lando", "leia", "artoo"}) {
            assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard(name)));
        }
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(chewie);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), chewie);

        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(seeking, "Deploy card from Reserve Deck"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(seeking, "Deploy card from Reserve Deck"));
    }

    @Test
    public void SeekingAnAudienceDeploysFromReserveDeckOnlyInYourDeployPhase() {
        var scn = readyWithObjective(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("seeking"), "Deploy card from Reserve Deck"));
    }

    @Test
    public void SeekingAnAudienceAlsoWorksWithTheFlippedObjective() {
        var scn = GetScenario(StartingSetup.ProfitObjective);
        var objective = scn.GetLSCard("profit");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("seeking"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLSHand(han);
        scn.MoveCardsToLocation(scn.GetLSCard("palace"), han);
        assertEquals(Title.Or_Be_Destroyed, objective.getBlueprint().getTitle());
        scn.PassResponses();
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(Title.Or_Be_Destroyed, objective.getBlueprint().getTitle());
        scn.EnsureLSForcePile(4);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("seeking"), "Deploy card from Reserve Deck"));
    }

    @Test
    public void SeekingAnAudienceDoesNotDeployFromReserveDeckWithoutTheObjective() {
        var scn = GetScenario();
        var seeking = scn.GetLSCard("seeking");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(seeking);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("chewie"));
        assertFalse(scn.LSCardActionAvailable(seeking));
    }

    @Test
    public void SeekingAnAudienceGoesOutOfPlayToTakeACharacterFromLostPileIntoHand() {
        var scn = GetScenario();
        var seeking = scn.GetLSCard("seeking");
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(seeking);
        scn.MoveCardsToTopOfLSLostPile(luke, sense);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(seeking, "Place out of play");
        scn.PassAllResponsesUntil("Choose card");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, sense));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke);
        assertInZone(Zone.OUT_OF_PLAY, seeking);
    }
}
