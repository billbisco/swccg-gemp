package com.gempukku.swccgo.cards.set1220.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("defense", "7_94");
                    put("cloudCar", "5_88");
                    put("undercover", "1103_24");
                    put("spy", "1_20");
                    put("sabotage", "2_56");
                    put("armed", "5_32");
                    put("lukeSaber", "9_90");
                }},
                new HashMap<>() {{
                    put("landing", "1220_33");
                    put("back", "1_272");
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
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

    private VirtualTableScenario OnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
        return scn;
    }

    @Test
    public void ForcedLandingLimitsOpponentsReserveDeckInterruptToTheirDeployPhase() {
        var scn = OnTable();
        scn.MoveCardsToLSHand(scn.GetLSCard("defense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("defense")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("defense")));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cloudCar"));
        scn.LSPlayCard(scn.GetLSCard("defense"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("cloudCar"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("cloudCar"));
    }

    @Test
    public void ForcedLandingLimitsYouToo() {
        var scn = OnTable();
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("back"), "Take card into hand from Reserve Deck"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("back"), "Take card into hand from Reserve Deck"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("back"), "Take card into hand from Reserve Deck"));
    }

    @Test
    public void ForcedLandingMovesActionsOfAnotherPhaseToYourDeployPhase() {
        var scn = OnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spy"));
        scn.AttachCardsTo(scn.GetLSCard("spy"), scn.GetLSCard("undercover"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("undercover"), "Take Sabotage into hand"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("sabotage"));
        scn.LSUseCardAction(scn.GetLSCard("undercover"), "Take Sabotage into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("sabotage"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("sabotage"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("undercover"), "Take Sabotage into hand"));
    }

    @Test
    public void ForcedLandingDoesNotLimitResponses() {
        var scn = OnTable();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("armed"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("lukeSaber"));
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 4 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("armed"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("armed")));
    }
}
