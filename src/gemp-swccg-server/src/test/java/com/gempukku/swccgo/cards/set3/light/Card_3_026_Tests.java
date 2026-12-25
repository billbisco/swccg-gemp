package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wyron", "3_26");
                    put("scan", "3_48");
                    put("scanner", "2_37");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cards1", "1_194");
                    put("cards2", "1_189");
                    put("djas", "1_171");
                    put("cards3", "4_92");
                    put("warroom", "1_287");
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
    public void WyronSerperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wyron").getBlueprint();

        assertEquals("Wyron Serper", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private int BattleDestinyDrawnWith(VirtualTableScenario scn, PhysicalCardImpl card) {
        var wyron = scn.GetLSCard("wyron");
        var luke = scn.GetLSCard("luke");
        var djas = scn.GetDSCard("djas");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wyron, luke, djas);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(card);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void WyronSerperPeeksAtRandomCardsFromOpponentsHandOnceDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: one card for each Dark Side icon at his site
        //test2: once
        var wyron = scn.GetLSCard("wyron");
        var cards1 = scn.GetDSCard("cards1");
        var cards2 = scn.GetDSCard("cards2");
        var cards3 = scn.GetDSCard("cards3");

        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, wyron);
        scn.MoveCardsToDSHand(cards1, cards2, cards3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int icons = scn.GetDSIconsOnLocation(site);
        scn.LSUseCardAction(wyron, "Peek at " + icons + " random cards");
        scn.PassAllResponses();
        assertEquals(icons, scn.LSGetBPChoices().size()); //test1
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSHandCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(wyron)); //test2
    }

    @Test
    public void WyronSerperAddsTwoToDestinyOfYourCardWithScanInTitle() {
        var scn = GetScenario();
        //test1: Perimeter Scan: 4 + 2
        var scan = scn.GetLSCard("scan");

        assertEquals(6, BattleDestinyDrawnWith(scn, scan)); //test1
    }

    @Test
    public void WyronSerperDoesNotAddToDestinyOfOtherCard() {
        var scn = GetScenario();
        //test1: Scanner Techs: 5
        var scanner = scn.GetLSCard("scanner");

        assertEquals(5, BattleDestinyDrawnWith(scn, scanner)); //test1
    }

    @Test
    public void WyronSerperPeeksAtAllCardsIfOpponentHasFewerThanX() {
        var scn = GetScenario();
        var wyron = scn.GetLSCard("wyron");
        var site = scn.GetDSCard("warroom");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, wyron);
        scn.MoveCardsToDSHand(scn.GetDSCard("cards1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetDSIconsOnLocation(site) > 1);
        scn.LSUseCardAction(wyron, "Peek at 1 random card");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetBPChoices().size());
    }
}
