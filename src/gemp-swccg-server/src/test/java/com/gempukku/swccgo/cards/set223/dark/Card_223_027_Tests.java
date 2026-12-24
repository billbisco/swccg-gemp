package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disarmed", "1_48"); // Disarmed
                    put("presence", "1_92"); // Jedi Presence
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("wedge", "15_16"); // Wedge
                    put("dune", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("fool", "223_27"); // Young Fool (V)
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("sidious", "14_78"); // Darth Sidious
                    put("maul", "15_159"); // Darth Maul, Sidious' Apprentice
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YoungFoolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fool").getBlueprint();
        assertEquals("Young Fool", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("fool"));
        return scn;
    }

    @Test
    public void YoungFoolActivatesUpToTwoForce() {
        var scn = GetPreparedScenario();
        var fool = scn.GetDSCard("fool");
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(fool, "Activate up to 2 Force");
        scn.PassAllResponsesUntil("Choose amount of Force to activate");
        assertEquals("2", scn.DSGetFirstADParam("max"));
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, fool);
    }

    @Test
    public void YoungFoolActivatesOnlyWithTwoBattlegroundsWhenOpponentHasFewer() {
        for (int darkSites = 1; darkSites <= 2; ++darkSites) {
            for (int lightSites = 1; lightSites <= 2; ++lightSites) {
                var scn = GetPreparedScenario();
                if (darkSites == 2)
                    scn.MoveLocationToTable(scn.GetDSCard("cantina"));
                if (lightSites == 2)
                    scn.MoveLocationToTable(scn.GetLSCard("dune"));
                scn.SkipToPhase(Phase.CONTROL);
                assertEquals(darkSites == 2 && lightSites == 1, scn.DSCardPlayAvailable(scn.GetDSCard("fool"), "Activate"));
            }
        }
    }

    @Test
    public void YoungFoolCancelsDisarmedOnTable() {
        var scn = GetPreparedScenario();
        var disarmed = scn.GetLSCard("disarmed");
        var fett = scn.GetDSCard("fett");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fett);
        scn.AttachCardsTo(fett, disarmed);
        fett.setDisarmed(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("fool"), "Cancel Disarmed");
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(fett))
            scn.DSChooseCard(fett);
        scn.PassAllResponses();
        assertFalse(fett.isDisarmed());
        assertInZone(Zone.LOST_PILE, disarmed, scn.GetDSCard("fool"));
    }

    @Test
    public void YoungFoolCancelsJediPresenceBeingPlayed() {
        var scn = GetPreparedScenario();
        var presence = scn.GetLSCard("presence");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(presence);
        scn.MoveCardsToLocation(site, scn.GetLSCard("ben"), scn.GetLSCard("wedge"), scn.GetDSCard("fett"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(presence);
        if (scn.LSDecisionAvailable("Choose a Jedi"))
            scn.LSChooseCard(scn.GetLSCard("ben"));
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("fool"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, presence, scn.GetDSCard("fool"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("wedge")));
    }

    /** Dark Side's characters battle Ben in this player's turn; may Young Fool add one destiny to total power? */
    private boolean MayAddDestiny(VirtualTableScenario scn, boolean yourTurn, String... characters) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("ben"));
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        if (yourTurn) {
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.LSPass();
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn.DSCardPlayAvailable(scn.GetDSCard("fool"), "Add one destiny to total power");
    }

    @Test
    public void YoungFoolAddsOneDestinyToTotalPowerWithSidious() {
        var scn = GetPreparedScenario();
        assertTrue(MayAddDestiny(scn, true, "sidious", "fett"));
        scn.DSPlayCard(scn.GetDSCard("fool"), "Add one destiny to total power");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("fool"));
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.DS, false, false));
    }

    @Test
    public void YoungFoolAddsNoDestinyWithoutSidiousWithOtherDarkJediOrInOpponentsTurn() {
        assertFalse(MayAddDestiny(GetPreparedScenario(), true, "fett"));
        assertFalse(MayAddDestiny(GetPreparedScenario(), true, "sidious", "maul"));
        assertFalse(MayAddDestiny(GetPreparedScenario(), false, "sidious"));
    }
}
