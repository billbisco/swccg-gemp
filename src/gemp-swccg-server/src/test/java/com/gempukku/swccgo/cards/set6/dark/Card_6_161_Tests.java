package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("iknow", "8_56");
                    put("luke", "1_19");
                    put("strong", "1_116");
                    put("clash", "5_38");
                    put("lando", "5_5");
                    put("lstrooper", "5_3");
                }},
                new HashMap<>() {{
                    put("wounded", "6_161");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("trooper", "5_95");
                    put("aurra", "11_52");
                    put("presence", "1_227");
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
    public void WoundedWookieeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wounded").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Light Side adds two battle destiny with I Know and draws 1, 6 and 2. */
    private void LSDrawsThreeBattleDestinies(VirtualTableScenario scn) {
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var iknow = scn.GetLSCard("iknow");
        var wounded = scn.GetDSCard("wounded");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(iknow);
        scn.MoveCardsToDSHand(wounded);
        scn.MoveCardsToLocation(site, han, leia, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(iknow, "Add two battle destiny");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(1);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(wounded));
    }

    @Test
    public void WoundedWookieeCancelsAllButTwoOfMoreThanTwoBattleDestinyDraws() {
        var scn = GetScenario();
        //test1: Dark Side chooses which one draw is canceled
        //test2: the other two still count
        var wounded = scn.GetDSCard("wounded");

        scn.StartGame();
        LSDrawsThreeBattleDestinies(scn);
        var six = scn.GetLSDestiny(6);
        scn.DSPlayCard(wounded);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetChoiceMin()); //test1
        assertEquals(1, scn.DSGetChoiceMax());
        scn.DSChooseCard(six);
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetLSTotalDestiny()); //test2
        assertInZone(Zone.LOST_PILE, wounded);
    }

    /** Light Side is about to draw four battle destinies: 1, 6, 2 and 5. */
    private void LSStartsDrawingFourBattleDestinies(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var iknow = scn.GetLSCard("iknow");
        var strong = scn.GetLSCard("strong");
        var han = scn.GetLSCard("han");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(iknow, strong);
        scn.MoveCardsToDSHand(scn.GetDSCard("wounded"));
        scn.MoveCardsToLocation(site, luke, han, leia, scn.GetDSCard("tarkin"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(iknow, "Add two battle destiny");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPlayCard(strong);
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertEquals(4, scn.GetLSBattleDestinyCount());
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(1);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
    }

    /** Passes responses until Dark Side may play Wounded Wookiee; the number of completed draws must then be as given. */
    private void PassUntilWoundedMayBePlayedAfterDraw(VirtualTableScenario scn, int draws) {
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("wounded")));
        assertEquals(draws, scn.gameState().getTopDrawDestinyState().getDrawDestinyEffect().getCompletedDestinyValues().size());
    }

    @Test
    public void WoundedWookieePlayedAfterThirdOfFourDrawsDoesNotAffectFourthDraw() {
        var scn = GetScenario();
        //test1: first offered after the third draw, not after the second
        //test2: only one of the three draws made is canceled
        //test3: the fourth draw still counts
        var wounded = scn.GetDSCard("wounded");

        scn.StartGame();
        LSStartsDrawingFourBattleDestinies(scn);
        PassUntilWoundedMayBePlayedAfterDraw(scn, 3); //test1
        var six = scn.GetLSDestiny(6);
        scn.DSPlayCard(wounded);
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //test2
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(1, scn.DSGetChoiceMax());
        scn.DSChooseCard(six);
        scn.PassDestinyDrawResponses();
        PassResponsesUntil(scn, () -> scn.gameState().getTopDrawDestinyState() == null);
        assertEquals(1 + 2 + 5, scn.GetLSTotalDestiny()); //test3
        assertInZone(Zone.LOST_PILE, wounded);
    }

    @Test
    public void WoundedWookieeMayCancelTheThirdDrawItself() {
        var scn = GetScenario();

        scn.StartGame();
        LSStartsDrawingFourBattleDestinies(scn);
        PassUntilWoundedMayBePlayedAfterDraw(scn, 3);
        var two = scn.GetLSDestiny(2);
        scn.DSPlayCard(scn.GetDSCard("wounded"));
        scn.PassAllResponses();
        scn.DSChooseCard(two);
        PassResponsesUntil(scn, () -> scn.gameState().getTopDrawDestinyState() == null);
        assertEquals(1 + 6 + 5, scn.GetLSTotalDestiny());
    }

    @Test
    public void WoundedWookieeHeldUntilAllFourDrawsAreMadeCancelsTwo() {
        var scn = GetScenario();
        var wounded = scn.GetDSCard("wounded");

        scn.StartGame();
        LSStartsDrawingFourBattleDestinies(scn);
        PassUntilWoundedMayBePlayedAfterDraw(scn, 3);
        scn.DSPass();
        PassUntilWoundedMayBePlayedAfterDraw(scn, 4);
        scn.DSPass();
        PassResponsesUntil(scn, () -> scn.gameState().getTopDrawDestinyState() == null);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(wounded));
        var six = scn.GetLSDestiny(6);
        var five = scn.GetLSDestiny(5);
        scn.DSPlayCard(wounded);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetChoiceMin());
        scn.DSChooseCards(six, five);
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetLSTotalDestiny());
    }

    @Test
    public void WoundedWookieeCannotCancelWhenOpponentDrewOnlyTwoBattleDestinies() {
        var scn = GetScenario();
        //test1: Luke's draw and one added by The Force Is Strong With This One
        var luke = scn.GetLSCard("luke");
        var strong = scn.GetLSCard("strong");
        var wounded = scn.GetDSCard("wounded");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(strong);
        scn.MoveCardsToDSHand(wounded);
        scn.MoveCardsToLocation(site, luke, tarkin);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(strong);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount()); //test1
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER"));
        assertFalse(scn.DSCardPlayAvailable(wounded));
    }

    @Test
    public void WoundedWookieeCancelsGameTextOfRebelPresentForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: a Rebel may be chosen, a Light Side alien may not
        //test2: Luke loses his immunity to attrition this turn
        //test3: he has it again next turn
        var luke = scn.GetLSCard("luke");
        var lando = scn.GetLSCard("lando");
        var leia = scn.GetLSCard("leia");
        var wounded = scn.GetDSCard("wounded");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToDSHand(wounded);
        scn.MoveCardsToLocation(site, luke, lando, leia, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        scn.DSPlayCard(wounded, "game text");
        assertTrue(scn.DSHasCardChoicesAvailable(luke, leia)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(lando));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test2
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test3
    }

    @Test
    public void WoundedWookieeCannotCancelGameTextWithoutYourNonUniqueAlienInBattle() {
        var scn = GetScenario();
        //test1: a unique alien and an Imperial do not count, nor does the opponent's non-unique alien
        //test2: nor does your non-unique alien at another site
        var luke = scn.GetLSCard("luke");
        var lstrooper = scn.GetLSCard("lstrooper");
        var wounded = scn.GetDSCard("wounded");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var aurra = scn.GetDSCard("aurra");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(wounded);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLocation(site, luke, lstrooper, vader, aurra);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.DSCardPlayAvailable(wounded)); //test1, test2
    }

    @Test
    public void WoundedWookieeCancelsClashOfSabers() {
        var scn = GetScenario();
        var clash = scn.GetLSCard("clash");
        var wounded = scn.GetDSCard("wounded");
        var presence = scn.GetDSCard("presence");

        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), presence);
        scn.MoveCardsToLSHand(clash);
        scn.MoveCardsToDSHand(wounded);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(clash, "Presence Of The Force");
        scn.LSChooseCard(presence);
        scn.DSPlayCard(wounded);
        scn.PassAllResponses();
        assertInZone(Zone.ATTACHED, presence);
        assertInZone(Zone.LOST_PILE, clash, wounded);
    }
}
