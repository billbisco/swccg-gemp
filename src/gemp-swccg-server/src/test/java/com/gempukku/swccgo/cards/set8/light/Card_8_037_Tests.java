package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("countmein", "8_37");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("thatsone", "8_41");
                    put("iknow", "8_56");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void CountMeInStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("countmein").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void CountMeInDeploysOnLeiaIfThatsOneIsOnTable() {
        var scn = GetScenario();
        //test1: not without That's One
        //test2: only on Leia
        var countmein = scn.GetLSCard("countmein");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var thatsone = scn.GetLSCard("thatsone");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia, han, chewie);
        scn.MoveCardsToLSHand(countmein);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(countmein)); //test1
        scn.AttachCardsTo(chewie, thatsone);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(countmein);
        assertTrue(scn.LSHasCardChoicesNotAvailable(han, chewie)); //test2
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(leia, countmein));
    }

    /** Leia, with or without the Effect, and the cards battle Vader and a stormtrooper on Light Side's turn. */
    private void LeiaBattles(VirtualTableScenario scn, boolean withEffect, PhysicalCardImpl... cards) {
        var countmein = scn.GetLSCard("countmein");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, stormtrooper, leia);
        scn.MoveCardsToLocation(site, cards);
        if (withEffect)
            scn.AttachCardsTo(leia, countmein);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    private void LSPlaysIKnow(VirtualTableScenario scn, boolean withEffect) {
        var iknow = scn.GetLSCard("iknow");
        var han = scn.GetLSCard("han");
        scn.MoveCardsToLSHand(iknow);
        LeiaBattles(scn, withEffect, han);
        scn.LSPlayCard(iknow);
        scn.PassAllResponses();
    }

    @Test
    public void CountMeInMakesIKnowAUsedInterrupt() {
        var scn = GetScenario();
        var iknow = scn.GetLSCard("iknow");
        scn.StartGame();
        LSPlaysIKnow(scn, true);
        assertInZone(Zone.USED_PILE, iknow);
    }

    @Test
    public void CountMeInIsWhatMakesIKnowUsed() {
        var scn = GetScenario();
        var iknow = scn.GetLSCard("iknow");
        scn.StartGame();
        LSPlaysIKnow(scn, false);
        assertInZone(Zone.LOST_PILE, iknow);
    }

    @Test
    public void CountMeInMaySubstituteLeiasAbilityForBattleDestinyWhenSheIsBattlingWithHanAndChewie() {
        var scn = GetScenario();
        //test1: Leia's ability of 3 is the battle destiny
        //test2: no card is drawn
        var countmein = scn.GetLSCard("countmein");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        scn.StartGame();
        LeiaBattles(scn, true, han, chewie);
        int reserve = scn.GetLSReserveDeckCount();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(countmein, "Substitute destiny"));
        scn.LSUseCardAction(countmein, "Substitute destiny");
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("battle destiny?"));
        assertEquals(3, scn.GetLSTotalDestiny()); //test1
        assertEquals(reserve, scn.GetLSReserveDeckCount()); //test2
    }

    /** A blaster fires at the stormtrooper, whose defense value is 1, with a destiny of 0 on top of the Reserve Deck. */
    private void LSFiresBlasterAtStormtrooper(VirtualTableScenario scn) {
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.AttachCardsTo(luke, blaster);
        scn.EnsureLSForcePile(5);
        LeiaBattles(scn, true, han, chewie, luke);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(stormtrooper);
    }

    @Test
    public void CountMeInMaySubstituteLeiasAbilityForWeaponDestinyOncePerBattle() {
        var scn = GetScenario();
        //test1: 3 is more than 1
        //test2: not again for battle destiny in this battle
        var countmein = scn.GetLSCard("countmein");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        LSFiresBlasterAtStormtrooper(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(countmein, "Substitute destiny"));
        scn.LSUseCardAction(countmein, "Substitute destiny");
        scn.PassAllResponses();
        assertTrue(stormtrooper.isHit()); //test1
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(countmein)); //test2
            return scn.DSDecisionAvailable("battle destiny?");
        });
    }

    @Test
    public void CountMeInMayBeDeclinedForWeaponDestiny() {
        var scn = GetScenario();
        var countmein = scn.GetLSCard("countmein");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        LSFiresBlasterAtStormtrooper(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(countmein, "Substitute destiny"));
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(stormtrooper.isHit());
    }

    private void SubstitutionIsNeverOffered(VirtualTableScenario scn) {
        var countmein = scn.GetLSCard("countmein");
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(countmein));
            return scn.DSDecisionAvailable("battle destiny?");
        });
    }

    @Test
    public void CountMeInCannotSubstituteWithoutChewieInTheBattle() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie);
        LeiaBattles(scn, true, han);
        SubstitutionIsNeverOffered(scn);
    }

    @Test
    public void CountMeInCannotSubstituteWithoutHanInTheBattle() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        LeiaBattles(scn, true, chewie);
        SubstitutionIsNeverOffered(scn);
    }

    @Test
    public void CountMeInCannotSubstituteForOpponentsBattleDestiny() {
        var scn = GetScenario();
        var countmein = scn.GetLSCard("countmein");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        scn.StartGame();
        LeiaBattles(scn, true, han, chewie);
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("battle destiny?"));
        scn.DSChooseYes();
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(countmein));
            return !scn.GetCurrentDecision().getText().contains("esponses");
        });
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
