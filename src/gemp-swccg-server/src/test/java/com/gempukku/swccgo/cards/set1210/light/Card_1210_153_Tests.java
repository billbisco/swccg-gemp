package com.gempukku.swccgo.cards.set1210.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1210_153_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dice", "1210_153");
                    put("luke", "1_19");
                    put("rebel", "1_28"); // ability 1
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("cube", "11_90");
                    put("watto", "11_65");
                }},
                10, 10,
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
    public void HansDiceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dice").getBlueprint();

        assertEquals("Han's Dice", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HansDiceCancelsWattosChanceCubeBeingPlayed() {
        var scn = GetScenario();
        var dice = scn.GetLSCard("dice");
        var cube = scn.GetDSCard("cube");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("watto"));
        scn.MoveCardsToLSHand(dice);
        scn.MoveCardsToDSHand(cube);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.DSCardPlayAvailable(cube));
        scn.DSPlayCard(cube);
        assertTrue(scn.LSCardPlayAvailable(dice, "Cancel"));
        scn.LSPlayCard(dice, "Cancel");
        scn.PassAllResponses();

        assertTrue(scn.GetLSUsedPile().contains(dice));
        assertTrue(scn.GetDSLostPile().contains(cube));
    }

    /** Light Side draws battle destiny: Han's Dice is in hand (destiny 1 is drawn) or is drawn itself; destiny 5 comes next. */
    private VirtualTableScenario LSDrawsBattleDestiny(boolean diceInHand) {
        var scn = GetScenario();
        var dice = scn.GetLSCard("dice");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        if (diceInHand) {
            scn.MoveCardsToLSHand(dice);
        }
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("battle destiny?");
        scn.PrepareLSDestiny(5);
        if (diceInHand) {
            scn.PrepareLSDestiny(1);
        } else {
            scn.MoveCardsToTopOfLSReserveDeck(dice);
        }
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        // Dark Side answers the drawn destiny first
        scn.DSPass();
        return scn;
    }

    @Test
    public void HansDiceUsesOneForceToCancelAndRedrawAJustDrawnDestinyWithAbilityGreaterThanTwoInBattle() {
        var scn = LSDrawsBattleDestiny(true);
        var dice = scn.GetLSCard("dice");
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(dice));
        scn.LSPlayCard(dice);
        scn.PassAllResponses();

        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(5, scn.GetLSTotalDestiny());
        assertTrue(scn.GetLSUsedPile().contains(dice));
    }

    @Test
    public void HansDiceDrawnForDestinyMayBeTakenIntoHandToCancelAndRedrawThatDestiny() {
        var scn = LSDrawsBattleDestiny(false);
        var dice = scn.GetLSCard("dice");
        assertTrue(scn.LSCardActionAvailable(dice));
        scn.LSUseCardAction(dice);
        scn.PassAllResponses();

        assertInHand(dice);
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void HansDiceDrawnForDestinyMayBeLeftAsTheDestiny() {
        var scn = LSDrawsBattleDestiny(false);
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny());
        assertTrue(scn.GetLSHand().isEmpty());
    }

    /** Dark Side (Vader) draws battle destiny against the given character while Han's Dice is in hand. */
    private boolean DiceOfferedOnVadersBattleDestinyAgainst(String character) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToLSHand(scn.GetLSCard("dice"));
        scn.LSActivateForceCheat(2);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.DSExpectDecision("battle destiny?");
        scn.PrepareDSDestiny(4);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        // Dark Side answers its own drawn destiny first
        scn.DSPass();
        scn.LSExpectDecision("Optional responses");
        return scn.LSCardPlayAvailable(scn.GetLSCard("dice"));
    }

    @Test
    public void HansDiceRedrawNeedsYourCharacterOfAbilityGreaterThanTwoInBattle() {
        assertTrue(DiceOfferedOnVadersBattleDestinyAgainst("luke"));
        assertFalse(DiceOfferedOnVadersBattleDestinyAgainst("rebel"));
    }
}
