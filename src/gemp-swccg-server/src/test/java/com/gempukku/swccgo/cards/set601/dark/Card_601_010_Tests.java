package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("haven", "601_10");
                    put("nalHutta", "6_168");
                    put("alien", "6_126");
                    put("stormtrooper", "1_194");
                    put("slave", "201_40");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("fearless", "112_15");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                VirtualTableScenario.Open
        );
    }

    @Test
    public void JabbasHavenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("haven").getBlueprint();

        assertEquals("Jabba's Haven", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JabbasHavenDeploysNalHuttaFromReserveDeck() {
        var scn = GetScenario();
        var haven = scn.GetDSCard("haven");
        var nalHutta = scn.GetDSCard("nalHutta");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(haven);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(nalHutta);
        scn.DSUseCardAction(haven, "Deploy Nal Hutta");
        scn.PassAllResponses();
        scn.DSChooseCard(nalHutta);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, nalHutta.getZone());
    }

    @Test
    public void JabbasHavenRetrievesAnAlienOrIndependentStarshipIntoHandOncePerGame() {
        var scn = GetScenario();
        var haven = scn.GetDSCard("haven");
        var alien = scn.GetDSCard("alien");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var slave = scn.GetDSCard("slave");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(haven);
        scn.MoveCardsToTopOfDSLostPile(alien, stormtrooper, slave);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(haven, "Retrieve card into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(slave);
        scn.PassAllResponses();
        assertInHand(slave);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(haven, "Retrieve"));
    }

    @Test
    public void JabbasHavenNeedsFearlessAndInventiveToMoveBattleDestinyModifiersToTheTotal() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var haven = scn.GetDSCard("haven");
        var vader = scn.GetDSCard("vader");
        var fearless = scn.GetDSCard("fearless");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(haven, fearless);
        scn.MoveCardsToLocation(dsSite, vader, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertFalse(scn.DSCardActionAvailable(haven, "Change your battle destiny modifiers"));
    }

    @Test
    public void JabbasHavenMovesBattleDestinyModifiersToTheTotalForOneForceWithFearlessAndInventive() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var haven = scn.GetDSCard("haven");
        var vader = scn.GetDSCard("vader");
        var fearless = scn.GetDSCard("fearless");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(haven, fearless);
        scn.gameState().flipCard(scn.game(), fearless, true);
        scn.MoveCardsToLocation(dsSite, vader, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DSUseCardAction(haven, "Change your battle destiny modifiers");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.BATTLE_DESTINY_MODIFIERS_AFFECT_TOTAL_BATTLE_DESTINY_INSTEAD, scn.DS));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(haven, "Change your battle destiny modifiers"));
    }
}
