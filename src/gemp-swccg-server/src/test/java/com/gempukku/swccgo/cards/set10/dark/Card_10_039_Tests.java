package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97");
                    put("hyper", "1_88");
                    put("closer", "4_47");
                    put("claw", "4_11");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                    put("xwing", "1_146");
                    put("landspeeder", "1_149");
                    put("bay", "1_129");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("ghhhk", "10_39");
                    put("closeCall", "4_138");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                }},
                15,
                15,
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
    public void GhhhkAndThoseRebelsWontEscapeUsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ghhhk").getBlueprint();

        assertEquals("Ghhhk & Those Rebels Won't Escape Us", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void GhhhkAndThoseRebelsWontEscapeUsUsedCancelsNabrunLeids() {
        var scn = GetScenario();
        var nabrun = scn.GetLSCard("nabrun");
        var trooper = scn.GetLSCard("trooper");
        var bay = scn.GetLSCard("bay");
        var ghhhk = scn.GetDSCard("ghhhk");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToDSHand(ghhhk);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(site);
        scn.LSChooseCard(bay);
        scn.LSChooseCard(trooper);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
        scn.PassForceUseResponses();

        scn.DSPlayCard(ghhhk);
        scn.PassAllResponses();

        assertTrue(scn.GetDSUsedPile().contains(ghhhk));
        assertTrue(scn.GetLSLostPile().contains(nabrun));
        assertAtLocation(site, trooper);
    }

    private void LoseBattle(VirtualTableScenario scn, PhysicalCardImpl... darkCards) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("ghhhk"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(site, darkCards);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void GhhhkAndThoseRebelsWontEscapeUsLostCancelsRemainingBattleDamageOnceNothingCanBeForfeited() {
        var scn = GetScenario();
        var ghhhk = scn.GetDSCard("ghhhk");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        //test1: not playable while a card can still be forfeited
        //test2: remaining battle damage canceled
        scn.StartGame();
        LoseBattle(scn, stormtrooper);
        assertTrue(scn.DSDecisionAvailable("Choose Force to lose or a card from battle to forfeit")); //test1
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSChooseCard(stormtrooper);
        scn.PassResponses("FORFEITED_TO_LOST_PILE_FROM_TABLE");
        scn.DSPlayCard(ghhhk);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(ghhhk)); //test2
        assertEquals(reserve, scn.GetDSReserveDeckCount());
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void GhhhkAndThoseRebelsWontEscapeUsLostCancelsHyperEscape() {
        var scn = GetScenario();
        var hyper = scn.GetLSCard("hyper");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetLSCard("dantooine");
        var ghhhk = scn.GetDSCard("ghhhk");
        var destroyer = scn.GetDSCard("destroyer");

        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(system, xwing, destroyer);
        scn.MoveCardsToLSHand(hyper);
        scn.MoveCardsToDSHand(ghhhk);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.DSPass();
        scn.LSPlayCard(hyper);
        scn.PassForceUseResponses();
        scn.DSPlayCard(ghhhk);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(ghhhk));
        assertAtLocation(system, xwing);
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void GhhhkAndThoseRebelsWontEscapeUsLostCancelsReact() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var landspeeder = scn.GetLSCard("landspeeder");
        var trooper = scn.GetLSCard("trooper");
        var bay = scn.GetLSCard("bay");
        var ghhhk = scn.GetDSCard("ghhhk");
        var vader = scn.GetDSCard("vader");

        //test1: the vehicle does not move
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(site, trooper, vader);
        scn.MoveCardsToLocation(bay, landspeeder);
        scn.BoardAsPilot(landspeeder, luke);
        scn.MoveCardsToDSHand(ghhhk);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSUseCardAction(landspeeder);
        scn.LSChooseCard(site);
        scn.DSPlayCard(ghhhk);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(ghhhk));
        assertAtLocation(bay, landspeeder); //test1
    }

    @Test
    public void GhhhkAndThoseRebelsWontEscapeUsLostCancelsLandingClawOnlyDuringYourMovePhase() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var ghhhk = scn.GetDSCard("ghhhk");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        scn.AttachCardsTo(xwing, claw);
        scn.MoveCardsToDSHand(ghhhk);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(ghhhk));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(ghhhk);
        scn.DSChooseCard(claw);
        scn.PassAllResponses();

        assertTrue(scn.GetLSLostPile().contains(claw));
        assertTrue(scn.GetDSLostPile().contains(ghhhk));
    }

    @Test
    public void GhhhkAndThoseRebelsWontEscapeUsLostCancelsCloser() {
        var scn = GetScenario();
        var closer = scn.GetLSCard("closer");
        var ghhhk = scn.GetDSCard("ghhhk");
        var closeCall = scn.GetDSCard("closeCall");

        scn.StartGame();
        scn.MoveCardsToLSHand(closer);
        scn.MoveCardsToDSHand(ghhhk, closeCall);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1));
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(closeCall);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(closer)); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(closer);
        scn.DSPlayCard(ghhhk);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(ghhhk));
        assertTrue(scn.GetLSLostPile().contains(closer));
    }
}
