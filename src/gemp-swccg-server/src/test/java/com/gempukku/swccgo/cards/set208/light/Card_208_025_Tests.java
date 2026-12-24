package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_208_025_Tests {
    private static final StartingSetup LSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("chosen", "208_25");
                put("pyre", "217_34");
                put("prophecy", "208_14");
                put("village", "8_73");
                put("conflict", "9_34");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("farm", "1_132");
                }},
                new HashMap<>()
                {{
                    put("dstrooper", "1_194");
                }},
                10,
                10,
                LSStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HeIsTheChosenOneStatsAndKeywordsAreCorrect() {
        /**
         * Title: He Is The Chosen One
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — He Is The Chosen One
         * *
         * * Deploy Anakin’s Funeral Pyre (with Prophecy Of The Force there), Ewok Village, and I Feel The Conflict.
         *              For remainder of game, you may not deploy [Episode I] or [Episode VII] characters or
         *              locations (except Obi-Wan, Yoda, and Lars’ Moisture Farm). If Luke just won a battle, may
         *              re-circulate and shuffle Reserve Deck. Emperor’s Power does not increase deploy costs at
         *              battlegrounds. While this side up, you may initiate battles for free. Flip this card if Luke
         *              or a Jedi at a battleground site (unless an opponent’s character of ability > 4 is).
         * *
         * * 7 side — He Will Bring Balance
         * *
         * * While this side up, once during your control phase, may peek at up to X cards from the top of your
         *              Reserve Deck, where X = number of battlegrounds you occupy; take one into hand and shuffle
         *              your Reserve Deck. During your draw phase, may retrieve any one card; opponent may stack a
         *              card from hand face down on I Feel The Conflict to place that card out of play instead. Flip
         *              this card (unless Vader crossed over) if opponent’s character of ability > 4 at a
         *              battleground site or you do not have Luke (or a Jedi) at a battleground site.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("chosen").getBlueprint();

        assertEquals("He Is The Chosen One", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HeIsTheChosenOneBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: He Will Bring Balance
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — He Is The Chosen One
         * *
         * * Deploy Anakin’s Funeral Pyre (with Prophecy Of The Force there), Ewok Village, and I Feel The Conflict.
         *              For remainder of game, you may not deploy [Episode I] or [Episode VII] characters or
         *              locations (except Obi-Wan, Yoda, and Lars’ Moisture Farm). If Luke just won a battle, may
         *              re-circulate and shuffle Reserve Deck. Emperor’s Power does not increase deploy costs at
         *              battlegrounds. While this side up, you may initiate battles for free. Flip this card if Luke
         *              or a Jedi at a battleground site (unless an opponent’s character of ability > 4 is).
         * *
         * * 7 side — He Will Bring Balance
         * *
         * * While this side up, once during your control phase, may peek at up to X cards from the top of your
         *              Reserve Deck, where X = number of battlegrounds you occupy; take one into hand and shuffle
         *              your Reserve Deck. During your draw phase, may retrieve any one card; opponent may stack a
         *              card from hand face down on I Feel The Conflict to place that card out of play instead. Flip
         *              this card (unless Vader crossed over) if opponent’s character of ability > 4 at a
         *              battleground site or you do not have Luke (or a Jedi) at a battleground site.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("chosen").getOtherSideBlueprint();

        assertEquals("He Will Bring Balance", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HeIsTheChosenOneDeploysItsStartingCards() {
        var scn = GetScenario();

        var pyre = scn.GetLSCard("pyre");
        var prophecy = scn.GetLSCard("prophecy");
        var village = scn.GetLSCard("village");
        var conflict = scn.GetLSCard("conflict");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, pyre, village);
        assertTrue(scn.IsAttachedTo(pyre, prophecy));
        assertInZone(Zone.SIDE_OF_TABLE, conflict);
    }

    @Test
    public void HeIsTheChosenOneBackPeeksOnlyAtTheChosenNumberOfCards() {
        var scn = GetScenario();

        var chosen = scn.GetLSCard("chosen");
        var village = scn.GetLSCard("village");
        var pyre = scn.GetLSCard("pyre");
        var prophecy = scn.GetLSCard("prophecy");
        var conflict = scn.GetLSCard("conflict");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(village, luke);
        scn.MoveCardsToLocation(marketplace, trooper);
        scn.MoveCardsToLocation(farm, trooper2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(chosen.isFlipped());
        scn.MoveCardsToTopOfOwnReserveDeck(leia, han);
        scn.LSUseCardAction(chosen, "Peek");
        assertEquals(3, scn.LSGetChoiceMax());
        scn.LSDecided(2);
        assertEquals(2, scn.LSGetCardChoiceCount());
        assertTrue(scn.LSHasCardChoicesAvailable(leia, han));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, leia);
    }
}
