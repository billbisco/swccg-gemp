package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

public class Card_5_42_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("approach", "5_42");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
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
    public void DarkApproachStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("approach").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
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

    private void DSBattles(VirtualTableScenario scn) {
        var approach = scn.GetLSCard("approach");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLSHand(approach);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(approach));
    }

    @Test
    public void DarkApproachMakesOpponentsCharacterLoseImmunityToAttritionForRemainderOfBattle() {
        var scn = GetScenario();
        //test1: Vader has none during the battle
        //test2: he has it again after the battle, in the same turn
        var approach = scn.GetLSCard("approach");
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.AttachCardsTo(trooper, blaster);
        var query = scn.game().getModifiersQuerying();
        DSBattles(scn);
        float immunity = query.getImmunityToAttritionLessThan(scn.gameState(), vader);
        assertTrue(immunity > 0);
        scn.LSPlayCard(approach, "immunity");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon); //test1
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
        assertFalse(scn.IsActiveBattle());
        assertEquals(immunity, query.getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon); //test2
    }

    @Test
    public void DarkApproachCannotCancelImmunityToAttritionWithoutCharacterWeaponPresent() {
        var scn = GetScenario();
        var approach = scn.GetLSCard("approach");

        scn.StartGame();
        DSBattles(scn);
        assertTrue(scn.LSCardPlayAvailable(approach, "destiny"));
        assertFalse(scn.LSCardPlayAvailable(approach, "immunity"));
    }
}
