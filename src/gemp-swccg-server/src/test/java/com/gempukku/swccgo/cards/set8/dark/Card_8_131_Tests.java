package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_8_131_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("fxDroid", "3_9");
                }},
                new HashMap<>() {{
                    put("destroy", "8_131");
                    put("scout", "8_92");
                    put("oberk", "8_99");
                    put("vader", "1_168");
                    put("executorAdmiral", "4_101");
                    put("forest", "8_158");
                    put("cantina", "1_290");
                }},
                20,
                20,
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
    public void SearchAndDestroyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("destroy").getBlueprint();

        assertEquals("Search And Destroy", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SearchAndDestroyMakesOpponentLoseOneForceDuringEachDrawPhase() {
        var scn = GetScenario();
        var destroy = scn.GetDSCard("destroy");
        var scout = scn.GetDSCard("scout");
        var oberk = scn.GetDSCard("oberk");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: your draw phase; test2: opponent's draw phase, even if not used; test3: Biker Scouts are forfeit +1
        scn.MoveCardsToLocation(lsSite, scout);
        scn.MoveCardsToLocation(dsSite, oberk);
        int forfeit = scn.GetForfeit(scout);
        scn.MoveCardsToDSSideOfTable(destroy);
        assertEquals(forfeit + 1, scn.GetForfeit(scout)); //test3
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(destroy, "lose 1 Force");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test1
        scn.SkipToLSTurn(Phase.DRAW);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Choose Force to lose"); //test2
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test2
    }

    @Test
    public void SearchAndDestroyDoesNothingWhileOpponentsCharacterOfDestinyLessThanFourOccupiesBattlegroundSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var destroy = scn.GetDSCard("destroy");
        var scout = scn.GetDSCard("scout");
        var oberk = scn.GetDSCard("oberk");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, scout);
        scn.MoveCardsToLocation(dsSite, oberk, luke);
        scn.MoveCardsToDSSideOfTable(destroy);
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.DSCardActionAvailable(destroy));
    }

    @Test
    public void SearchAndDestroyIsCanceledUnlessYourCharactersOccupyTwoBattlegroundSites() {
        var scn = GetScenario();
        var destroy = scn.GetDSCard("destroy");
        var scout = scn.GetDSCard("scout");
        var oberk = scn.GetDSCard("oberk");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: two sites; test2: one site
        scn.MoveCardsToLocation(lsSite, scout);
        scn.MoveCardsToLocation(dsSite, oberk);
        scn.MoveCardsToDSSideOfTable(destroy);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, destroy); //test1
        scn.MoveCardsToLocation(dsSite, scout);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.TOP_OF_LOST_PILE, destroy); //test2
    }
}
