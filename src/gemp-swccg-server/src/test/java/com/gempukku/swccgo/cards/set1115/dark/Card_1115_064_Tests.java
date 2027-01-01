package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_064_Tests {
    /** Agents Of Black Sun is kept outside the deck so that the game does not start with it. */
    private static final StartingSetup ObjectiveOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{ put("agents", "10_29"); }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("biggs", "1_3");
                    put("luke", "1_19");
                    put("leesub", "1_16");
                    put("trooper", "1_28");
                    put("barrier", "1_105");
                    put("barrier2", "1_105");
                }},
                new HashMap<>() {{
                    put("card", "1115_64");
                    put("bargain", "1115_56");
                    put("shada", "1115_62");
                    put("boba", "5_91");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                ObjectiveOutsideDeck,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void StunningLeaderVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("card").getBlueprint();
        assertEquals("Stunning Leader", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, bp.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String DEPLOY = "Deploy a Mistryl";
    private static final String RETRIEVE = "Retrieve a Mistryl";
    private static final String REVEAL = "Reveal cards from opponent's Reserve Deck";

    /** No Bargain makes alien females Mistryl. */
    private VirtualTableScenario withNoBargain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("agents"));
        scn.AttachCardsTo(scn.GetDSCard("agents"), scn.GetDSCard("bargain"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void StunningLeaderVUsesOneForceToDeployMistrylFromReserveDeck() {
        var scn = withNoBargain();
        var shada = scn.GetDSCard("shada");
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(shada, scn.GetDSCard("boba"));
        int before = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), DEPLOY);
        scn.PassAllResponses();
        assertTrue(canSelect(scn, shada));
        assertFalse(canSelect(scn, scn.GetDSCard("boba")));
        scn.DSChooseCard(shada);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), shada);
        assertEquals(before - 1 - 4, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void StunningLeaderVUsesOneForceToRetrieveMistryl() {
        var scn = withNoBargain();
        var shada = scn.GetDSCard("shada");
        scn.MoveCardsToTopOfDSLostPile(shada, scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), RETRIEVE);
        scn.PassAllResponses();
        assertFalse(canSelect(scn, scn.GetDSCard("boba")));
        scn.DSChooseCard(shada);
        scn.PassAllResponses();
        assertEquals(before - 1, scn.GetDSForcePileCount());
        assertFalse(scn.GetDSLostPile().contains(shada));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("boba")));
    }

    /** Shada battles a Rebel Trooper; returns what the reveal added to Dark Side's total power. */
    private int powerAddedByReveal(boolean emptyReserveDeck, String... topCards) {
        var scn = withNoBargain();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("shada"), scn.GetLSCard("trooper"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        if (emptyReserveDeck) {
            scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        }
        for (String card : topCards) {
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(card));
        }
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        int before = scn.GetDSTotalPower();
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSPlayCard(scn.GetDSCard("card"), REVEAL);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        return scn.GetDSTotalPower() - before;
    }

    @Test
    public void StunningLeaderVAddsDestinyOfHighestDestinyMaleRevealed() {
        // Biggs is destiny 2 and Luke destiny 1; Leesub Sirln (destiny 4) is female and Rebel Barrier is no character
        assertEquals(2, powerAddedByReveal(false, "luke", "biggs", "leesub"));
        assertEquals(0, powerAddedByReveal(false, "biggs", "barrier", "barrier2", "leesub"));
    }

    @Test
    public void StunningLeaderVStillCountsMaleWhenReserveDeckHoldsFewerThanThreeCards() {
        assertEquals(2, powerAddedByReveal(true, "luke", "biggs"));
    }

    @Test
    public void StunningLeaderVMayNotRevealWithoutYourMistrylInBattle() {
        var scn = withNoBargain();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("trooper"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), REVEAL));
    }
}
