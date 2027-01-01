package com.gempukku.swccgo.cards.set13.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_13_029o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "13_29o");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("top", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alien", "6_126");
                    put("alien2", "6_126");
                    put("mosEisley", "1_295");
                    put("imperial", "1_194");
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
    public void LeiaRebelPrincessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Leia, Rebel Princess", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void LeiaRebelPrincessCancelsForceDrainsAtRelatedSitesTwicePerGame() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var top = scn.GetLSCard("top");
        var mosEisley = scn.GetDSCard("mosEisley");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, leia);
        scn.MoveCardsToLocation(dsSite, imperial);
        scn.MoveCardsToTopOfLSLostPile(top);
        for (int drain = 1; drain <= 3; drain++) {
            if (drain == 1)
                scn.SkipToPhase(Phase.CONTROL);
            else
                scn.SkipToDSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfLSLostPile(top);
            scn.DSForceDrainAt(dsSite);
            if (drain == 3) {
                assertFalse(scn.LSCardActionAvailable(leia));
                break;
            }
            scn.LSUseCardAction(leia);
            scn.PassAllResponses();
            assertFalse(scn.IsActiveForceDrain());
            assertEquals(Zone.TOP_OF_RESERVE_DECK, top.getZone());
        }
    }

    @Test
    public void LeiaRebelPrincessNeedsACardInLostPileToCancelAForceDrain() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var mosEisley = scn.GetDSCard("mosEisley");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, leia);
        scn.MoveCardsToLocation(dsSite, imperial);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.GetLSLostPileCount());
        scn.DSForceDrainAt(dsSite);
        assertFalse(scn.LSCardActionAvailable(leia));
    }

    @Test
    public void LeiaRebelPrincessMayNotCancelAForceDrainAtAnUnrelatedSite() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var top = scn.GetLSCard("top");
        var imperial = scn.GetDSCard("imperial");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, leia);
        scn.MoveCardsToLocation(dsSite, imperial);
        scn.MoveCardsToTopOfLSLostPile(top);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        assertFalse(scn.LSCardActionAvailable(leia));
    }

    @Test
    public void LeiaRebelPrincessMakesOpponentsTotalAbilityZeroUnlessNonAlienPresent() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var alien = scn.GetDSCard("alien");
        var alien2 = scn.GetDSCard("alien2");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, alien, alien2);
        assertEquals(2, scn.GetDSAbilityAtLocation(dsSite));
        scn.MoveCardsToLocation(dsSite, leia);
        assertEquals(0, scn.GetDSAbilityAtLocation(dsSite));
        scn.MoveCardsToLocation(dsSite, imperial);
        assertEquals(3, scn.GetDSAbilityAtLocation(dsSite));
    }

    @Test
    public void LeiaRebelPrincessIsImmuneToAttritionLessThanFiveOnlyWithLukeHanOrJabba() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, leia, trooper);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
        scn.MoveCardsToLocation(dsSite, luke);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
    }
}
