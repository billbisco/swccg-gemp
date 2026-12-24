package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo (a smuggler)
                    put("dash", "10_6"); // Dash Rendar (a smuggler)
                    put("wookiee", "216_23"); // Chewbacca, Defender Of Kashyyyk (not a smuggler)
                    put("ben", "15_9");
                    put("luke", "1_19");
                    put("tibrin", "6_87");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("bossk", "601_3");
                    put("tie", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BosskStatsAreCorrect() {
        /**
         * Title: Bossk
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Dagobah, Pilot, Warrior, Legacy Block 2
         * Keywords: Bounty Hunter
         * Species: Trandoshan
         * Persona: Bossk
         * Set: Virtual Block 2
         * Lore: Male Trandoshan bounty hunter. Strong but clumsy. Extremely proud and arrogant. Suffered a humiliating defeat at the hands of Chewbacca and his partner Han Solo.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bossk").getBlueprint();

        assertEquals("Bossk", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Male Trandoshan bounty hunter. Strong but clumsy. Extremely proud and arrogant. Suffered a humiliating defeat at the hands of Chewbacca and his partner Han Solo.", card.getLore());
        assertEquals(Species.TRANDOSHAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.BOSSK));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BosskAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("tie"));
        int power = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("bossk"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    @Test
    public void BosskAtSameSiteAsSmugglerIsPowerPlusThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bossk"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("bossk")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(7, scn.GetPower(scn.GetDSCard("bossk")));
    }

    private int LSDestinyLimit(String companion) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bossk"), scn.GetLSCard("ben"), scn.GetLSCard(companion));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        return scn.GetLSBattleDestinyLimit();
    }

    @Test
    public void BosskWithOpponentsSmugglerOrWookieeLimitsOpponentToOneBattleDestiny() {
        assertEquals(1, LSDestinyLimit("han"));
        assertEquals(1, LSDestinyLimit("wookiee"));
        assertTrue(LSDestinyLimit("luke") > 1);
    }

    @Test
    public void BosskIsImmuneToAttritionLessThanNumberOfOpponentsSmugglersOnTable() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bossk"));
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("bossk")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        assertEquals(1, AttritionImmunity(scn, scn.GetDSCard("bossk")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dash"));
        assertEquals(2, AttritionImmunity(scn, scn.GetDSCard("bossk")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
