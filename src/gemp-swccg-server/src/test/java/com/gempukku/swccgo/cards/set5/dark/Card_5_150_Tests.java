package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

public class Card_5_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("anger", "5_150");
                    put("warrior", "1_194");
                    put("blaster", "1_317");
                    put("tarkin", "1_179");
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
    public void ReleaseYourAngerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anger").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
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

    private void LSBattles(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var anger = scn.GetDSCard("anger");
        var tarkin = scn.GetDSCard("tarkin");
        scn.MoveCardsToDSHand(anger);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, tarkin);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(anger));
    }

    @Test
    public void ReleaseYourAngerMakesOpponentsCharacterLoseImmunityToAttritionForRemainderOfBattle() {
        var scn = GetScenario();
        //test1: Luke has none during the battle
        //test2: he has it again after the battle, in the same turn
        var luke = scn.GetLSCard("luke");
        var anger = scn.GetDSCard("anger");
        var warrior = scn.GetDSCard("warrior");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.AttachCardsTo(warrior, blaster);
        var query = scn.game().getModifiersQuerying();
        LSBattles(scn);
        float immunity = query.getImmunityToAttritionLessThan(scn.gameState(), luke);
        assertTrue(immunity > 0);
        scn.DSPlayCard(anger, "immunity");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test1
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
        assertFalse(scn.IsActiveBattle());
        assertEquals(immunity, query.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test2
    }

    @Test
    public void ReleaseYourAngerCannotCancelImmunityToAttritionWithoutCharacterWeaponPresent() {
        var scn = GetScenario();
        var anger = scn.GetDSCard("anger");

        scn.StartGame();
        LSBattles(scn);
        assertTrue(scn.DSCardPlayAvailable(anger, "destiny"));
        assertFalse(scn.DSCardPlayAvailable(anger, "immunity"));
    }
}
