package com.gempukku.swccgo.cards.set217.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Officer Valin Hess */
public class Card_217_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                    put("momaw", "1_20"); // Momaw Nadon
                }},
                new HashMap<>() {{
                    put("card", "217_17"); // Officer Valin Hess
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("jerjerrod", "9_117"); // Moff Jerjerrod
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OfficerValinHessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Officer Valin Hess", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    /** A battle in which Dark Side draws 2 for battle destiny has reached the point where attrition was just calculated. */
    private VirtualTableScenario GetToAttrition() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard("tarkin"), scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("jerjerrod"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.DSChooseYes();
        PassUntilActionAvailable(scn, scn.DS, scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void OfficerValinHessPlacesImperialOfAbilityLessThanFourOutOfPlayToAddItsAbilityToAttrition() {
        var scn = GetToAttrition();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place an Imperial");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("jerjerrod"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("jerjerrod"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
        assertEquals(2 + 3, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void OfficerValinHessMayDeclineToAddToAttrition() {
        var scn = GetToAttrition();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("jerjerrod"));
        assertEquals(2, scn.GetUnpaidLSAttrition());
    }

    @Test

    public void OfficerValinHessIsLostToMakeOpponentsUndercoverSpyHereLost() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("trooper"), scn.GetLSCard("momaw"));
        scn.MakeCardGoUndercover(scn.GetLSCard("momaw"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "undercover spy");
        scn.DSChooseCard(scn.GetLSCard("momaw"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"), scn.GetLSCard("momaw"));
    }

    @Test
    public void OfficerValinHessMayNotTargetSpyWhoIsNotUndercover() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("momaw"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
