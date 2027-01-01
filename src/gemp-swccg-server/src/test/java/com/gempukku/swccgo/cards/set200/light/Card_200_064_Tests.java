package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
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

public class Card_200_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("overseer", "200_64");
                    put("harc", "7_20");
                    put("biggs", "1_3");
                    put("bespin", "5_76");
                    put("corridor", "5_82");
                    put("dagobah", "4_84");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("fighter", "1_303");
                    put("dsLower", "5_173");
                }},
                20,
                20,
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
    public void OverseerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("overseer").getBlueprint();

        assertEquals("Overseer", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Z_95_HEADHUNTER);
        }});
    }

    @Test
    public void OverseerOnlyHarcMayPilot() {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        var harc = scn.GetLSCard("harc");
        var biggs = scn.GetLSCard("biggs");
        var yavin = scn.GetLSCard("yavin");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, overseer);
        scn.MoveCardsToLSHand(harc, biggs);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(biggs);
        assertTrue(scn.LSHasCardChoiceNotAvailable(overseer));
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(harc);
        scn.LSChooseCard(overseer);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(overseer, harc));
    }

    @Test
    public void OverseerAddsOneDestinyToTotalPowerDuringBattle() {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        var harc = scn.GetLSCard("harc");
        var yavin = scn.GetLSCard("yavin");
        var fighter = scn.GetDSCard("fighter");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, overseer, fighter);
        scn.BoardAsPilot(overseer, harc);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        int power = scn.GetLSTotalPower();
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertEquals(power + 5 - scn.GetPower(fighter), scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void OverseerImmuneToAttritionLessThanFourOrSixAtBespin() {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        var harc = scn.GetLSCard("harc");
        var bespin = scn.GetLSCard("bespin");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(yavin, overseer);
        scn.BoardAsPilot(overseer, harc);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(4, modifiers.getImmunityToAttritionLessThan(scn.gameState(), overseer), scn.epsilon);
        scn.MoveCardsToLocation(bespin, overseer);
        assertEquals(6, modifiers.getImmunityToAttritionLessThan(scn.gameState(), overseer), scn.epsilon);
    }

    private VirtualTableScenario DeploysToCloudCity(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("overseer"));
        scn.BoardAsPilot(scn.GetLSCard("overseer"), scn.GetLSCard("harc"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("corridor"), scn.GetLSCard("dagobah"));
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassResponses("Use");
        scn.DSPass();
        return scn;
    }

    @Test
    public void OverseerDeploysRelatedLocationWhenDarkJediDeploysToRelatedSite() {
        //test1: Vader; test2: Stormtrooper
        var scn = DeploysToCloudCity("vader");
        var overseer = scn.GetLSCard("overseer");
        scn.LSUseCardAction(overseer);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn = DeploysToCloudCity("trooper");
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("overseer"))); //test2
    }
}
