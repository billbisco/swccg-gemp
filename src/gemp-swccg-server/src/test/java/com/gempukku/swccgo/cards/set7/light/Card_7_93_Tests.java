package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_93_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fault", "7_93");
                    put("han", "1_11");
                    put("lando", "5_5");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void ItsNotMyFaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fault").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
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

    /** Dark Side initiates battle at a site against the given characters while Light Side has the given Force. */
    private void DSBattles(VirtualTableScenario scn, int force) {
        var fault = scn.GetLSCard("fault");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(fault);
        scn.SkipToPhase(Phase.BATTLE);
        if (force > 0) {
            scn.EnsureLSForcePile(force);
        }
        scn.DrainLSForcePileTo(force);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
    }

    @Test
    public void ItsNotMyFaultMakesCharacterImmuneToAttritionForItsAbilityInForce() {
        var scn = GetScenario();
        //test1: only characters present whose ability can be paid
        //test2: costs Force equal to the character's ability
        //test3: immune to all attrition, only until the end of the battle
        var fault = scn.GetLSCard("fault");
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        DSBattles(scn, 3);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(fault));
        scn.LSPlayCard(fault);
        assertTrue(scn.LSHasCardChoiceAvailable(trooper)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(leia));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(3 - 1, scn.GetLSForcePileCount()); //test2
        assertInZone(Zone.USED_PILE, fault);
        scn.SkipToPowerSegment();
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper) > 1000); //test3
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
    }

    @Test
    public void ItsNotMyFaultIsFreeForHanOrLando() {
        var scn = GetScenario();
        var fault = scn.GetLSCard("fault");
        var han = scn.GetLSCard("han");
        var lando = scn.GetLSCard("lando");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, lando, trooper);
        DSBattles(scn, 0);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(fault));
        scn.LSPlayCard(fault);
        assertTrue(scn.LSHasCardChoicesAvailable(han, lando));
        assertFalse(scn.LSHasCardChoiceAvailable(trooper));
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, fault);
    }

    @Test
    public void ItsNotMyFaultCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var fault = scn.GetLSCard("fault");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, vader);
        scn.MoveCardsToLSHand(fault);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.LSCardPlayAvailable(fault));
    }
}
