package com.gempukku.swccgo.cards.set12.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("transport", "12_150");
                    put("mosEisley", "1_295");
                    put("cantina", "1_290");
                    put("endor", "8_162");
                    put("tatooine", "1_289");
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
    public void LanaDobreedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("transport").getBlueprint();

        assertEquals("Lana Dobreed", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Three of the owner's characters and one of the opponent's at an exterior site; interrupt in hand. */
    private VirtualTableScenario charactersAtExteriorSite(int force) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("transport"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"),
                scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetLSFiller(1));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.PassBattleActions();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        return scn;
    }

    private void transportFirstTwoToEndor(VirtualTableScenario scn, int destiny) {
        scn.DSPlayCard(scn.GetDSCard("transport"));
        scn.DSChooseCard(scn.GetDSCard("mosEisley"));
        scn.DSChooseCard(scn.GetDSCard("endor"));
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassAllResponses();
    }

    @Test
    public void LanaDobreedTransportsAnyOfYourCharactersFromOneExteriorSiteToAnother() {
        var scn = charactersAtExteriorSite(5);
        var transport = scn.GetDSCard("transport");
        var mosEisley = scn.GetDSCard("mosEisley");
        var endor = scn.GetDSCard("endor");
        scn.DSPlayCard(transport);
        assertTrue(scn.DSHasCardChoiceAvailable(mosEisley));
        assertTrue(scn.DSHasCardChoicesNotAvailable(endor, scn.GetDSCard("cantina")));
        scn.DSChooseCard(mosEisley);

        assertTrue(scn.DSHasCardChoicesAvailable(endor, scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoicesNotAvailable(mosEisley, scn.GetDSCard("cantina"), scn.GetLSStartingLocation(), scn.GetDSCard("tatooine")));
        scn.DSChooseCard(endor);

        assertEquals(3, scn.DSGetChoiceMax());
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSFiller(1)));
        scn.PrepareDSDestiny(2);
        scn.DSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassAllResponses();
        scn.DSExpectDecision("Do you want to use 2 Force");
        scn.DSChooseYes();
        scn.PassAllResponses();

        assertAtLocation(endor, scn.GetDSFiller(1), scn.GetDSFiller(2));
        assertAtLocation(mosEisley, scn.GetDSFiller(3), scn.GetLSFiller(1));
        assertEquals(3, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, transport);
    }

    @Test
    public void LanaDobreedMayTransportAllOfYourCharacters() {
        var scn = charactersAtExteriorSite(5);
        var endor = scn.GetDSCard("endor");
        scn.DSPlayCard(scn.GetDSCard("transport"));
        scn.DSChooseCard(scn.GetDSCard("mosEisley"));
        scn.DSChooseCard(endor);
        scn.PrepareDSDestiny(5);
        scn.DSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(endor, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void LanaDobreedGoesToLostPileIfYouChooseNotToTransport() {
        var scn = charactersAtExteriorSite(5);
        transportFirstTwoToEndor(scn, 2);
        scn.DSExpectDecision("Do you want to use 2 Force");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mosEisley"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        assertEquals(5, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("transport"));
    }

    @Test
    public void LanaDobreedGoesToLostPileIfYouCannotPayTheDestiny() {
        var scn = charactersAtExteriorSite(4);
        transportFirstTwoToEndor(scn, 5);
        assertAtLocation(scn.GetDSCard("mosEisley"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        assertEquals(4, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("transport"));
    }

    @Test
    public void LanaDobreedIsPlayedDuringYourMovePhaseOnly() {
        var scn = charactersAtExteriorSite(5);
        var transport = scn.GetDSCard("transport");
        assertTrue(scn.DSCardPlayAvailable(transport));

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(transport));

        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(transport));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(transport));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(transport));
    }

    @Test
    public void LanaDobreedRequiresYourCharactersAtAnExteriorSite() {
        var scn = charactersAtExteriorSite(5);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("transport")));
    }
}
