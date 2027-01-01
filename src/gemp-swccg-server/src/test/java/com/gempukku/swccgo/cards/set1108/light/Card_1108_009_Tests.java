package com.gempukku.swccgo.cards.set1108.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kalit", "1108_9");
                    put("jawa", "1_12");
                    put("siesta", "1_51");
                    put("aved", "6_5");
                    put("speeder", "1_149");
                    put("camp", "1_131");
                    put("pilot", "1_28");
                    put("bothan", "7_5");
                }},
                new HashMap<>() {{
                    put("opponentsJawa", "1_182");
                    put("saber", "1_324");
                    put("vader", "1_168");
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
    public void KalitStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kalit").getBlueprint();
        assertEquals("Kalit", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void KalitDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var kalit = scn.GetLSCard("kalit");
        var camp = scn.GetLSCard("camp");
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLSHand(kalit);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(kalit);
        assertTrue(scn.LSHasCardChoiceAvailable(camp));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(camp);
        scn.PassAllResponses();
        assertAtLocation(camp, kalit);
    }

    @Test
    public void KalitYourOtherJawasArePowerAndForfeitPlusOne() {
        var scn = GetScenario();
        var kalit = scn.GetLSCard("kalit");
        var jawa = scn.GetLSCard("jawa");
        var opponentsJawa = scn.GetDSCard("opponentsJawa");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa, opponentsJawa, scn.GetLSCard("bothan"));
        int power = scn.GetPower(jawa);
        int forfeit = scn.GetForfeit(jawa);
        int opponentsPower = scn.GetPower(opponentsJawa);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kalit);
        scn.SkipToLSTurn();
        assertEquals(power + 1, scn.GetPower(jawa));
        assertEquals(forfeit + 1, scn.GetForfeit(jawa));
        assertEquals(opponentsPower, scn.GetPower(opponentsJawa));
        assertEquals(2, scn.GetPower(kalit));
        assertEquals(5, scn.GetForfeit(kalit));
        assertEquals(1, scn.GetPower(scn.GetLSCard("bothan")));
    }

    /** Vader battles at Marketplace; Kalit is there or at another site. You then owe battle damage. */
    private void battleDamageWithVehicle(VirtualTableScenario scn, boolean kalitHere) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(kalitHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("kalit"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.DSPass();
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
    }

    @Test
    public void KalitYourVehicleForfeitedAtSameSiteSatisfiesAllBattleDamage() {
        var scn = GetScenario();
        battleDamageWithVehicle(scn, true);
        assertTrue(scn.game().getModifiersQuerying().isSatisfyAllBattleDamageWhenForfeited(scn.gameState(), scn.GetLSCard("speeder")));
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("speeder"));
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(0, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void KalitVehicleForfeitedAtAnotherSiteSatisfiesOnlyItsForfeitValue() {
        var scn = GetScenario();
        battleDamageWithVehicle(scn, false);
        assertFalse(scn.game().getModifiersQuerying().isSatisfyAllBattleDamageWhenForfeited(scn.gameState(), scn.GetLSCard("speeder")));
    }

    private void kalitSearches(VirtualTableScenario scn, PhysicalCardImpl wanted) {
        var kalit = scn.GetLSCard("kalit");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kalit);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("jawa"), wanted);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(kalit, "Take card into hand");
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("jawa")));
        scn.LSChooseCard(wanted);
        scn.PassAllResponses();
        assertInHand(wanted);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void KalitTakesACardWithJawaInGameTextForOneForce() {
        var scn = GetScenario();
        kalitSearches(scn, scn.GetLSCard("aved"));
    }

    @Test
    public void KalitTakesACardWithJawasInGameTextForOneForce() {
        var scn = GetScenario();
        kalitSearches(scn, scn.GetLSCard("siesta"));
    }

    @Test
    public void KalitMayTakeACardOnlyOnceDuringYourTurn() {
        var scn = GetScenario();
        kalitSearches(scn, scn.GetLSCard("siesta"));
        scn.EnsureLSForcePile(2);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kalit"), "Take card into hand"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("kalit"), "Take card into hand"));
    }

    @Test
    public void KalitDoesNotTakeACardDuringOpponentsTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("kalit"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kalit"), "Take card into hand"));
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }
}
