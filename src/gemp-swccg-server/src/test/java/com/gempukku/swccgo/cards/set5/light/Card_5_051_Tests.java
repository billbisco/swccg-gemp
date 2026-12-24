package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scum", "5_51");
                    put("wedont", "4_70");
                    put("lando", "5_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("boba", "105_4");
                    put("dengar", "4_100");
                    put("dslando", "5_99");
                    put("vader", "1_168");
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
    public void IDontNeedTheirScumEitherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scum").getBlueprint();

        assertEquals("I Don't Need Their Scum, Either", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Battle(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var scum = scn.GetLSCard("scum");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, characters);
        scn.MoveCardsToLSHand(scum);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void IDontNeedTheirScumEitherUsedTakesWeDontNeedTheirScumIntoHand() {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");
        var wedont = scn.GetLSCard("wedont");

        scn.StartGame();
        scn.MoveCardsToLSHand(scum);
        scn.MoveCardsToBottomOfLSReserveDeck(wedont);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayUsedInterrupt(scum);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(wedont);
        scn.PassAllResponses();
        assertInHand(wedont);
        assertInZone(Zone.TOP_OF_USED_PILE, scum);
    }

    @Test
    public void IDontNeedTheirScumEitherLostAddsOneBattleDestinyWithBountyHunter() {
        var scn = GetScenario();
        //test1: one more battle destiny
        //test2: two draws are resolved
        var scum = scn.GetLSCard("scum");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");

        Battle(scn, lando, luke, dengar);
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scum, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, scum);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.DSPass();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(7, scn.GetLSTotalDestiny()); //test2
    }

    @Test
    public void IDontNeedTheirScumEitherLostAddsTwoBattleDestinyWithBobaFett() {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var boba = scn.GetDSCard("boba");

        Battle(scn, lando, luke, boba);
        int before = scn.GetLSBattleDestinyCount();
        assertFalse(scn.LSCardPlayAvailable(scum, "Add one battle destiny"));
        scn.LSPlayCard(scum, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scum);
    }

    @Test
    public void IDontNeedTheirScumEitherLostNeedsBountyHunterInBattle() {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Battle(scn, lando, luke, vader);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scum, "Add"));
    }

    @Test
    public void IDontNeedTheirScumEitherLostNeedsYourLandoInBattle() {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");
        var dslando = scn.GetDSCard("dslando");

        Battle(scn, luke, dengar, dslando);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scum, "Add"));
    }
}
