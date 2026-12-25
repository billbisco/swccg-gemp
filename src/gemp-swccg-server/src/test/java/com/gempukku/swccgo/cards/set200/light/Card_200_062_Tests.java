package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** Gold Leader In Gold 1 */
public class Card_200_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_62"); // Gold Leader In Gold 1
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("pilot", "9_99"); // Baron Soontir Fel
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GoldLeaderInGold1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gold Leader In Gold 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
        assertTrue(card.hasPersona(Persona.GOLD_1));
    }

    @Test
    public void GoldLeaderInGold1ProvidesAbilityOfTwoAndStopsOpponentFromReactingHere() {
        var scn = GetScenario();


        assertFalse(DefenderMayReact(scn, "card"));
    }

    @Test
    public void GoldLeaderInGold1AnotherStarshipDoesNotStopReacts() {
        var scn = GetScenario();


        assertTrue(DefenderMayReact(scn, "xwing"));
    }

    @Test
    public void GoldLeaderInGold1OpponentUsesOneForceToDrawBattleDestinyHere() {
        var scn = GetScenario();


        DrawDarkBattleDestiny(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSExpectDecision("use 1 Force to draw a card for battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(1, scn.gameState().getBattleState().getNumBattleDestinyDrawn(VirtualTableScenario.DS));
    }

    @Test
    public void GoldLeaderInGold1OpponentWhoDoesNotUseForceDrawsNoBattleDestinyHere() {
        var scn = GetScenario();


        DrawDarkBattleDestiny(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    private boolean DefenderMayReact(VirtualTableScenario scn, String starship) {
        var defender = scn.GetDSCard("defender");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetLSCard(starship), scn.GetDSCard("destroyer"));
        scn.MoveCardsToDSHand(defender);
        scn.EnsureDSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(defender);
    }

    private void DrawDarkBattleDestiny(VirtualTableScenario scn) {
        var destroyer = scn.GetDSCard("destroyer");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetLSCard("card"), destroyer);
        scn.BoardAsPilot(destroyer, scn.GetDSCard("pilot"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
    }
}
