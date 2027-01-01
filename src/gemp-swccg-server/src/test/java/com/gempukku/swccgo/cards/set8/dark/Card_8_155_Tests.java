package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("scum", "8_155");
                    put("stormtrooper", "1_194");
                    put("stormtrooper2", "1_194");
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
    public void YouRebelScumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scum").getBlueprint();

        assertEquals("You Rebel Scum", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YouRebelScumCancelsGameTextOfRebelPresentWithTwoStormtroopersForRemainderOfTurn() {
        var scn = GetScenario();
        var scum = scn.GetDSCard("scum");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var stormtrooper2 = scn.GetDSCard("stormtrooper2");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, stormtrooper);
        scn.MoveCardsToDSHand(scum);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scum));

        scn.MoveCardsToLocation(site, stormtrooper2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scum);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isGameTextCanceled());
        assertInZone(Zone.TOP_OF_LOST_PILE, scum);

        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.LS, scn.GetCurrentPlayer());
        assertFalse(luke.isGameTextCanceled());
    }

    @Test
    public void YouRebelScumCancelsGameTextOfNonUniqueRebelDuringOwnControlPhaseOnly() {
        var scn = GetScenario();
        var scum = scn.GetDSCard("scum");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.MoveCardsToDSHand(scum);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scum);
        assertTrue(scn.DSHasCardChoiceNotAvailable(luke));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(trooper.isGameTextCanceled());

        scn.MoveCardsToDSHand(scum);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scum));
    }
}
