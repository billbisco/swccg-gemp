package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Gambler's Luck call sites pass choose-Y into canDrawDestinyAndChoose.
 * max-destinies scenarios are covered in Card_14_116_Tests.
 */
public class Card_5_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luck", "5_048");
                    put("han", "1_11");
                    put("lando", "5_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                    put("system", "1_289");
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
    public void GamblersLuckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luck").getBlueprint();
        assertEquals("Gambler's Luck", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    /** Dark Side initiates a battle against the named characters; Light Side may take a weapons segment action. */
    private void DefendWith(VirtualTableScenario scn, String... characters) {
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void GamblersLuckAddsOneBattleDestinyChosenFromTwoForGamblerDefendingAlone() {
        var scn = GetScenario();

        var luck = scn.GetLSCard("luck");

        DefendWith(scn, "han");
        assertFalse(scn.LSCardPlayAvailable(luck, "Add two battle destiny"));
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(luck, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, luck);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(luck, "Draw two and choose one");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSDestiny(5));
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void GamblersLuckAddsTwoBattleDestinyChosenFromThreeForLandoDefendingAlone() {
        var scn = GetScenario();

        var luck = scn.GetLSCard("luck");

        DefendWith(scn, "lando");
        assertTrue(scn.LSCardPlayAvailable(luck, "Add one battle destiny"));
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(4);
        scn.LSPlayCard(luck, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(luck, "Draw three and choose two");
        scn.PassAllResponses();
        scn.LSChooseCards(scn.GetLSDestiny(5), scn.GetLSDestiny(4));
        scn.PassAllResponses();
        assertEquals(9, scn.GetLSTotalDestiny());
    }

    @Test
    public void GamblersLuckNeedsTheGamblerToDefendAlone() {
        //test1: not with another character of yours there
        //test2: not with a character that is no gambler
        var scn = GetScenario();
        DefendWith(scn, "han", "luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("luck"))); //test1

        scn = GetScenario();
        DefendWith(scn, "luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("luck"))); //test2
    }

    @Test
    public void GamblersLuckMayNotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("lando"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("luck")));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luck", "5_048");
                    put("han", "1_11");
                    put("lando", "5_5");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void startBattle(VirtualTableScenario scn, boolean darkInitiates, PhysicalCardImpl... defenders) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(site, defenders);
        if (darkInitiates) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToLSTurn(Phase.BATTLE);
        if (darkInitiates) scn.DSInitiateBattle(site); else scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        if (darkInitiates) scn.DSPass();
    }

    @Test
    public void GamblersLuckCannotBePlayedForSomeoneWhoIsNotAGambler() {
        var scn = GetScenarioWithOtherCards();
        var luke = scn.GetLSCard("luke");
        startBattle(scn, true, luke);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSAnyActionsAvailable());
    }
}
