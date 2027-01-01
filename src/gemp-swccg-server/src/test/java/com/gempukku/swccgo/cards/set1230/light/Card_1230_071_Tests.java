package com.gempukku.swccgo.cards.set1230.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_071_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kalit", "1230_71");
                    put("jawa", "1_12");
                    put("crawler", "1_150");
                    put("trooper2", "1_28");
                    put("caller", "1_34");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("djas", "1_171");
                    put("darkjawa", "1_182");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void StatsIconsAndKeywordsAreCorrect() {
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
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kalit");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    @Test
    public void KalitDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("kalit"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("kalit"));
        assertTrue(selectable(scn, scn.LS, scn.GetDSStartingLocation()));
        assertFalse(selectable(scn, scn.LS, scn.GetLSStartingLocation()));
    }

    @Test
    public void KalitRaisesPowerAndForfeitOfYourOtherJawasByOne() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jawa"), scn.GetDSCard("darkjawa"), scn.GetLSCard("trooper2"));
        int power = scn.GetPower(scn.GetLSCard("jawa"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("jawa"));
        int darkPower = scn.GetPower(scn.GetDSCard("darkjawa"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("kalit"));
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("jawa")));
        assertEquals(forfeit + 1, scn.GetForfeit(scn.GetLSCard("jawa")));
        //test1: Kalit himself, opponent's Jawa and a card that is no Jawa
        assertEquals(2, scn.GetPower(scn.GetLSCard("kalit")));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("kalit")));
        assertEquals(darkPower, scn.GetPower(scn.GetDSCard("darkjawa")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper2")));
    }

    /** You lose a battle against Vader and Djas Puhr with a Sandcrawler there; whether battle damage is left after forfeiting it. */
    private boolean damageLeftAfterForfeitingSandcrawler(boolean kalitThere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("crawler"), scn.GetLSCard("trooper2"), scn.GetDSCard("vader"), scn.GetDSCard("djas"), scn.GetDSCard("trooper"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(kalitThere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("kalit"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 5);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("crawler"));
        scn.PassAllResponses();
        return scn.AwaitingLSBattleDamagePayment();
    }

    @Test
    public void KalitYourVehicleForfeitedAtSameSiteSatisfiesAllRemainingBattleDamage() {
        assertFalse(damageLeftAfterForfeitingSandcrawler(true));
        assertTrue(damageLeftAfterForfeitingSandcrawler(false));
    }

    @Test
    public void KalitTakesACardWithJawaInGameTextForOneForceDuringYourTurn() {
        var scn = GetScenario();
        var kalit = scn.GetLSCard("kalit");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kalit);
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("caller"), scn.GetLSCard("blaster"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(kalit, "Take card into hand");
        scn.PassForceUseResponses();
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("caller"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("caller"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void KalitTakesNoCardDuringOpponentsTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kalit"));
        scn.EnsureLSForcePile(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kalit")));
    }
}
