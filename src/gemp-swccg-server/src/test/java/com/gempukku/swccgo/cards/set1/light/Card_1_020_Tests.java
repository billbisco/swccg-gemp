package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

/** Momaw Nadon */
public class Card_1_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_20"); // Momaw Nadon
                }},
                new HashMap<>() {{
                    put("bantha", "1_307"); // Bantha
                    put("dewback", "7_312"); // Dewback
                    put("trooper", "1_194"); // Stormtrooper
                    put("bantha2", "1_307"); // Bantha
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
    public void MomawNadonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Momaw Nadon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        assertEquals(Species.ITHORIAN, card.getSpecies());
    }

    @Test
    public void MomawNadonSnaresOneBanthaOrDewbackAtSameSiteOncePerControlPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var bantha = scn.GetDSCard("bantha");
        var dewback = scn.GetDSCard("dewback");
        var trooper = scn.GetDSCard("trooper");
        var bantha2 = scn.GetDSCard("bantha2");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, bantha, dewback, trooper);
        scn.MoveCardsToLocation(lsSite, bantha2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(card, "Snare");
        assertTrue(scn.LSHasCardChoicesAvailable(bantha, dewback));
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, bantha2));
        scn.LSChooseCard(bantha);
        scn.PassAllResponses();
        assertAtLocation(dsSite, bantha);
        assertEquals(VirtualTableScenario.LS, bantha.getOwner());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card, "Snare"));
    }

    @Test
    public void MomawNadonCannotSnareOnOpponentsTurnOrWithoutTargetHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var bantha = scn.GetDSCard("bantha");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper);
        scn.MoveCardsToLocation(lsSite, bantha);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(card));
        scn.MoveCardsToLocation(dsSite, bantha);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }
}
