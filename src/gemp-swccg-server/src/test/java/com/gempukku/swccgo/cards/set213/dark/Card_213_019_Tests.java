package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_213_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("twice", "213_19");
                    put("vos", "213_4");
                    put("light", "221_19");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("ponda", "1_190");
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
    public void INeverAskForAnythingTwiceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("twice").getBlueprint();

        assertEquals("I Never Ask For Anything Twice", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Sense));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_13);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void INeverAskForAnythingTwiceTakesVosOrFirstLightIntoHand() {
        var scn = GetScenario();
        var twice = scn.GetDSCard("twice");
        var vos = scn.GetDSCard("vos");
        var light = scn.GetDSCard("light");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSHand(twice);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(vos, light, vader);
        scn.DSPlayCard(twice, "Take Dryden Vos or First Light");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(light);
        scn.PassAllResponses();
        assertInHand(light);
        assertInZone(Zone.TOP_OF_USED_PILE, twice);
    }

    /** What Dark Side activates for placing Stormtrooper in Used Pile. */
    private int Activated(boolean vosOnTable) {
        var scn = GetScenario();
        var twice = scn.GetDSCard("twice");
        var vos = scn.GetDSCard("vos");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (vosOnTable) scn.MoveCardsToLocation(site, vos);
        scn.MoveCardsToDSHand(twice, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(twice, "Place a character from hand");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, stormtrooper);
        return scn.GetDSForcePileCount() - force;
    }

    @Test
    public void INeverAskForAnythingTwicePlacesCharacterFromHandInUsedPileToActivateForce() {
        assertEquals(1, Activated(false));
        assertEquals(2, Activated(true));
    }

    @Test
    public void INeverAskForAnythingTwiceExchangesTwoCardsInHandWithOneInLostPile() {
        var scn = GetScenario();
        var twice = scn.GetDSCard("twice");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ponda = scn.GetDSCard("ponda");
        scn.StartGame();
        scn.MoveCardsToDSHand(twice, stormtrooper, ponda);
        scn.MoveCardsToTopOfDSLostPile(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(twice, "Exchange cards");
        scn.PassAllResponses();
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();
        assertInHand(vader);
        assertInZone(Zone.LOST_PILE, stormtrooper, ponda);
    }
}
