package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("forest", "8_69");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("time", "3_116");
                    put("endor", "8_157");
                    put("hoth", "3_143");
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
    public void ADarkTimeForTheRebellionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("time").getBlueprint();

        assertEquals("A Dark Time For The Rebellion", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void OpponentDeploysLocation(VirtualTableScenario scn, PhysicalCardImpl location) {
        var time = scn.GetDSCard("time");
        var endor = scn.GetDSCard("endor");
        var hoth = scn.GetDSCard("hoth");
        scn.StartGame();
        scn.MoveCardsToDSHand(time);
        scn.MoveCardsToLSHand(location);
        scn.MoveCardsToBottomOfDSReserveDeck(endor, hoth);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(location);
    }

    @Test
    public void ADarkTimeForTheRebellionDeploysSystemRelatedToPlanetSiteJustDeployedByOpponent() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var time = scn.GetDSCard("time");
        var endor = scn.GetDSCard("endor");

        OpponentDeploysLocation(scn, forest);
        scn.DSPlayCard(time);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(endor);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, endor);
        assertInZone(Zone.TOP_OF_LOST_PILE, time);
    }

    @Test
    public void ADarkTimeForTheRebellionCannotBePlayedWhenOpponentDeploysSystem() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var time = scn.GetDSCard("time");

        OpponentDeploysLocation(scn, kessel);
        assertInZone(Zone.LOCATIONS, kessel);
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(time));
    }
}
