package com.gempukku.swccgo.cards.set1117.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1117_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "1117_5");
                    put("obiwan", "1_21");
                    put("luke", "1_19"); // not a Jedi
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // defense value 6
                    put("trooper", "1_194"); // defense value 1
                }},
                10, 10,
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
    public void ElegantLightsaberStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();
        assertEquals("Elegant Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ElegantLightsaberDeploysOnlyOnAJedi() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(saber));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(saber));
        scn.LSDeployCard(saber);
        scn.PassAllResponses();
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("obiwan"))) {
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
            scn.LSChooseCard(scn.GetLSCard("obiwan"));
        }
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("obiwan"), saber.getAttachedTo());
    }

    private VirtualTableScenario drainAt(PhysicalCardImpl[] site, boolean atOpponentsSite) {
        var scn = GetScenario();
        scn.StartGame();
        site[0] = atOpponentsSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site[0], scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site[0]);
        return scn;
    }

    @Test
    public void ElegantLightsaberMayAddOneToForceDrainAtOpponentsSite() {
        var site = new PhysicalCardImpl[1];
        var scn = drainAt(site, true);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Add 1 to Force drain"));
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void ElegantLightsaberDoesNotAddToForceDrainAtYourOwnSite() {
        var site = new PhysicalCardImpl[1];
        var scn = drainAt(site, false);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetForceDrainTotal());
    }

    /** Obi-Wan swings at the target with no Force available, drawing the two weapon destinies. */
    private VirtualTableScenario swingAt(String target, int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        while (scn.AwaitingDSWeaponsSegmentActions()) {
            scn.DSPass();
        }
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("vader"), scn.GetDSCard("trooper")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ElegantLightsaberHitsForFreeWhenTotalDestinyExceedsDefenseValue() {
        assertTrue(swingAt("vader", 4, 3).GetDSCard("vader").isHit());
    }

    @Test
    public void ElegantLightsaberDoesNotHitWhenTotalDestinyEqualsDefenseValue() {
        assertFalse(swingAt("vader", 3, 3).GetDSCard("vader").isHit());
    }

    /** Swings at Vader, draws a battle destiny of 5 and has Dark Side forfeit Vader. Returns the attrition that Vader satisfied. */
    private int attritionSatisfiedByVader(int first, int second, boolean hit) {
        var scn = swingAt("vader", first, second);
        var vader = scn.GetDSCard("vader");
        assertEquals(hit, vader.isHit());
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        scn.PassDamageSegmentActions();
        assertEquals(5, scn.GetUnpaidDSAttrition());
        scn.LSPass(); // no attrition or battle damage for Light Side to pay
        assertTrue(scn.DSDecisionAvailable("to forfeit"));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vader);
        // The battle ends once all attrition and battle damage is satisfied.
        return scn.IsActiveBattle() ? 5 - scn.GetUnpaidDSAttrition() : 5;
    }

    @Test
    public void ElegantLightsaberHitCharacterMayNotSatisfyAttrition() {
        //test1: Vader hit by Elegant Lightsaber satisfies no attrition when forfeited
        //test2: the same Vader, not hit, satisfies all of it
        assertEquals(0, attritionSatisfiedByVader(7, 6, true)); //test1
        assertEquals(5, attritionSatisfiedByVader(1, 1, false)); //test2
    }
}
