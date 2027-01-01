package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Uncivilized Blaster */
public class Card_215_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_21"); // Uncivilized Blaster
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("owen", "15_10"); // Owen
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UncivilizedBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Uncivilized Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.VIRTUAL_SET_15);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void UncivilizedBlasterDeploysOnYourWarrior() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetLSCard("owen"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obiwan"), scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetShotAtVader(String shooter, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(shooter), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void UncivilizedBlasterHitByObiWanCostsOneForceAndMayNotBeUsedToSatisfyAttrition() {
        var scn = GetShotAtVader("obiwan", 5);
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("vader")));
    }

    @Test
    public void UncivilizedBlasterHitByAnotherWarriorHasNoExtraEffect() {
        var scn = GetShotAtVader("luke", 5);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertFalse(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("vader")));
    }

    @Test
    public void UncivilizedBlasterMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        assertFalse(GetShotAtVader("luke", 4).AwaitingDSForceLossPayment());
        var scn = GetShotAtVader("luke", 4);
        assertFalse(scn.GetDSCard("vader").isHit());
    }
}
