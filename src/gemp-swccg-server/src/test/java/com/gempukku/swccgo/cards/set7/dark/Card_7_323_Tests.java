package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_323_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("blaster", "7_323");
                    put("ponda", "1_190");
                    put("evazan", "1_172");
                    put("trooper", "1_194");
                    put("pilot", "1_180");
                }}
        );
    }

    @Test
    public void PondaBabasHoldoutBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("blaster").getBlueprint();

        assertEquals("Ponda Baba's Hold-out Blaster", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void PondaBabasHoldoutBlasterDeploysOnYourWarriorForTwoForce() {
        var scn = GetScenario();
        var blaster = scn.GetDSCard("blaster");
        var evazan = scn.GetDSCard("evazan");
        var trooper = scn.GetDSCard("trooper");
        var pilot = scn.GetDSCard("pilot");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not on a character who is neither warrior nor smuggler
        //test2: 2 Force on a warrior
        scn.MoveCardsToLocation(dsSite, evazan, trooper, pilot);
        scn.MoveCardsToDSHand(blaster);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(blaster);
        assertTrue(scn.DSHasCardChoicesAvailable(evazan, trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(pilot)); //test1
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, blaster));
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void PondaBabasHoldoutBlasterDeploysFreeOnYourSmugglerWhoIsAlsoAWarrior() {
        var scn = GetScenario();
        var blaster = scn.GetDSCard("blaster");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, evazan);
        scn.MoveCardsToDSHand(blaster);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(blaster);
        scn.DSChooseCard(evazan);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(evazan, blaster));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void PondaBabasHoldoutBlasterMayDeployOnPondaBabaAsAReact() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetDSCard("blaster");
        var ponda = scn.GetDSCard("ponda");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ponda, evazan, luke);
        scn.MoveCardsToDSHand(blaster);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.DSUseCardAction(blaster);
        assertFalse(scn.DSHasCardChoiceAvailable(evazan));
        scn.DSChooseCard(ponda);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ponda, blaster));
    }

    @Test
    public void PondaBabasHoldoutBlasterMayNotDeployOnAnotherSmugglerAsAReact() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetDSCard("blaster");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, evazan, luke);
        scn.MoveCardsToDSHand(blaster);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInHand(blaster);
    }

    @Test
    public void PondaBabasHoldoutBlasterHitsWithDestinyPlusOneAboveDefenseValueAndMakesForfeitZero() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetDSCard("blaster");
        var ponda = scn.GetDSCard("ponda");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ponda, luke);
        scn.AttachCardsTo(ponda, blaster);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(blaster);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertEquals(0, scn.GetForfeit(luke));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void PondaBabasHoldoutBlasterMissesWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetDSCard("blaster");
        var ponda = scn.GetDSCard("ponda");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ponda, luke);
        scn.AttachCardsTo(ponda, blaster);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(blaster);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isHit());
        assertEquals(7, scn.GetForfeit(luke));
    }
}
