package com.gempukku.swccgo.cards.set2261.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** One Beautiful Thing PC-E1 version of 1261_46. */
public class Card_2261_1046_Tests {
    private static final String BATTLE = "Add destiny to power and reset attrition";

    private VirtualTableScenario scenario(String obtId) {
        return new VirtualTableScenario(new HashMap<>(Map.of("luke", "1_19")),
                new HashMap<>(Map.of("obt", obtId, "juno", "1117_12", "male", "1_174", "third", "1_176")),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }


    @Test
    public void OneBeautifulThingTakingJunoPlacesTheInterruptInUsedPile() {
        var scn = scenario("2261_1046");
        var obt = scn.GetDSCard("obt");
        var juno = scn.GetDSCard("juno");
        scn.StartGame();
        scn.MoveCardsToDSHand(obt);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToBottomOfDSReserveDeck(juno);
        assertTrue(scn.DSCardPlayAvailable(obt, "Take Black Leader into hand"));
        scn.DSPlayCard(obt, "Take Black Leader into hand");
        for (int i = 0; i < 8 && juno.getZone() != Zone.HAND; i++) {
            if (scn.DSHasCardChoiceAvailable(juno)) scn.DSChooseCard(juno);
            else if (scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("Force to lose"))
                scn.DSChoose(new String[]{scn.DSGetCardChoices().getFirst()});
            else scn.PassAllResponses();
        }
        assertInZone(Zone.HAND, juno);
        scn.PassAllResponses();
        // Printed as a Used Interrupt (GEMP used to code it as Lost).
        assertInZone(Zone.USED_PILE, obt);
    }

    /** Battle at Luke's site with your male and female; optionally a third character of yours with ability is there. */
    boolean battleActionAvailable(String obtId, boolean thirdThere) {
        var scn = scenario(obtId);
        var obt = scn.GetDSCard("obt");
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("juno"), scn.GetDSCard("male"));
        if (thirdThere)
            scn.MoveCardsToLocation(site, scn.GetDSCard("third"));
        scn.MoveCardsToDSHand(obt);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.IsBattleStarted());
        return scn.DSCardPlayAvailable(obt, BATTLE);
    }

    @Test
    public void OneBeautifulThingBattleClauseWithExactlyAMaleAndAFemaleThere() {
        assertTrue(battleActionAvailable("2261_1046", false));
    }

    @Test
    public void OneBeautifulThingBattleClauseIsNotOfferedWithAThirdCardWithAbilityThere() {
        // A third character of yours with ability at the battle site: not "only two". (GEMP treats your cards at the
        // battle location that do not participate as inactive, so "there" and the PC-E1 "participating" count the
        // same cards here; 2261_1046 keeps the participating filter literally.)
        assertFalse(battleActionAvailable("2261_1046", true));
        assertTrue(battleActionAvailable("2261_1046", false));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of()), new HashMap<>(Map.of("v", "2261_1046", "current", "1261_46")),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OneBeautifulThingIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetDSCard("v").getBlueprint(), scn.GetDSCard("current").getBlueprint(), "1261_46", "PC-E1",
                LocalDate.of(2012, 7, 21), LocalDate.of(2013, 4, 27),
                "Lose 1 Force to take Black Leader into hand from Reserve Deck (or retrieve); reshuffle. OR During battle where you have no Dark Jedi or droids and only two participating cards with ability (a male and a female), add one destiny to total power (and attrition against you = 0).");
    }

    private VirtualTableScenario GetPrintedScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("thing", "2261_1046");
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
    public void OneBeautifulThingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetPrintedScenario();
        var card = scn.GetDSCard("thing").getBlueprint();

        assertEquals("One Beautiful Thing", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_6);
        }});
    }

}
