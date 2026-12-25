package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.Zone;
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

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "9_90"); put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("want", "11_78");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                30, 30,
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
    public void YouWantThisDontYouStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("want").getBlueprint();

        assertEquals("You Want This, Don't You?", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void YouWantThisDontYouPlacesOneCardFromHandHerePerTurn() {
        var scn = GetScenario();
        var want = scn.GetDSCard("want");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(want);
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(want, "Stack card from hand");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(want, trooper));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(want, "Stack card from hand"));
    }

    @Test
    public void YouWantThisDontYouMakesOpponentsBattleDestinyMinusOneForEachCardHereWhileLukesLightsaberOnTable() {
        var scn = GetScenario();
        var want = scn.GetDSCard("want");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(want);
        scn.StackCardsOn(want, trooper);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.AttachCardsTo(luke, saber);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(3);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(true);
        assertEquals(2, scn.GetLSTotalDestiny());
    }

    @Test
    public void YouWantThisDontYouIsNotImmuneToAlter() {
        var scn = GetScenario();
        var want = scn.GetDSCard("want");
        var alter = scn.GetLSCard("alter");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(want);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(alter);
        if (scn.LSHasCardChoiceAvailable(want)) scn.LSChooseCard(want);
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, want);
    }
}
