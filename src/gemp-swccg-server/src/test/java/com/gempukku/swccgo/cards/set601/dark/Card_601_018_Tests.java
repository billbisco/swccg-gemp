package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("retort", "6_63"); // Corellian Retort
                    put("mentor", "1_82"); // Gift Of The Mentor
                    put("presence", "1_92"); // Jedi Presence
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("rifle", "1_153"); // Blaster Rifle
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("deficiency", "601_18"); // Lightsaber Deficiency
                    put("deficiency2", "601_18"); // Lightsaber Deficiency
                    put("ghhhk", "2_132"); // Ghhhk
                    put("molator", "1_225"); // Molator
                    put("failure", "1261_36"); // Protocol Failure
                    put("fett", "15_157"); // Boba Fett
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LightsaberDeficiencyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("deficiency").getBlueprint();
        assertEquals("Lightsaber Deficiency", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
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
    public void LightsaberDeficiencyTakesGhhhkOrMolatorIntoHandAndMayBePlayedTwicePerTurn() {
        var scn = GetScenario();
        var first = scn.GetDSCard("deficiency");
        var second = scn.GetDSCard("deficiency2");
        scn.StartGame();
        scn.MoveCardsToDSHand(first, second);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("ghhhk"), scn.GetDSCard("molator"), scn.GetDSCard("fett"));
        scn.DSPlayCard(first, "Take Ghhhk or Molator into hand");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, scn.GetDSCard("ghhhk")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("molator")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("fett")));
        scn.DSChooseCard(scn.GetDSCard("ghhhk"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("ghhhk"));
        assertInZone(Zone.USED_PILE, first);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(second, "Take Ghhhk or Molator into hand"));
    }

    @Test
    public void LightsaberDeficiencyRetrievesProtocolFailureIntoHand() {
        var scn = GetScenario();
        var failure = scn.GetDSCard("failure");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("deficiency"));
        scn.MoveCardsToTopOfDSLostPile(failure);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("deficiency"), "Retrieve Protocol Failure into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(failure);
        scn.PassAllResponses();
        assertInHand(failure);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("fett"));
    }

    /** Luke and Ben battle at the Marketplace; Light Side plays this Interrupt if it can, and Dark Side answers it. */
    private void CancelInBattle(String interrupt) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var card = scn.GetLSCard(interrupt);
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToDSHand(scn.GetDSCard("deficiency"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("ben"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 12 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(card)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(card);
        if (interrupt.equals("presence"))
            scn.LSChooseCard(scn.GetLSCard("ben"));
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("deficiency"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, card);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("deficiency"));
    }

    @Test
    public void LightsaberDeficiencyCancelsCorellianRetort() {
        var scn = GetScenario();
        var retort = scn.GetLSCard("retort");
        scn.StartGame();
        scn.MoveCardsToLSHand(retort);
        scn.MoveCardsToDSHand(scn.GetDSCard("deficiency"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(retort);
        scn.DSPlayCard(scn.GetDSCard("deficiency"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, retort);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("deficiency"));
    }

    @Test
    public void LightsaberDeficiencyCancelsJediPresence() {
        CancelInBattle("presence");
    }

    @Test
    public void LightsaberDeficiencyCancelsGiftOfTheMentor() {
        CancelInBattle("mentor");
    }

    private boolean MayPreventFiring(VirtualTableScenario scn) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("deficiency"), "Prevent");
    }

    /** Luke swings his lightsaber at Vader, or fires a blaster; up to the responses to the weapon having been fired. */
    private boolean MayStopWeapon(VirtualTableScenario scn, String weapon) {
        var site = scn.GetDSStartingLocation();
        var card = scn.GetLSCard(weapon);
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("deficiency"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("fett"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSUseCardAction(card);
        scn.LSChooseCard(scn.GetDSCard("fett"));
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional"); ++i) {
            if (MayPreventFiring(scn))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void LightsaberDeficiencyStopsSwungLightsaberFromTargetingAgainThisBattle() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        assertTrue(MayStopWeapon(scn, "saber"));
        scn.DSPlayCard(scn.GetDSCard("deficiency"), "Prevent");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("deficiency"));
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.game().getModifiersQuerying().mayNotBeFired(scn.gameState(), saber));
    }

    @Test
    public void LightsaberDeficiencyDoesNotStopOtherWeapons() {
        assertFalse(MayStopWeapon(GetScenario(), "rifle"));
    }
}
