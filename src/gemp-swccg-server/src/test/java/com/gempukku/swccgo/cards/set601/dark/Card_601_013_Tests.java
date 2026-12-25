package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Jango Fett, The Assassin */
public class Card_601_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "601_13"); // Jango Fett, The Assassin
                    put("slave", "201_40"); // Slave I, Symbol Of Fear
                    put("boba", "5_91"); // Boba Fett
                    put("missile", "1115_60"); // SD-17 Homing Missile
                    put("zuckuss", "4_107"); // Zuckuss
                    put("tatooine", "1_289"); // Tatooine
                    put("trooper", "1_194"); // Stormtrooper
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
    public void JangoFettTheAssassinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jango Fett, The Assassin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.ASSASSIN);
        }});
        assertTrue(card.hasPersona(Persona.JANGO_FETT));
    }

    @Test
    public void JangoFettTheAssassinAddsThreeToPowerAndTwoFettsMakeSlaveIImmuneToAttritionLessThanNine() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, slave);
        scn.BoardAsPilot(slave, card);
        assertEquals(3 + 3, scn.GetPower(slave));
        assertEquals(5, Immunity(scn, slave), scn.epsilon);
        scn.BoardAsPilot(slave, boba);
        assertEquals(9, Immunity(scn, slave), scn.epsilon);
    }

    @Test
    public void JangoFettTheAssassinSecondPilotWhoIsNotFettDoesNotRaiseImmunity() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var slave = scn.GetDSCard("slave");
        var zuckuss = scn.GetDSCard("zuckuss");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, slave);
        scn.BoardAsPilot(slave, card, zuckuss);
        assertEquals(5, Immunity(scn, slave), scn.epsilon);
    }

    @Test
    public void JangoFettTheAssassinAddsOneBattleDestiny() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1 + 1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void JangoFettTheAssassinHomingMissileDeploysOnHim() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var missile = scn.GetDSCard("missile");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper);
        scn.MoveCardsToDSHand(missile);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(missile);
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper));
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(card, missile));
    }

    @Test
    public void JangoFettTheAssassinFiresHomingMissileForFreeAndMayPlaceItInLostPile() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var missile = scn.GetDSCard("missile");

        FireMissile(scn);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(missile));
        assertTrue(scn.GetLSLostPile().contains(luke));
    }

    @Test
    public void JangoFettTheAssassinMayPlaceFiredHomingMissileInUsedPile() {
        var scn = GetScenario();
        var missile = scn.GetDSCard("missile");

        FireMissile(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(missile));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl starship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), starship);
    }

    private void FireMissile(VirtualTableScenario scn) {
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var missile = scn.GetDSCard("missile");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, luke);
        scn.AttachCardsTo(card, missile);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(missile, "Fire");
        scn.DSChooseCard(luke);
    }
}
