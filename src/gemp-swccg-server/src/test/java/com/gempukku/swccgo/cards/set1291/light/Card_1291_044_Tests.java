package com.gempukku.swccgo.cards.set1291.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Jaina Solo (1291_44): the current (Legacy) card. */
public class Card_1291_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jaina", "1291_44");
                    put("xwing", "1_146");
                    put("red9", "7_148");
                    put("wedge", "205_1");
                    put("ywing", "1_147");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                40, 40,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Virtual Block 9.1 sheet text (2014-01-10), the latest and only published version; GEMP showed a PC data-error wording ('another Solo'). Same play. */
    @Test
    public void JainaSoloCurrentCardIsTheLatestText() {
        assertCurrentCard("1291_44", "Jaina Solo",
                "Adds 3 to power of anything she pilots. X-wings deploy -1 (and are immune to attrition < 5) here. During your control phase, may take one non-unique X-wing (or Rogue Squadron pilot) into hand from Reserve Deck; reshuffle. Adds one battle destiny with a Skywalker or a Solo. Immune to attrition < 4 (< 6 if with Leia).");
    }

    @Test
    public void JainaSoloStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jaina").getBlueprint();

        assertEquals("Jaina Solo", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.NEW_REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NEW_REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_9);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.PADAWAN);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private int forceSpent(VirtualTableScenario scn, PhysicalCardImpl ship, PhysicalCardImpl system) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(ship, system);
        return force - scn.GetLSForcePileCount();
    }


    @Test
    public void JainaSoloAddsThreeToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var ywing = scn.GetLSCard("ywing");
        var tibrin = scn.GetLSCard("starting-location");

        scn.StartGame();
        scn.MoveCardsToLocation(tibrin, ywing);
        int power = scn.GetPower(ywing);
        scn.BoardAsPilot(ywing, jaina);
        assertEquals(power + 3, scn.GetPower(ywing));
    }

    @Test
    public void JainaSoloMakesXWingsHereDeployMinusOneAndImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var ywing = scn.GetLSCard("ywing");
        var xwing = scn.GetLSCard("xwing");
        var tibrin = scn.GetLSCard("starting-location");

        scn.StartGame();
        scn.MoveCardsToLocation(tibrin, ywing);
        scn.BoardAsPilot(ywing, jaina);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(1, forceSpent(scn, xwing, tibrin)); //2 printed
        assertEquals(5, immunity(scn, xwing), scn.epsilon);
        assertEquals(0, immunity(scn, ywing), scn.epsilon);
    }

    @Test
    public void JainaSoloDoesNotHelpXWingsElsewhere() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var xwing = scn.GetLSCard("xwing");
        var tibrin = scn.GetLSCard("starting-location");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jaina);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(2, forceSpent(scn, xwing, tibrin));
        assertEquals(0, immunity(scn, xwing), scn.epsilon);
    }

    @Test
    public void JainaSoloTakesANonUniqueXWingOrARogueSquadronPilotDuringControlPhase() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var xwing = scn.GetLSCard("xwing");
        var red9 = scn.GetLSCard("red9");
        var wedge = scn.GetLSCard("wedge");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jaina);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(xwing, red9, wedge, rebel);
        scn.LSUseCardAction(jaina, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //not Red 9 or the Rebel Trooper
        scn.LSChooseCard(wedge);
        scn.PassAllResponses();
        assertInHand(wedge);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(jaina));
    }

    @Test
    public void JainaSoloAddsOneBattleDestinyWithASkywalkerOrASolo() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jaina, luke, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void JainaSoloAddsNoBattleDestinyWithAnyoneElse() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jaina, rebel, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void JainaSoloIsImmuneToAttritionLessThanFourOrSixWithLeia() {
        var scn = GetScenario();
        var jaina = scn.GetLSCard("jaina");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jaina, han);
        assertEquals(4, immunity(scn, jaina), scn.epsilon);
        scn.MoveCardsToLocation(site, leia);
        assertEquals(6, immunity(scn, jaina), scn.epsilon);
    }
}
