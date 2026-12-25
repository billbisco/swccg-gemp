package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("withyou", "1109_10");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("mines", "1210_49");
                    put("visage", "4_135");
                    put("empire", "1_215");
                    put("presence", "1_227");
                    put("decree", "5_120");
                    put("trooper", "1_194");
                    put("crossfire", "1230_26");
                    put("atst", "8_171");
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
    public void CrossfireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crossfire").getBlueprint();
        assertEquals("Crossfire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CrossfireMakesAtStsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var crossfire = scn.GetDSCard("crossfire");
        var atst = scn.GetDSCard("atst");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(crossfire);
        scn.MoveCardsToLocation(site, atst);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), atst), scn.epsilon);
    }

    @Test
    public void CrossfireTakesAnEffectThatDeploysOnALocationExceptExpandTheEmpireForThreeForceOncePerGame() {
        var scn = GetScenario();
        var crossfire = scn.GetDSCard("crossfire");
        var presence = scn.GetDSCard("presence");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(crossfire);
        scn.MoveCardsToBottomOfDSReserveDeck(presence, scn.GetDSCard("empire"), scn.GetDSCard("decree"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.DrainDSForcePileTo(6);
        scn.DSUseCardAction(crossfire, "Take Effect into hand");
        scn.PassAllResponsesUntil("Choose card");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("empire")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("decree")));
        scn.DSChooseCard(presence);
        scn.PassAllResponses();
        assertInHand(presence);
        assertEquals(3, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(crossfire));
    }

    /** A lone Stormtrooper (ability 1) battles Luke; Crossfire may have been placed out of play in the weapons segment. */
    private VirtualTableScenario battleWithALoneStormtrooper(boolean useCrossfire) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crossfire"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(4);
        if (useCrossfire) {
            scn.DSUseCardAction(scn.GetDSCard("crossfire"), "Place out of play");
            scn.PassAllResponses();
            assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("crossfire"));
        }
        scn.SkipToDamageSegment(true);
        return scn;
    }

    @Test
    public void CrossfireOutOfPlayDrawsOneBattleDestinyIfUnableToOtherwise() {
        assertEquals(4, battleWithALoneStormtrooper(true).GetDSTotalDestiny());
        assertEquals(0, battleWithALoneStormtrooper(false).GetDSTotalDestiny());
    }
    @Test
    public void CrossfireYourNextBattleDestinyMayNotBeCanceled() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var withyou = scn.GetLSCard("withyou");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crossfire"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), withyou);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("crossfire"), "Place out of play");
        scn.PassAllResponses();
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("battle destiny?"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSChooseYes();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("battle destiny?"); i++) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(withyou));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void CrossfireTakesEffectsThatDeployOnASystemOrASite() {
        //test1: deploys on Kessel; test2: deploys on Executor: Holotheatre or Death Star: Conference Room
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crossfire"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("mines"), scn.GetDSCard("visage"), scn.GetDSCard("decree"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(scn.GetDSCard("crossfire"), "Take Effect into hand");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("mines"))); //test1
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("visage"))); //test2
        scn.DSChooseCard(scn.GetDSCard("mines"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("mines"));
    }
}
