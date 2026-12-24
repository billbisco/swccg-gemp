package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Bravo Fighter (V) (Legacy Block 5, 1250_80 / 601_175): the PC card list text, the latest. */
public class Card_601_175_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "601_175");
                    put("r2", "2_14");
                    put("c3po", "1_5");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("black3", "1_300");
                    put("pilot", "1_174");
                }},
                20,
                20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BravoFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bravo").getBlueprint();
        
        assertEquals("Bravo Fighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.STARSHIP);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    @Test
    public void BravoFighterVCurrentTextIsTheLatestVersion() {
        var card = GetScenario().GetLSCard("bravo").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertNull(card.getLegacyVersion());
        assertEquals("Permanent pilot provides ability of 4. May add 1 astromech. During battle, may target a starship with no character piloting. Draw destiny. If destiny > defense value, target hit. Immune to attrition < 3.", card.getGameText());
    }

    private float ImmunityToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void BravoFighterVHasAbility4AndImmunityToAttritionLessThan3AndCarriesAnAstromech() {
        //test1: permanent pilot provides ability of 4
        //test2: immune to attrition < 3
        //test3: an astromech may deploy aboard, C-3PO may not
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var r2 = scn.GetLSCard("r2");
        var c3po = scn.GetLSCard("c3po");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bravo);
        assertEquals(4, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation())); //test1
        assertEquals(3, ImmunityToAttritionLessThan(scn, bravo), scn.epsilon); //test2
        scn.MoveCardsToLSHand(r2, c3po);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(c3po)); //test3
        scn.LSDeployCard(r2);
        scn.LSChooseCard(bravo);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(bravo, r2)); //test3
    }

    private VirtualTableScenario TargetTie(int destiny) {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var tie = scn.GetDSCard("tie");
        var black3 = scn.GetDSCard("black3");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, bravo, tie, black3);
        scn.BoardAsPilot(black3, scn.GetDSCard("pilot"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(bravo, "hit");
        assertTrue(scn.LSHasCardChoiceAvailable(tie));
        assertFalse(scn.LSHasCardChoiceAvailable(black3));
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void BravoFighterVHitsAStarshipWithNoCharacterPilotingWhenDestinyExceedsDefenseValue() {
        //test1: destiny 4 against defense value 3: hit
        //test2: once per battle
        //test3: destiny 3: not hit
        var scn = TargetTie(4);
        assertEquals(3, scn.GetDefense(scn.GetDSCard("tie")));
        assertTrue(scn.GetDSCard("tie").isHit()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bravo"), "hit")); //test2

        scn = TargetTie(3);
        assertFalse(scn.GetDSCard("tie").isHit()); //test3
    }
}
