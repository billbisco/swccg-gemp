package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rescue", "2_52");
                    put("rescue2", "2_52");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("bothan", "7_5");
                }},
                new HashMap<>() {{
                    put("despair", "5_116");
                    put("block", "1_284");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("1_285"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DespairStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("despair").getBlueprint();

        assertEquals("Despair", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DespairStopsAnotherRebelFromApplyingAbilityTowardBattleDestiny() {
        var scn = GetScenario();
        var rescue = scn.GetLSCard("rescue");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var despair = scn.GetDSCard("despair");
        var block = scn.GetDSCard("block");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(block);
        scn.MoveCardsToLocation(block, trooper, leia);
        scn.CaptureCardWith(trooper, luke);
        scn.MoveCardsToLocation(dsSite, obiwan, trooper2);
        scn.MoveCardsToDSHand(despair);
        scn.MoveCardsToLSHand(rescue);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(rescue);
        scn.LSChooseCard(leia);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseOption("Imprisonment");
        scn.LSPass();
        scn.DSPlayCard(despair);
        assertTrue(scn.DSHasCardChoiceNotAvailable(leia));
        scn.DSChooseCard(obiwan);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obiwan, despair));
        assertEquals(6, scn.GetAbility(obiwan), scn.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        assertEquals(0, scn.GetBattleDestinyAbility(obiwan), scn.epsilon);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DespairIsLostWhenCaptiveIsReleased() {
        var scn = GetScenario();
        var rescue = scn.GetLSCard("rescue");
        var rescue2 = scn.GetLSCard("rescue2");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var bothan = scn.GetLSCard("bothan");
        var despair = scn.GetDSCard("despair");
        var block = scn.GetDSCard("block");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(block);
        scn.MoveCardsToLocation(block, trooper, leia, bothan);
        scn.CaptureCardWith(trooper, luke);
        scn.MoveCardsToLocation(dsSite, obiwan);
        scn.MoveCardsToDSHand(despair);
        scn.MoveCardsToLSHand(rescue);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(rescue);
        scn.LSChooseCard(leia);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseOption("Imprisonment");
        scn.LSPass();
        scn.DSPlayCard(despair);
        scn.DSChooseCard(obiwan);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obiwan, despair));

        scn.MoveCardsToLSHand(rescue2);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(rescue2);
        scn.LSChooseCard(bothan);
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, despair);
    }

    @Test
    public void DespairExcludesLeiaFromBeingHighestAbilityCharacter() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var despair = scn.GetDSCard("despair");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, leia);
        assertTrue(Filters.highestAbilityCharacter(leia, scn.LS).accepts(scn.game(), leia));
        scn.AttachCardsTo(leia, despair);
        assertFalse(Filters.highestAbilityCharacter(leia, scn.LS).accepts(scn.game(), leia));
    }
}
