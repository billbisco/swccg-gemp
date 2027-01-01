package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_259_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("sense", "1_109");
                    put("boshek", "1_4");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("alert", "7_259");
                    put("level4", "1_286");
                    put("vader", "1_168");
                    put("sentry", "1_213");
                    put("warroom", "1_287");
                    put("trooper", "1_170");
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
    public void PutAllSectionsOnAlertStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("alert").getBlueprint();

        assertEquals("Put All Sections On Alert", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PutAllSectionsOnAlertUsedTargetsOnlyRebelAtDeathStarOrExecutorSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var boshek = scn.GetLSCard("boshek");
        var obi = scn.GetLSCard("obi");
        var alert = scn.GetDSCard("alert");
        var level4 = scn.GetDSCard("level4");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(level4);
        scn.MoveCardsToDSHand(alert);
        scn.MoveCardsToLocation(level4, luke, boshek);
        scn.MoveCardsToLocation(dsLocation, obi);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(alert);
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        assertEquals(1, scn.DSGetCardChoiceCount());
    }

    @Test
    public void PutAllSectionsOnAlertUsedCancelsGameTextAndAbilityTowardBattleDestinyForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: no immunity to attrition, no battle destiny from ability
        //test2: over next turn
        var luke = scn.GetLSCard("luke");
        var alert = scn.GetDSCard("alert");
        var level4 = scn.GetDSCard("level4");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(level4);
        scn.MoveCardsToDSHand(alert);
        scn.MoveCardsToLocation(level4, luke, vader);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(alert);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, alert);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test1
        assertEquals(0, scn.GetBattleDestinyAbility(luke));
        assertEquals(4, scn.GetAbility(luke));
        scn.LSPass();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test2
        assertEquals(4, scn.GetBattleDestinyAbility(luke));
    }

    @Test
    public void PutAllSectionsOnAlertUsedIsImmuneToSense() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var alert = scn.GetDSCard("alert");
        var level4 = scn.GetDSCard("level4");

        scn.StartGame();
        scn.MoveLocationToTable(level4);
        scn.MoveCardsToDSHand(alert);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToLocation(level4, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(alert);
        scn.DSChooseCard(luke);
        assertFalse(scn.LSCardPlayAvailable(sense));
    }

    @Test
    public void PutAllSectionsOnAlertLostRetrievesUpToTwoCardsWithDeathStarInTitleIntoHand() {
        var scn = GetScenario();
        var alert = scn.GetDSCard("alert");
        var vader = scn.GetDSCard("vader");
        var sentry = scn.GetDSCard("sentry");
        var warroom = scn.GetDSCard("warroom");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(alert);
        scn.MoveCardsToTopOfDSLostPile(sentry, warroom, trooper, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayLostInterrupt(alert);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(sentry);
        scn.PassAllResponses();
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInHand(sentry, trooper);
        assertInZone(Zone.LOST_PILE, warroom, alert);
    }
}
