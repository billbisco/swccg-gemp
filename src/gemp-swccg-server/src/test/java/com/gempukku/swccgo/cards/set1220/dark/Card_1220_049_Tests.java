package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("alien", "6_20");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("circle", "1_271");
                    put("anger", "1110_13");
                    put("fury", "11_86");
                    put("focused", "5_141");
                    put("jedi", "13_64");
                    put("epicvb", "1261_39");
                    put("epic", "5_129");
                    put("path", "1220_49");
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
    public void TheQuickAndEasyPathStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("path").getBlueprint();

        assertEquals("The Quick And Easy Path", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void TheQuickAndEasyPathDeploysOnTable() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");

        scn.StartGame();
        scn.MoveCardsToDSHand(path);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(path));
        scn.DSPlayCard(path);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, path);
    }

    @Test
    public void TheQuickAndEasyPathCancelsSithFury() {
        for (boolean withPath : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            var fury = scn.GetDSCard("fury");
            scn.StartGame();
            if (withPath) {
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("path"));
            }
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obi"), scn.GetLSCard("alien"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.MoveCardsToDSHand(fury);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSPlayCard(fury);
            scn.PassAllResponses();
            assertEquals(!withPath, scn.GetLSLostPile().contains(scn.GetLSCard("alien")));
        }
    }

    private VirtualTableScenario duel(String interrupt, String... onTable) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        for (String key : onTable) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard(key));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard(interrupt));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DSPlayCard(scn.GetDSCard(interrupt));
        return scn;
    }

    @Test
    public void TheQuickAndEasyPathCancelsYourNonEpicDuel() {
        var scn = duel("circle", "path");
        chooseObiWanAndVader(scn);
        scn.PassAllResponsesUntil("");
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
        // without the Effect Obi-Wan (power 5) loses to Vader (power 6)
        var control = duel("circle");
        chooseObiWanAndVader(control);
        control.PassAllResponsesUntil("");
        assertInZone(Zone.OUT_OF_PLAY, control.GetLSCard("obi"));
    }

    private static void chooseObiWanAndVader(VirtualTableScenario scn) {
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
    }

    /** Vader's Anger starts an epic duel; true if Force lost during it is protected, asked at the first duel destiny. */
    private boolean forceLossInEpicDuelIsProtected(String... onTable) {
        var scn = duel("anger", onTable);
        chooseObiWanAndVader(scn);
        for (int i = 0; i < 20 && scn.gameState().getDuelState() == null; i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        boolean result = scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(),
                ModifierFlag.FORCE_RETRIEVED_OR_LOST_DURING_DUEL_MAY_NOT_BE_REDUCED_OR_CANCELED);
        scn.PassAllResponsesUntil("");
        // the epic duel is not canceled
        assertTrue(scn.GetLSCard("obi").getZone() == Zone.OUT_OF_PLAY || scn.GetDSCard("vader").getZone() == Zone.OUT_OF_PLAY
                || scn.AwaitingLSControlPhaseActions());
        return result;
    }

    @Test
    public void TheQuickAndEasyPathProtectsDuelForceLossOnlyWithTheVirtualBlock6EpicDuel() {
        assertTrue(forceLossInEpicDuelIsProtected("path", "epicvb"));
        assertFalse(forceLossInEpicDuelIsProtected("path", "epic"));
        assertFalse(forceLossInEpicDuelIsProtected("path"));
    }

    @Test
    public void TheQuickAndEasyPathTakesADuelInterruptWithoutEpisodeIIntoHandForOneForceOncePerTurn() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");
        var focused = scn.GetDSCard("focused");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(path);
        scn.MoveCardsToBottomOfDSReserveDeck(focused, scn.GetDSCard("fury"), scn.GetDSCard("jedi"), scn.GetDSCard("epic"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(2);
        scn.DSUseCardAction(path);
        scn.PassAllResponsesUntil("Choose card");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("jedi")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("epic")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("saber")));
        scn.DSChooseCard(focused);
        scn.PassAllResponses();
        assertInHand(focused);
        assertEquals(1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(path));
    }
}
