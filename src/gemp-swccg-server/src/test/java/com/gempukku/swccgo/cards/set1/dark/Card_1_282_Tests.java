package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_1_282_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                    put("star", "1_302");
                    put("tie", "1_304");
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
    public void DantooineDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dantooine").getBlueprint();

        assertEquals("Dantooine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(5, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side initiates a battle at Dantooine (or at Tatooine); a Star Destroyer is at the other system. */
    private VirtualTableScenario Battle(boolean dantooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        var place = dantooine ? scn.GetDSCard("dantooine") : scn.GetDSCard("tatooine");
        scn.MoveCardsToLocation(place, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(dantooine ? scn.GetDSCard("tatooine") : scn.GetDSCard("dantooine"), scn.GetDSCard("star"));
        scn.EnsureDSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(place, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("attle");
        return scn;
    }

    @Test
    public void DantooineDarkLetsYourStarshipsMoveHereAsReact() {
        var scn = Battle(true);
        scn.DSUseCardAction(scn.GetDSCard("dantooine"));
        scn.DSChooseCard(scn.GetDSCard("star"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("star"));
    }

    @Test
    public void DantooineDarkDoesNotLetStarshipsReactToOtherSystems() {
        var scn = Battle(false);
        assertFalse(scn.DSActionAvailable("react"));
    }
}
