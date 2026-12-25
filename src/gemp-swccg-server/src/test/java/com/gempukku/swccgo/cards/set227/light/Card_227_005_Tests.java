package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "227_5");
                    put("bowcaster", "8_86");
                    put("wuta", "8_33");
                    put("forest", "8_74");
                    put("bunker", "8_70");
                    put("charges", "8_43");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
                    put("lost", "1_194");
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
    public void ChewbaccaOfKashyyykStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chewie").getBlueprint();

        assertEquals("Chewbacca Of Kashyyyk", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_27);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysWutaHereOncePerTurn() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var bowcaster = scn.GetLSCard("bowcaster");
        var wuta = scn.GetLSCard("wuta");
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, chewie);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToBottomOfLSReserveDeck(wuta, bowcaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(chewie, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(wuta);
        scn.PassAllResponses();
        assertAtLocation(forest, wuta);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(chewie, "Deploy"));
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysBowcasterFromLostPileForOneForceLost() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var bowcaster = scn.GetLSCard("bowcaster");
        var trooper = scn.GetLSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, chewie, trooper);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSLostPile(bowcaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(chewie, "Deploy card from Lost Pile");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseCard(bowcaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chewie, bowcaster));
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ChewbaccaOfKashyyykKeepsCharactersHereFromBeingExcludedFromBattle() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetLSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, chewie, trooper);
        assertTrue(scn.game().getModifiersQuerying().mayNotBeExcludedFromBattle(scn.gameState(), trooper));
        scn.MoveCardsToLocation(lsSite, trooper);
        assertFalse(scn.game().getModifiersQuerying().mayNotBeExcludedFromBattle(scn.gameState(), trooper));
    }

    /** Light Side may 'blow away' Bunker with Charges (or not); Dark Side then retrieves 1 Force at Tatooine: Marketplace. */
    private int CardsRetrieved(boolean bunkerBlownAway) {
        var scn = GetScenario();
        var bunker = scn.GetLSCard("bunker");
        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("imperial"));
        scn.AttachCardsTo(bunker, scn.GetLSCard("charges"));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (bunkerBlownAway) {
            scn.PrepareLSDestiny(7);
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(scn.GetLSCard("charges"));
            scn.PassAllResponses();
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertTrue(bunker.isBlownAway());
        }
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Retrieve 1 Force");
        scn.PassAllResponses();
        return lost - scn.GetDSLostPileCount();
    }

    @Test
    public void ChewbaccaOfKashyyykCancelsOpponentsRetrievalIfBunkerHasBeenBlownAway() {
        assertEquals(0, CardsRetrieved(true));
        assertEquals(1, CardsRetrieved(false));
    }
}
