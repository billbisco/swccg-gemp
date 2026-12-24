package com.gempukku.swccgo.cards.set6.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("monk", "6_8");
                    put("monk2", "6_8");
                    put("hut", "1_134");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("blaster", "1_152");
                    put("comlink", "1_35");
                    put("speeder", "7_156");
                    put("yavin", "1_147");
                }},
                new HashMap<>() {{
                    put("palace", "6_171");
                    put("chamber", "6_162");
                    put("heart", "112_20");
                    put("greedo", "2_89");
                    put("dungeon", "6_164");
                    put("vader", "1_168");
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
    public void BomarrMonkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("monk").getBlueprint();

        assertEquals("B'omarr Monk", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BomarrMonkEqualizesForceIconsForWhicheverSideHasFewer() {
        var scn = GetScenario();
        var monk = scn.GetLSCard("monk");
        var hut = scn.GetLSCard("hut");
        var heart = scn.GetDSCard("heart");
        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveLocationToTable(heart);
        assertEquals(0, scn.GetIconCount(hut, Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(heart, Icon.LIGHT_FORCE));

        scn.MoveCardsToLocation(hut, monk);
        assertEquals(2, scn.GetIconCount(hut, Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(hut, Icon.LIGHT_FORCE));
        //only the site the monk is at
        assertEquals(1, scn.GetIconCount(heart, Icon.LIGHT_FORCE));

        scn.MoveCardsToLocation(heart, monk);
        assertEquals(2, scn.GetIconCount(heart, Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(heart, Icon.LIGHT_FORCE));
        assertEquals(0, scn.GetIconCount(hut, Icon.DARK_FORCE));
    }

    /** Whether Dark Side may use the deploy text of its own Tatooine: Jabba's Palace with the given card there. */
    private boolean darkMayUseJabbasPalaceText(String characterThere, String characterElsewhere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("palace"));
        //keeps Light Side from controlling, which would cancel the same text
        scn.MoveCardsToLocation(scn.GetDSCard("palace"), scn.GetDSFiller(1));
        if (characterThere != null)
            scn.MoveCardsToLocation(scn.GetDSCard("palace"), scn.GetLSCard(characterThere));
        if (characterElsewhere != null)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(characterElsewhere));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.DSCardActionAvailable(scn.GetDSCard("palace"));
    }

    @Test
    public void BomarrMonkCancelsOpponentsJabbasPalaceGameTextWherePresent() {
        assertTrue(darkMayUseJabbasPalaceText(null, null));
        assertTrue(darkMayUseJabbasPalaceText("rebel", null));
        assertTrue(darkMayUseJabbasPalaceText(null, "monk"));
        assertFalse(darkMayUseJabbasPalaceText("monk", null));
    }

    @Test
    public void BomarrMonkDoesNotCancelGameTextOfOtherSitesInsideThePalace() {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("monk"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(chamber));
    }

    @Test
    public void BomarrMonkMayNotDeployOrMoveAboardVehicles() {
        var scn = GetScenario();
        var monk = scn.GetLSCard("monk");
        var monkOnTable = scn.GetLSCard("monk2");
        var rebel = scn.GetLSCard("rebel");
        var speeder = scn.GetLSCard("speeder");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(monk, rebel);
        scn.StartGame();
        scn.MoveCardsToLocation(site, speeder, monkOnTable, scn.GetLSFiller(1));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        assertTrue(scn.LSHasCardChoiceAvailable(speeder));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(monk);
        assertTrue(scn.LSHasCardChoiceAvailable(site));
        assertFalse(scn.LSHasCardChoiceAvailable(speeder));
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        scn.SkipToPhase(Phase.MOVE);
        com.gempukku.swccgo.framework.ZzD.d(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSFiller(1), "Embark"));
        assertFalse(scn.LSCardActionAvailable(monkOnTable, "Embark"));
    }

    @Test
    public void BomarrMonkMayNotUseWeaponsOrDevices() {
        var scn = GetScenario();
        var monk = scn.GetLSCard("monk");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("blaster"), scn.GetLSCard("comlink"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, monk, luke);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("blaster"));
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(monk));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("comlink"));
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(monk));
    }

    @Test
    public void BomarrMonkParticipatesInBattleInitiatedByOpponent() {
        var scn = GetScenario();
        var monk = scn.GetLSCard("monk");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, monk, scn.GetDSCard("greedo"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(site));
        scn.DSInitiateBattle(site);
        assertTrue(scn.IsParticipatingInBattle(monk));
    }

    @Test
    public void BomarrMonkDoesNotParticipateInBattleYouInitiate() {
        var scn = GetScenario();
        var monk = scn.GetLSCard("monk");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, monk, scn.GetDSCard("greedo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(site));

        scn.SkipToDSTurn();
        scn.MoveCardsToLocation(site, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.IsParticipatingInBattle(luke));
        assertFalse(scn.IsParticipatingInBattle(monk));
    }

    @Test
    public void BomarrMonkIsLostIfNotOnTatooine() {
        var scn = GetScenario();
        var monk = scn.GetLSCard("monk");
        var monk2 = scn.GetLSCard("monk2");
        scn.MoveCardsToLSHand(monk, monk2);
        scn.StartGame();
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(monk, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), monk);
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(monk2, scn.GetLSStartingLocation());
        assertInZone(Zone.TOP_OF_LOST_PILE, monk2);
        assertAtLocation(scn.GetDSStartingLocation(), monk);
    }
}
