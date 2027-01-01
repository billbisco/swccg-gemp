package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Starkiller Base */
public class Card_208_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("bay", "208_52"); // Starkiller Base: Docking Bay
                    put("swamp", "12_171"); // Naboo: Swamp
                    put("card", "208_51"); // Starkiller Base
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
    public void StarkillerBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Starkiller Base", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void StarkillerBaseDeploysStarkillerBaseBattlegroundFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("bay"), scn.GetDSCard("swamp"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("bay"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("bay"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
