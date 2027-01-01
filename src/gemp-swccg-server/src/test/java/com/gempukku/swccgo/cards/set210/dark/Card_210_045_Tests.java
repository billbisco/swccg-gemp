package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "15_14"); // Solo
                    put("threepio", "1_6"); // CZ-3 (Seezee-Three), a droid
                }},
                new HashMap<>() {{
                    put("silence", "210_45"); // Silence Is Golden (V)
                    put("workshop", "6_163"); // Jabba's Palace: Droid Workshop
                    put("incinerator", "5_170"); // Cloud City: Incinerator
                    put("wuher", "1_198"); // Wuher
                    put("servitude", "106_14"); // Forced Servitude
                    put("droid", "1_163"); // 5D6-RA-7 (Fivedesix), a droid
                    put("droid2", "1_163"); // 5D6-RA-7 (Fivedesix), a droid
                    put("presence", "14_84"); // OWO-1 With Backup, a droid with [Presence]
                    put("vader", "1_168"); // Darth Vader
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SilenceIsGoldenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("silence").getBlueprint();
        assertEquals("Silence Is Golden", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle("Alter"));
        assertTrue(card.isImmuneToCardTitle("Levitation"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SilenceIsGoldenAddsOneToDestinyOfYourDroidsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("droid"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("threepio"));
        assertEquals(2, scn.GetDestiny(scn.GetDSCard("droid")));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("silence"));
        assertEquals(3, scn.GetDestiny(scn.GetDSCard("droid")));
        assertEquals(1, scn.GetDestiny(scn.GetDSCard("vader")));
        assertEquals(3, scn.GetDestiny(scn.GetLSCard("threepio")));
    }

    /** May the pending Dark Side choice from a card pile be made with this card? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void SilenceIsGoldenDeploysOneOfThreeCardsFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        //test1: only Droid Workshop, Incinerator or Wuher
        //test2: once per turn
        //test3: again next turn
        var silence = scn.GetDSCard("silence");
        var wuher = scn.GetDSCard("wuher");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(silence);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToBottomOfDSReserveDeck(wuher, scn.GetDSCard("workshop"), scn.GetDSCard("incinerator"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(silence, "Deploy card from Reserve Deck");
        assertTrue(DSMayChoose(scn, wuher)); //test1
        assertTrue(DSMayChoose(scn, scn.GetDSCard("workshop"))); //test1
        assertTrue(DSMayChoose(scn, scn.GetDSCard("incinerator"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("vader"))); //test1
        scn.DSChooseCard(wuher);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), wuher);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(silence)); //test2
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("workshop"), scn.GetDSCard("incinerator"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(silence)); //test3
    }

    /** Vader battles Solo and draws this card for battle destiny; stops when Dark Side may respond to it. */
    private VirtualTableScenario DrawForBattleDestiny(String drawn) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("silence"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("solo"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(drawn));
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.DSChooseYes();
        PassToDestinyDrawn(scn);
        return scn;
    }

    private void PassToDestinyDrawn(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("Just drew") && !scn.DSDecisionAvailable("DESTINY_DRAWN"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void SilenceIsGoldenTakesDrawnDroidWithoutPresenceIntoHand() {
        var scn = DrawForBattleDestiny("droid");
        scn.DSUseCardAction(scn.GetDSCard("silence"), "Take destiny card into hand");
        for (int i = 0; i < 12 && scn.GetDSTotalDestiny() == 0; ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(3 + 1, scn.GetDSTotalDestiny()); // Vader adds 1
        assertInHand(scn.GetDSCard("droid"));
    }

    @Test
    public void SilenceIsGoldenLeavesDrawnDroidWhenDeclined() {
        var scn = DrawForBattleDestiny("droid");
        scn.DSPass();
        scn.PassAllResponses();
        assertFalse(scn.gameState().getHand(scn.DS).contains(scn.GetDSCard("droid")));
    }

    @Test
    public void SilenceIsGoldenDoesNotTakeDroidWithPresenceOrOtherCard() {
        assertFalse(DrawForBattleDestiny("presence").DSActionAvailable("Take destiny card into hand"));
        assertFalse(DrawForBattleDestiny("wuher").DSActionAvailable("Take destiny card into hand"));
    }

    @Test
    public void SilenceIsGoldenTakesOnlyOneDrawnDroidPerTurn() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var silence = scn.GetDSCard("silence");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(silence);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("solo"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), rifle);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("droid2"), scn.GetDSCard("droid"));
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(scn.GetLSCard("solo"));
        PassToDestinyDrawn(scn);
        scn.DSUseCardAction(silence, "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("droid"));
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.DSChooseYes();
        PassToDestinyDrawn(scn);
        assertFalse(scn.DSCardActionAvailable(silence));
    }

    @Test
    public void SilenceIsGoldenCancelsForcedServitudeOnTable() {
        var scn = GetScenario();
        var servitude = scn.GetDSCard("servitude");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), servitude);
        scn.MoveCardsToDSHand(scn.GetDSCard("silence"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), servitude));
        scn.DSPlayCard(scn.GetDSCard("silence"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("silence"));
        assertInZone(Zone.LOST_PILE, servitude);
    }

    @Test
    public void SilenceIsGoldenCancelsForcedServitudeBeingDeployed() {
        var scn = GetScenario();
        var servitude = scn.GetDSCard("servitude");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("silence"));
        scn.MoveCardsToDSHand(servitude);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(servitude);
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, servitude);
    }
}
