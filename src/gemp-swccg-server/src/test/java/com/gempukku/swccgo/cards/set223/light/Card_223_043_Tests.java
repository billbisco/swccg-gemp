package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_223_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("porg", "223_43");
                    put("cliffs", "211_47");
                    put("hut", "211_44");
                    put("luke", "1_19");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                    put("farm", "1_12");
                    put("tibrin", "6_87");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("victory", "2_155");
                    put("vader", "1_168");
                    put("dantooine", "1_282");
                    put("wampa", "3_82");
                }},
                10,
                10,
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
    public void PorgStatsAndKeywordsAreCorrect() {
        /**
         * Title: Porg
         * Side: Light
         * Type: Creature
         * Subtype: Sea-Dwelling
         * Uniqueness: Restricted (•••)
         * Destiny: 5
         * Deploy: 2
         * Power: 1
         * Forfeit: 0
         * Icons: Episode VII Selective
         * Lore: Blank.
         * Game Text: Habitat: Ahch-To sites, either player’s starship card (uses no capacity). Does not attack.
         *              Starship porg is aboard or characters present with porg are power and defense value -1 (+2 if
         *              yours). Adds one [Light Side] icon here.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("porg").getBlueprint();

        assertEquals("Porg", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CREATURE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.CREATURE);
            add(Icon.VIRTUAL_SET_23);
            add(Icon.SELECTIVE_CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PorgDeploysToAhchToSiteAndEitherPlayersStarship() {
        var scn = GetScenario();

        var porg = scn.GetLSCard("porg");
        var cliffs = scn.GetLSCard("cliffs");
        var corvette = scn.GetLSCard("corvette");
        var tibrin = scn.GetLSCard("tibrin");
        var luke = scn.GetLSCard("luke");
        var victory = scn.GetDSCard("victory");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(cliffs);
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, corvette, victory);
        scn.MoveCardsToLSHand(porg);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(porg);
        assertTrue(scn.LSHasCardChoicesAvailable(cliffs, corvette, victory));
        assertFalse(scn.LSHasCardChoiceAvailable(marketplace));
        scn.LSChooseCard(victory);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(victory, porg));
    }

    @Test
    public void PorgAddsLightSideIconAndChangesPowerAndDefenseOfCharactersPresent() {
        var scn = GetScenario();

        var porg = scn.GetLSCard("porg");
        var cliffs = scn.GetLSCard("cliffs");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveLocationToTable(cliffs);
        scn.MoveCardsToLocation(cliffs, luke, trooper);
        int lukeDefense = scn.GetDefense(luke);
        int trooperDefense = scn.GetDefense(trooper);
        int icons = scn.GetIconCount(cliffs, Icon.LIGHT_FORCE);
        scn.MoveCardsToLocation(cliffs, porg);
        assertEquals(5, scn.GetPower(luke));
        assertEquals(lukeDefense + 2, scn.GetDefense(luke));
        assertEquals(0, scn.GetPower(trooper));
        assertEquals(trooperDefense - 1, scn.GetDefense(trooper));
        assertEquals(icons + 1, scn.GetIconCount(cliffs, Icon.LIGHT_FORCE));
    }

    @Test
    public void PorgChangesPowerAndDefenseOfStarshipAboard() {
        var scn = GetScenario();

        var porg = scn.GetLSCard("porg");
        var corvette = scn.GetLSCard("corvette");
        var tibrin = scn.GetLSCard("tibrin");
        var xwing = scn.GetLSCard("xwing");
        var victory = scn.GetDSCard("victory");

        scn.StartGame();

        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, corvette, victory, xwing);
        int corvetteDefense = scn.GetDefense(corvette);
        int victoryDefense = scn.GetDefense(victory);
        int xwingPower = scn.GetPower(xwing);
        scn.AttachCardsTo(corvette, porg);
        assertEquals(7, scn.GetPower(corvette));
        assertEquals(corvetteDefense + 2, scn.GetDefense(corvette));
        assertEquals(xwingPower, scn.GetPower(xwing));
        scn.AttachCardsTo(victory, porg);
        assertEquals(5, scn.GetPower(corvette));
        assertEquals(5, scn.GetPower(victory));
        assertEquals(victoryDefense - 1, scn.GetDefense(victory));
    }

    @Test
    public void PorgDoesNotAttack() {
        var scn = GetScenario();

        var porg = scn.GetLSCard("porg");
        var cliffs = scn.GetLSCard("cliffs");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveLocationToTable(cliffs);
        scn.MoveCardsToLocation(cliffs, porg, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PassBattleActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertAtLocation(cliffs, trooper, porg);
    }
}
