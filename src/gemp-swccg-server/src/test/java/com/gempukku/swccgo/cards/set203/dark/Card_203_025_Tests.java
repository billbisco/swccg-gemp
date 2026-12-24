package com.gempukku.swccgo.cards.set203.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("leader", "1_29"); // Red Leader
                    put("wedge", "9_31"); // Wedge Antilles, Red Squadron Leader
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("nemet", "203_25"); // Commander Nemet (V)
                    put("avenger", "4_166"); // Avenger
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("aboard", "4_94"); // Comm Chief
                    put("hand", "1_194"); // Stormtrooper
                    put("alien", "5_91"); // Boba Fett
                    put("home", "8_157"); // Endor
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CommanderNemetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nemet").getBlueprint();
        assertEquals("Commander Nemet", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void CommanderNemetAddsTwoToPowerAndGivesImmunityOnlyToAvenger() {
        var scn = GetScenario();
        var nemet = scn.GetDSCard("nemet");
        var avenger = scn.GetDSCard("avenger");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), avenger, destroyer);
        var query = scn.game().getModifiersQuerying();
        scn.BoardAsPassenger(avenger, nemet);
        assertEquals(8, scn.GetPower(avenger));
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), avenger), scn.epsilon);
        scn.MoveCardsToDSHand(nemet);
        scn.BoardAsPilot(avenger, nemet);
        assertEquals(10, scn.GetPower(avenger));
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), avenger), scn.epsilon);
        scn.MoveCardsToDSHand(nemet);
        scn.BoardAsPilot(destroyer, nemet);
        assertEquals(10, scn.GetPower(destroyer));
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), destroyer), scn.epsilon);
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
    public void CommanderNemetDeploysImperialClassStarDestroyerFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        //test1: only an Imperial-class Star Destroyer
        //test2: for its deploy cost
        //test3: once per game
        var nemet = scn.GetDSCard("nemet");
        var destroyer = scn.GetDSCard("destroyer");
        var endor = scn.GetDSCard("home");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), nemet);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.MoveCardsToBottomOfDSReserveDeck(destroyer, scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(nemet, "Deploy card from Reserve Deck");
        assertTrue(DSMayChoose(scn, destroyer)); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("tie"))); //test1
        scn.DSChooseCard(destroyer);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(endor))
            scn.DSChooseCard(endor);
        scn.PassAllResponses();
        assertAtLocation(endor, destroyer);
        assertEquals(force - 8, scn.GetDSForcePileCount()); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(nemet)); //test3
    }

    private boolean IsDestinyJustDrawn(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("Just drew") || scn.DSDecisionAvailable("DESTINY_DRAWN");
    }

    /** Dark Side battles at Yavin 4 with Nemet piloting this starship; stops where it may respond to the first Light Side battle destiny just drawn. */
    private VirtualTableScenario DrawFirstBattleDestiny(String starship, boolean imperialInHand, boolean imperialAboard) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("falcon"), scn.GetDSCard(starship));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("leader"), scn.GetLSCard("wedge"));
        scn.BoardAsPilot(scn.GetDSCard(starship), scn.GetDSCard("nemet"));
        if (imperialAboard)
            scn.BoardAsPassenger(scn.GetDSCard(starship), scn.GetDSCard("aboard"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alien"));
        if (imperialInHand)
            scn.MoveCardsToDSHand(scn.GetDSCard("hand"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        for (int i = 0; i < 30 && !IsDestinyJustDrawn(scn); ++i) {
            if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseYes();
            else if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(IsDestinyJustDrawn(scn));
        return scn;
    }

    @Test
    public void CommanderNemetLosesImperialFromHandOrAboardToCancelOpponentsFirstBattleDestinyWithRedraw() {
        for (String imperial : new String[] {"hand", "aboard"}) {
            var scn = DrawFirstBattleDestiny("avenger", true, true);
            var nemet = scn.GetDSCard("nemet");
            scn.PrepareLSDestiny(5);
            scn.DSUseCardAction(nemet, "Cancel destiny and cause re-draw");
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("hand"), scn.GetDSCard("aboard"), nemet));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("alien")));
            scn.DSChooseCard(scn.GetDSCard(imperial));
            for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); ++i) {
                if (scn.DSAnyDecisionsAvailable())
                    assertFalse(scn.DSCardActionAvailable(nemet));
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(5, scn.GetLSTotalDestiny());
            assertInZone(Zone.LOST_PILE, scn.GetDSCard(imperial));
        }
    }

    @Test
    public void CommanderNemetNeedsToPilotAvengerToCancelDestiny() {
        assertFalse(DrawFirstBattleDestiny("destroyer", true, true).DSActionAvailable("Cancel destiny"));
        assertTrue(DrawFirstBattleDestiny("avenger", false, false).DSActionAvailable("Cancel destiny"));
    }
}
