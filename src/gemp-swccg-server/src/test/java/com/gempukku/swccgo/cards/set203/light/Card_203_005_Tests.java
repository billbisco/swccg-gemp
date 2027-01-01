package com.gempukku.swccgo.cards.set203.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Endor Commando Team */
public class Card_203_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "203_5"); // Endor Commando Team
                    put("luke", "1_19"); // Luke Skywalker
                    put("endor", "8_72"); // Endor: Dense Forest
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorCommandoTeamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor Commando Team", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.TROOPER);
        }});
    }

    @Test
    public void EndorCommandoTeamDeploysForOneLessToEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("endor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("endor"), scn.GetLSCard("card"));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void EndorCommandoTeamLosesTwoPowerUntilEndOfTurnWhenHit() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("card").isHit());
        assertEquals(6, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void EndorCommandoTeamKeepsForfeitOfOtherRebelsPresentFromBeingReducedInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromHavingForfeitReduced(scn.gameState(), scn.GetLSCard("luke")));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromHavingForfeitReduced(scn.gameState(), scn.GetLSCard("luke")));
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromHavingForfeitReduced(scn.gameState(), scn.GetLSCard("card")));
    }
}
