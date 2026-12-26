package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Quietly Observing (V): as first printed (211_10o) and PC-E1 (211_10o1).
 */
public class Card_211_010_TextStates_Tests {
    private static final String DARK = " bossk=200_75 cad=203_24 fett=206_9 vader=1_168";

    private static VirtualTableScenario onTable(String observing) {
        var scn = start("", "observing=" + observing + DARK);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("observing"));
        return scn;
    }

    @Test
    public void QuietlyObservingOlderTextsAddTwoToDestinyOfBosskAndCad() {
        for (String observing : new String[]{"211_10o", "211_10o1", "211_10"}) {
            var scn = onTable(observing);
            for (String name : new String[]{"bossk", "cad", "fett"}) {
                var card = scn.GetDSCard(name);
                float added = scn.game().getModifiersQuerying().getDestiny(scn.gameState(), card) - card.getBlueprint().getDestiny();
                assertEquals(observing + " " + name, observing.equals("211_10") || name.equals("fett") ? 0 : 2, added, scn.epsilon);
            }
        }
    }

    private static void revealFromReserveDeck(VirtualTableScenario scn, String... aliens) {
        inReserveDeck(scn, scn.GetDSCard("bossk"), scn.GetDSCard("cad"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("observing"), "Reveal");
        for (int i = 0; i < 6 && !mayChoose(scn, DS, scn.GetDSCard(aliens[0])); i++)
            step(scn);
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("vader")));
        PhysicalCardImpl[] cards = new PhysicalCardImpl[aliens.length];
        for (int i = 0; i < aliens.length; i++)
            cards[i] = scn.GetDSCard(aliens[i]);
        scn.DSChooseCards(cards);
        scn.PassAllResponses();
    }

    @Test
    public void QuietlyObservingPrintedTextRevealsOneAlienThatIsAnAssassinOnly() {
        //test1: one card; test2: an assassin, no Black Sun agent; test3: once per game
        var scn = onTable("211_10o");
        scn.SkipToPhase(Phase.CONTROL);
        inReserveDeck(scn, scn.GetDSCard("bossk"));
        scn.DSUseCardAction(scn.GetDSCard("observing"), "Reveal");
        for (int i = 0; i < 6 && !mayChoose(scn, DS, scn.GetDSCard("bossk")); i++)
            step(scn);
        assertEquals(1, scn.DSGetChoiceMax()); //test1
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        scn.PassAllResponses();
        assertTrue(scn.HasKeyword(scn.GetDSCard("bossk"), Keyword.ASSASSIN)); //test2
        assertFalse(scn.HasKeyword(scn.GetDSCard("bossk"), Keyword.BLACK_SUN_AGENT));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("bossk"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("observing"), "Reveal")); //test3
    }

    @Test
    public void QuietlyObservingPrintedTextMayRevealFromHand() {
        var scn = onTable("211_10o");
        scn.MoveCardsToDSHand(scn.GetDSCard("cad"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("observing"), "Reveal");
        scn.DSChooseOption("Hand");
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("cad")))
            scn.DSChooseCard(scn.GetDSCard("cad"));
        scn.PassAllResponses();
        assertTrue(scn.HasKeyword(scn.GetDSCard("cad"), Keyword.ASSASSIN));
        assertInHand(scn.GetDSCard("cad"));
    }

    @Test
    public void QuietlyObservingE1MakesTheAliensBlackSunAgentsWithoutAnObjective() {
        for (String observing : new String[]{"211_10o1", "211_10"}) {
            var scn = onTable(observing);
            scn.SkipToPhase(Phase.CONTROL);
            revealFromReserveDeck(scn, "bossk", "cad");
            for (String name : new String[]{"bossk", "cad"}) {
                assertTrue(scn.HasKeyword(scn.GetDSCard(name), Keyword.ASSASSIN));
                assertEquals(observing, observing.equals("211_10o1"), scn.HasKeyword(scn.GetDSCard(name), Keyword.BLACK_SUN_AGENT));
            }
        }
    }

    @Test
    public void QuietlyObservingPrintedTextIgnoresInvasionsDeploymentRestrictions() {
        //Invasion ([Theed Palace]): you may not deploy cards with ability except Trade Federation ones
        for (String observing : new String[]{"211_10o", "211_10o1"}) {
            var scn = table("", "observing=" + observing + DARK, StartingSetup.DefaultLSGroundLocation,
                    setup("invasion=14_113 naboo=12_169 flagship=14_114 swamp=12_171 racks=14_96", s -> { }));
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("observing"));
            scn.DSActivateForceCheat(12);
            scn.SkipToPhase(Phase.CONTROL);
            revealFromReserveDeck(scn, "bossk");
            scn.LSPass();
            scn.MoveCardsToDSHand(scn.GetDSCard("bossk"), scn.GetDSCard("cad"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(observing, observing.equals("211_10o"), scn.DSDeployAvailable(scn.GetDSCard("bossk")));
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("cad")));
        }
    }

    @Test
    public void QuietlyObservingTextStates() {
        assertState(onTable("211_10o").GetDSCard("observing").getBlueprint(), "211_10", "Printed", LocalDate.of(2019, 8, 2), "Deploy on table. Aurra, Bossk, and Cad are destiny +2. Once per game, may reveal a unique (•) alien from hand or Reserve Deck (reshuffle); for remainder of game, that card is an assassin and ignores [Reflections II] and [Theed Palace] objective deployment restrictions. [Immune to Alter.]");
        assertState(onTable("211_10o1").GetDSCard("observing").getBlueprint(), "211_10", "PC-E1", LocalDate.of(2020, 3, 22), "Deploy on table. Aurra, Bossk, and Cad are destiny +2. Once per game, may reveal up to two unique (•) aliens from hand and/or Reserve Deck (reshuffle); for remainder of game, those cards are assassins and Black Sun agents. [Immune to Alter.]");
    }
}
