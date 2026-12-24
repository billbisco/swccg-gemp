package com.gempukku.swccgo.cards.set1111.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("artoo", "6_3");
                    put("hero", "5_33");
                    put("speak", "1108_8");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("dooku", "200_76");
                    put("lightning", "9_136");
                    put("landing2", "1111_21");
                    put("feeling", "1105_28");
                    put("epic", "5_129");
                    put("duel", "5_141");
                    put("landing", "1111_21");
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
    public void ForcedLandingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("landing").getBlueprint();

        assertEquals("Forced Landing", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ForcedLandingDeploysOnTableAndRestrictsReserveDeckSearchesToDeployPhase() {
        var scn = GetScenario();
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        scn.MoveCardsToDSHand(landing);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(landing));
        scn.DSDeployCard(landing);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, landing);
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.gameState(), ModifierFlag.MAY_ONLY_TAKE_OR_DEPLOY_FROM_RESERVE_DURING_DEPLOY_PHASE));
    }

    @Test
    public void ForcedLandingMovesASearchFromYourControlPhaseToYourDeployPhase() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(artoo));

        scn = GetScenario();
        artoo = scn.GetLSCard("artoo");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(artoo));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(artoo));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(artoo));
    }

    @Test
    public void ForcedLandingLimitsBothPlayersAndSearchesWithoutAPhaseToTheirDeployPhase() {
        var scn = GetScenario();
        var speak = scn.GetLSCard("speak");
        var feeling = scn.GetDSCard("feeling");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"), feeling);
        scn.MoveCardsToLSSideOfTable(speak);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        assertFalse(scn.DSCardActionAvailable(feeling, "Take a duel card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(feeling, "Take a duel card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(speak));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(speak));
    }

    @Test
    public void ForcedLandingDoesNotStopAResponseOutsideTheDeployPhase() {
        var scn = GetScenario();
        var dooku = scn.GetDSCard("dooku");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
        scn.MoveCardsToLocation(site, dooku, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 6 && !(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(dooku)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(dooku));
    }
}
