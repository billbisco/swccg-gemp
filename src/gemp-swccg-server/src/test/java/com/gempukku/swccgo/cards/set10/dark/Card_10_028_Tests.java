package com.gempukku.swccgo.cards.set10.dark;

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

/** Abyssin Ornament & Wounded Wookiee */
public class Card_10_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hanWithPistol", "108_1"); // Han With Heavy Blaster Pistol
                    put("leiaWithRifle", "108_2"); // Leia With Blaster Rifle
                    put("luke", "1_19"); // Luke Skywalker
                    put("corellian", "2_6"); // Corellian
                }},
                new HashMap<>() {{
                    put("card", "10_28"); // Abyssin Ornament & Wounded Wookiee
                    put("defel", "2_87"); // Defel
                    put("greedo", "2_89"); // Greedo
                    put("vader", "1_168"); // Darth Vader
                    put("abyssin", "6_91"); // Abyssin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Abyssin Ornament & Wounded Wookiee", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeUsedTakesANonUniqueAlienIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("defel"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard("defel"));
        assertEquals(1, scn.GetDSHandCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    /** Han, Leia and Luke draw 1, 6 and 2 (or only 6 and 2) for battle destiny against Vader. */
    private VirtualTableScenario GetDestinyScenario(boolean three) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("hanWithPistol"), scn.GetLSCard(three ? "leiaWithRifle" : "luke"), scn.GetDSCard("vader"));
        if (three)
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        assertEquals(three ? 3 : 2, scn.GetLSBattleDestinyCount());
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(1);
        scn.LSChooseYes();
        return scn;
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeLostCancelsAllButTwoOfOpponentsBattleDestinyDraws() {
        var scn = GetDestinyScenario(true);
        for (int draw = 0; draw < 3; ++draw) {
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
            scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
            scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
            scn.PassResponses("DESTINY_DRAWN");
            scn.PassResponses("COMPLETE_DESTINY_DRAW");
        }
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSDestiny(6));
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetLSTotalDestiny());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeLostCancelsNoDrawsWhenOpponentDrewOnlyTwo() {
        var scn = GetDestinyScenario(false);
        for (int draw = 0; draw < 2; ++draw)
            scn.PassDestinyDrawResponses();
        scn.DSExpectDecision("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        assertEquals(1 + 6, scn.GetLSTotalDestiny());
    }

    /** Vader and this alien battle Luke and a Corellian; Leia is at Chasm Walkway. */
    private VirtualTableScenario GetGameTextScenario(String alien) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("corellian"), scn.GetDSCard("vader"), scn.GetDSCard(alien));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leiaWithRifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeLostCancelsGameTextOfOneRebelPresentForRemainderOfTurn() {
        var scn = GetGameTextScenario("abyssin");
        var query = scn.game().getModifiersQuerying();
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), VirtualTableScenario.epsilon);
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("corellian")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leiaWithRifle")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), VirtualTableScenario.epsilon);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), VirtualTableScenario.epsilon);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), VirtualTableScenario.epsilon);
    }

    @Test
    public void AbyssinOrnamentAndWoundedWookieeLostCancelsNoGameTextWithoutYourNonUniqueAlienInBattle() {
        var scn = GetGameTextScenario("greedo");
        assertFalse(scn.DSPlayLostInterruptAvailable(scn.GetDSCard("card")));
        assertTrue(scn.DSPlayUsedInterruptAvailable(scn.GetDSCard("card")));
    }
}
