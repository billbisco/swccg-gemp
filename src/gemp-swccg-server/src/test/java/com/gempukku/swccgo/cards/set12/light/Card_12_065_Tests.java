package com.gempukku.swccgo.cards.set12.light;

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

public class Card_12_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("transport", "12_65");
                }},
                new HashMap<>() {{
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
    public void OdinNesloorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("transport").getBlueprint();

        assertEquals("Odin Nesloor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveCardsToLSHand(scn.GetLSCard("transport"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"),
                scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.PassBattleActions();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        return scn;
    }

    private void transportFirstTwoToEndor(VirtualTableScenario scn, int destiny) {
        scn.LSPlayCard(scn.GetLSCard("transport"));
        scn.LSChooseCard(scn.GetDSCard("mosEisley"));
        scn.LSChooseCard(scn.GetDSCard("endor"));
        scn.PrepareLSDestiny(destiny);
        scn.LSChooseCards(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.PassAllResponses();
    }

    @Test
    public void OdinNesloorTransportsAnyOfYourCharactersFromOneExteriorSiteToAnother() {
        var scn = charactersAtExteriorSite(5);
        var transport = scn.GetLSCard("transport");
        var mosEisley = scn.GetDSCard("mosEisley");
        var endor = scn.GetDSCard("endor");
        scn.LSPlayCard(transport);
        assertTrue(scn.LSHasCardChoiceAvailable(mosEisley));
        assertTrue(scn.LSHasCardChoicesNotAvailable(endor, scn.GetDSCard("cantina")));
        scn.LSChooseCard(mosEisley);

        assertTrue(scn.LSHasCardChoicesAvailable(endor, scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoicesNotAvailable(mosEisley, scn.GetDSCard("cantina"), scn.GetLSStartingLocation(), scn.GetDSCard("tatooine")));
        scn.LSChooseCard(endor);

        assertEquals(3, scn.LSGetChoiceMax());
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSFiller(1)));
        scn.PrepareLSDestiny(2);
        scn.LSChooseCards(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to use 2 Force");
        scn.LSChooseYes();
        scn.PassAllResponses();

        assertAtLocation(endor, scn.GetLSFiller(1), scn.GetLSFiller(2));
        assertAtLocation(mosEisley, scn.GetLSFiller(3), scn.GetDSFiller(1));
        assertEquals(3, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, transport);
    }

    @Test
    public void OdinNesloorMayTransportAllOfYourCharacters() {
        var scn = charactersAtExteriorSite(5);
        var endor = scn.GetDSCard("endor");
        scn.LSPlayCard(scn.GetLSCard("transport"));
        scn.LSChooseCard(scn.GetDSCard("mosEisley"));
        scn.LSChooseCard(endor);
        scn.PrepareLSDestiny(5);
        scn.LSChooseCards(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(endor, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void OdinNesloorGoesToLostPileIfYouChooseNotToTransport() {
        var scn = charactersAtExteriorSite(5);
        transportFirstTwoToEndor(scn, 2);
        scn.LSExpectDecision("Do you want to use 2 Force");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mosEisley"), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        assertEquals(5, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("transport"));
    }

    @Test
    public void OdinNesloorGoesToLostPileIfYouCannotPayTheDestiny() {
        var scn = charactersAtExteriorSite(4);
        transportFirstTwoToEndor(scn, 5);
        assertAtLocation(scn.GetDSCard("mosEisley"), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        assertEquals(4, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("transport"));
    }

    @Test
    public void OdinNesloorIsPlayedDuringYourMovePhaseOnly() {
        var scn = charactersAtExteriorSite(5);
        var transport = scn.GetLSCard("transport");
        assertTrue(scn.LSCardPlayAvailable(transport));

        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(transport));

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(transport));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(transport));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(transport));
    }

    @Test
    public void OdinNesloorRequiresYourCharactersAtAnExteriorSite() {
        var scn = charactersAtExteriorSite(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("transport")));
    }
}
