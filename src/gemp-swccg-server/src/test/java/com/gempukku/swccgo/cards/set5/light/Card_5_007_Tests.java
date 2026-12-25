package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_5_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_7");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("speeder", "3_66");
                    put("marker", "3_61");
                    put("han", "1_11");
                    put("corridor", "5_82");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                    put("trooper2", "1_194");
                }},
                60, 60,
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
    public void PrincessLeiaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Princess Leia", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
            add(Keyword.SENATOR);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LEIA);
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void PrincessLeiaDeploysOnlyOnHothOrCloudCity() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var marker = scn.GetLSCard("marker");
        var lsite = scn.GetLSStartingLocation();
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.MoveLocationToTable(marker);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoicesAvailable(lsite, marker));
        assertFalse(scn.LSHasCardChoiceAvailable(dsite));
    }

    @Test
    public void PrincessLeiaAddsOneToPowerOfAnythingSheDrivesAndImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var marker = scn.GetLSCard("marker");
        var speeder = scn.GetLSCard("speeder");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(marker);
        scn.MoveCardsToLocation(marker, speeder);
        int power = scn.GetPower(speeder);
        scn.BoardAsPilot(speeder, card);
        assertEquals(4, scn.GetPower(speeder));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
    }

    @Test
    public void PrincessLeiaDeploysAsReactToSameSiteAsLukeInBattle() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, luke, trooper);
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsite);
        scn.LSUseCardAction(card);
        scn.LSChooseCard(lsite);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(card));
    }

    @Test
    public void PrincessLeiaMayNotDeployAsReactWithoutHanOrLuke() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, rebel, trooper);
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsite);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void PrincessLeiaMayNotDeployAsReactToLukeOffHothAndCloudCity() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, luke, trooper);
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsite);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void PrincessLeiaMovesAsReactToSameSiteAsHan() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var lsite = scn.GetLSStartingLocation();
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(lsite, han, trooper);
        scn.MoveCardsToLocation(corridor, card);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsite);
        scn.LSUseCardAction(card);
        scn.LSChooseCard(lsite);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(card));
    }
}
