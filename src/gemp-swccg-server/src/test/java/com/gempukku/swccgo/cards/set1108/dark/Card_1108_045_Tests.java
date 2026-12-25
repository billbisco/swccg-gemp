package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("resistance", "6_147");
                    put("den", "6_143");
                    put("info", "6_145");
                    put("abyss", "5_111");
                    put("garindan", "1_177");
                    put("boba", "5_91");
                    put("jawa", "1_182");
                    put("quick", "6_146");
                    put("advisor", "1108_45");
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
    public void TwilekAdvisorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("advisor").getBlueprint();
        assertEquals("Twi'lek Advisor", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void TwilekAdvisorIsOfferedAsAStartingInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.DSDecisionAvailable("Choose starting interrupt"));
        scn.DSPass();
    }

    private static boolean mayChoose(VirtualTableScenario scn, String key) {
        return DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard(key));
    }

    @Test
    public void TwilekAdvisorStartsWithUpToThreeJabbaEffectsTakenOrDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSChooseCard(scn.GetDSCard("advisor"));
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, "resistance"));
        assertTrue(mayChoose(scn, "den"));
        assertFalse(mayChoose(scn, "abyss"));
        scn.DSChooseCard(scn.GetDSCard("resistance"));
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("resistance"));
        scn.DSChooseCard(scn.GetDSCard("den"));
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("den"));
        scn.DSChooseCard(scn.GetDSCard("info"));
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("info"));
        assertFalse(mayChoose(scn, "quick"));
        // placed in Reserve Deck, from which the starting hand has been drawn by now
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("advisor")) || scn.GetDSHand().contains(scn.GetDSCard("advisor")));
    }

    @Test
    public void TwilekAdvisorTakesAtLeastOneEffectAndMayStopThere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSChooseCard(scn.GetDSCard("advisor"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetChoiceMin());
        scn.DSChooseCard(scn.GetDSCard("den"));
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(0, scn.DSGetChoiceMin());
    }

    /** Your deploy phase with the Interrupt, a unique alien and a non-unique alien in hand, a unique alien in Used Pile. */
    private VirtualTableScenario readyToPlay(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSPass();
        scn.MoveCardsToDSHand(scn.GetDSCard("advisor"), scn.GetDSCard("garindan"), scn.GetDSCard("jawa"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("boba"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void TwilekAdvisorDeploysAUniqueAlienFromHandForFreeForThreeForce() {
        var scn = readyToPlay(3);
        var garindan = scn.GetDSCard("garindan");
        scn.DSPlayCard(scn.GetDSCard("advisor"), "from hand");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), garindan);
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("advisor")));
        assertInHand(scn.GetDSCard("jawa"));
    }

    @Test
    public void TwilekAdvisorDeploysAUniqueAlienFromUsedPileForFreeForThreeForce() {
        var scn = readyToPlay(3);
        var boba = scn.GetDSCard("boba");
        scn.DSPlayCard(scn.GetDSCard("advisor"), "from Used Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(boba);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), boba);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void TwilekAdvisorNeedsThreeForce() {
        var scn = readyToPlay(2);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("advisor")));
    }
}
