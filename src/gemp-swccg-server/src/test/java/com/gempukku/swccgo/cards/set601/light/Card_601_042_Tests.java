package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dash", "601_42");
                    put("bike", "8_83"); // Speeder Bike, no permanent pilot
                    put("artoo", "2_14"); // R2-D2
                    put("rogue2", "224_23"); // Zev In Rogue 2, a unique Rogue speeder
                    put("snowspeeder", "3_69"); // Snowspeeder, not unique
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett, an alien
                    put("storm", "1_194");
                    put("tempest", "8_170"); // Tempest 1, an AT-AT
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DashRendarStatsAreCorrect() {
        /**
         * Title: Dash Rendar
         * Side: Light
         * Type: Alien
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Uniqueness: UNIQUE
         * Icons: Alien, Pilot, Warrior, Reflections Ii, Legacy Block 4
         * Keywords: Gambler, Smuggler
         * Set: LEGACY
         * Lore: none
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("dash").getBlueprint();

        assertEquals("Dash Rendar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>(List.of(Persona.DASH)));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.ALIEN)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.ALIEN, Icon.PILOT, Icon.WARRIOR, Icon.REFLECTIONS_II, Icon.LEGACY_BLOCK_4)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.GAMBLER, Keyword.SMUGGLER)));
    }

    @Test
    public void DashRendarAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("dash"));
        assertEquals(1 + 3, scn.GetPower(scn.GetLSCard("bike")));
    }

    /** Light Side battle destinies to draw and whether Dark Side is limited to one. */
    private String Destinies(boolean piloting, boolean artoo, String opponent) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        if (piloting) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("bike"));
            scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("dash"));
        } else scn.MoveCardsToLocation(site, scn.GetLSCard("dash"));
        if (artoo) scn.MoveCardsToLocation(site, scn.GetLSCard("artoo"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(opponent));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn.GetLSBattleDestinyCount() + (scn.GetDSBattleDestinyLimit() == 1 ? " limited" : " free");
    }

    @Test
    public void DashRendarWhilePilotingAloneDrawsOneBattleDestinyAndLimitsOpponentToOne() {
        //test1: alone; test2: not alone; test3: not piloting
        assertEquals("1 limited", Destinies(true, false, "boba")); //test1
        assertEquals("0 free", Destinies(true, true, "boba")); //test2
        assertEquals("0 free", Destinies(false, false, "boba")); //test3
    }

    @Test
    public void DashRendarWhilePilotingAtSameLocationAsOpponentsImperialOrWalkerDrawsAndLimitsThoughNotAlone() {
        //test1: an Imperial or an AT-AT; test2: not piloting
        assertEquals("1 limited", Destinies(true, true, "storm")); //test1
        assertEquals("1 limited", Destinies(true, true, "tempest"));
        assertEquals("0 free", Destinies(false, true, "storm")); //test2
    }

    @Test
    public void DashRendarIsMatchingPilotForUniqueRogueSpeeders() {
        var scn = GetScenario();
        assertTrue(scn.IsMatchingPilot(scn.GetLSCard("rogue2"), scn.GetLSCard("dash")));
        assertFalse(scn.IsMatchingPilot(scn.GetLSCard("snowspeeder"), scn.GetLSCard("dash")));
        assertFalse(scn.IsMatchingPilot(scn.GetLSCard("xwing"), scn.GetLSCard("dash")));
    }
}
