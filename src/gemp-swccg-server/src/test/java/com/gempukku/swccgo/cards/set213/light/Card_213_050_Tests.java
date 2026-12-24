package com.gempukku.swccgo.cards.set213.light;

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
import static org.junit.Assert.assertTrue;

public class Card_213_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                put("dice", "213_50");
                put("han", "1_11");
                    put("obi", "1_21");
                    put("lando", "5_5");
                    put("luke", "1_19");
            }},
            new HashMap<>() {{
                put("margo", "213_9");
                    put("vader", "1_168");
                    put("dsLando", "5_99");
            }},
            10,
            10,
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
    public void HansDiceVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dice").getBlueprint();
        
        assertEquals("Han's Dice", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HansDiceResolvesWhenDestinyDrawFails() {
        //test1: Han's Dice resolves to the Used Pile with no Reserve Deck to draw from
        //test2: the battle continues
        var scn = GetScenario();

        var dice = scn.GetLSCard("dice");
        var han = scn.GetLSCard("han");
        var margo = scn.GetDSCard("margo");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, han, margo);
        scn.MoveCardsToLSHand(dice);

        scn.StartBattleAndSkipToWeaponsSegment();
        while (scn.GetLSReserveDeckCount() > 0)
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());

        assertTrue(scn.LSCardPlayAvailable(dice));
        scn.LSPlayCardAndPassResponses(dice);
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, dice); //test1
        assertTrue(scn.IsActiveBattle()); //test2
    }

    /** The named Light Side characters battle Vader; Light Side plays Han's Dice (V) and draws the given destiny. */
    private void PlayDice(VirtualTableScenario scn, int destiny, String... characters) {
        SetUpBattle(scn, "vader", characters);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("dice"));
        scn.PassAllResponses();
    }

    private void SetUpBattle(VirtualTableScenario scn, String darkSideCharacter, String... characters) {
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("dice"));
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.MoveCardsToLocation(site, scn.GetDSCard(darkSideCharacter));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    /** Dark Side draws a 5 for battle destiny (Vader adds 1 while his text works); returns its total. */
    private int DarkSideTotalBattleDestiny(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void HansDiceVSubtractsDestinyOfZeroToTwoFromOpponentsTotalBattleDestiny() {
        var scn = GetScenario();
        PlayDice(scn, 2, "han");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("dice"));
        assertEquals(6 - 2, DarkSideTotalBattleDestiny(scn));
    }

    @Test
    public void HansDiceVCancelsGameTextOfACharacterInBattleOnDestinyOfThreeOrFour() {
        for (int destiny : new int[]{3, 4}) {
            var scn = GetScenario();
            var vader = scn.GetDSCard("vader");
            PlayDice(scn, destiny, "han");
            assertTrue(scn.LSHasCardChoicesAvailable(vader, scn.GetLSCard("han")));
            scn.LSChooseCard(vader);
            scn.PassAllResponses();
            // Vader no longer adds 1 to the destiny draw
            assertEquals(5, DarkSideTotalBattleDestiny(scn));
        }
    }

    @Test
    public void HansDiceVTakesAwayOpponentsImmunityToAttritionThisBattleOnDestinyOfFiveOrMore() {
        var scn = GetScenario();
        //test1: Vader has no immunity during this battle
        //test2: he has it again afterwards

        var vader = scn.GetDSCard("vader");
        var query = scn.game().getModifiersQuerying();

        PlayDice(scn, 5, "han");
        assertFalse(query.hasAnyImmunityToAttrition(scn.gameState(), vader)); //test1
        assertEquals(6, DarkSideTotalBattleDestiny(scn));
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(query.hasAnyImmunityToAttrition(scn.gameState(), vader)); //test2
    }

    @Test
    public void HansDiceVNeedsHanOrYourGamblerAndNoJediInBattle() {
        //test1: with your gambler Lando
        //test2: not with Luke alone, even against opponent's gambler
        //test3: not when a Jedi is in the battle with Han
        var scn = GetScenario();
        SetUpBattle(scn, "vader", "lando");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("dice"))); //test1

        scn = GetScenario();
        SetUpBattle(scn, "dsLando", "luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("dice"))); //test2

        scn = GetScenario();
        SetUpBattle(scn, "vader", "han", "obi");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("dice"))); //test3
    }
}
