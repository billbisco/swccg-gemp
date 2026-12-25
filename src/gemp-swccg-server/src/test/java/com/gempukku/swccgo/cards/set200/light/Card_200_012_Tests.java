package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cracken", "200_12");
                    put("scout", "3_16");
                    put("trooper", "1_28");
                    put("speeder", "3_67");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "208_59");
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
    public void GeneralAirenCrackenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cracken").getBlueprint();

        assertEquals("General Airen Cracken", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
            add(Keyword.SCOUT);
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    @Test
    public void GeneralAirenCrackenAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, cracken);
        assertEquals(5, scn.GetPower(speeder));
    }

    @Test
    public void GeneralAirenCrackenKeepsOpponentFromAddingDestinyToPowerOrAttritionHere() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, cracken, vader);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.game().getModifiersQuerying().mayNotAddDestinyDrawsToPower(scn.gameState(), scn.DS));
        assertFalse(scn.game().getModifiersQuerying().mayNotAddDestinyDrawsToPower(scn.gameState(), scn.LS));
        scn.DSUseCardAction(saber, "'Throw'");
        scn.PassAllResponses();
        assertEquals(0, scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.gameState(), scn.DS, false, false));
    }

    private int GetBattleDestinyWith(String companion) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("cracken"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void GeneralAirenCrackenAddsOneBattleDestinyWhileScoutsAndSpiesProvideAllYourAbility() {
        assertEquals(1, GetBattleDestinyWith("scout"));
        assertEquals(0, GetBattleDestinyWith("trooper"));
    }

    @Test
    public void GeneralAirenCrackenPeeksAtTopCardOfOpponentsForcePileOncePerTurn() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, cracken);
        scn.DSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(cracken, "Peek");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
        scn.LSDismissRevealedCards();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(cracken));
    }
}
