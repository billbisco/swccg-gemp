package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Anakin Skywalker, Padawan Learner */
public class Card_200_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("angel", "202_7"); // Azure Angel
                    put("saber", "3_71"); // Anakin's Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Anakin Skywalker, Padawan Learner", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
        assertTrue(card.hasPersona(Persona.ANAKIN));
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerDeploysForTwoLessAboardAzureAngelAndAddsPowerAndManeuver() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var angel = scn.GetLSCard("angel");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, angel);
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(angel);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(angel, card));
        assertEquals(force - (5 - 2), scn.GetLSForcePileCount());
        assertEquals(3 + 3, scn.GetPower(angel));
        assertEquals(angel.getBlueprint().getManeuver() + 2, scn.GetManeuver(angel), scn.epsilon);
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerPlayersInitiateBattlesHereForFree() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, vader);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(dsSite, "for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerLightSideInitiatesBattleHereForFree() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(dsSite, "for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerAddsOneToYourBattleDestinyDraws() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, tarkin, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetLSTotalDestiny());
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void AnakinSkywalkerPadawanLearnerAddsOneToEachOfHisWeaponDestinyDraws() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, vader);
        scn.AttachCardsTo(card, saber);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(saber, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(vader.isHit()); // (2 + 1) + (3 + 1) exceeds 6
    }
}
