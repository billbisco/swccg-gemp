package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cyborg Construct */
public class Card_211_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_54");
                    put("lobot", "5_6");
                    put("interface", "5_40");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("db", "1_129");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CyborgConstructVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cyborg Construct", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void CyborgConstructVDeploysOnAlienOfAbilityLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lobot"), scn.GetLSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        if (scn.LSDecisionAvailable("Choose where"))
            assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("trooper"), scn.GetLSCard("luke")));
        if (scn.LSDecisionAvailable("Choose where"))
            scn.LSChooseCard(scn.GetLSCard("lobot"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("lobot"), scn.GetLSCard("card")));
    }

    @Test
    public void CyborgConstructVAtScompLinkUsesOneForceToTakeComputerInterfaceIntoHandOncePerTurn() {
        //test1: no Scomp link at the starting site; test2: one at Docking Bay 94; test3: once per turn
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("interface"), scn.GetLSCard("luke"));
        scn.MoveLocationToTable(scn.GetLSCard("db"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("lobot"));
        scn.AttachCardsTo(scn.GetLSCard("lobot"), scn.GetLSCard("card"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Upload")); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("db"), scn.GetLSCard("lobot"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("interface"), scn.GetLSCard("luke"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Upload");
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose card"))
            scn.LSChooseCard(scn.GetLSCard("interface"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("interface")); //test2
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Upload")); //test3
    }

    @Test
    public void CyborgConstructVComputerInterfaceIsUsedInterruptOnlyWhilePresentWithScompLink() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("db"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("lobot"));
        scn.AttachCardsTo(scn.GetLSCard("lobot"), scn.GetLSCard("card"));
        assertFalse(!scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.USED_INTERRUPT, scn.GetLSCard("interface")).isEmpty());
        scn.MoveCardsToLocation(scn.GetLSCard("db"), scn.GetLSCard("lobot"));
        assertTrue(!scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.USED_INTERRUPT, scn.GetLSCard("interface")).isEmpty());
    }

    @Test
    public void CyborgConstructVOnLobotDeploysTrooperHereFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lobot"));
        scn.AttachCardsTo(scn.GetLSCard("lobot"), scn.GetLSCard("card"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("trooper"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "trooper");
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose card"))
            scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "trooper"));
    }
}
