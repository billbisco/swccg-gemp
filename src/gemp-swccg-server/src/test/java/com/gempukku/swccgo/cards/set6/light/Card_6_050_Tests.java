package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Hidden Compartment */
public class Card_6_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hiddenCompartment", "6_50");
                    put("r2", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("r5", "1_25"); // R4-E1 (Arfour-Eeone)
                    put("c3po", "1_5"); // C-3PO (See-Threepio)
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                    put("rifle", "1_153"); // Blaster Rifle
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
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
    public void HiddenCompartmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hiddenCompartment").getBlueprint();
        
        assertEquals("Hidden Compartment", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void HiddenCompartmentDeploysOnAnyRUnitDroid() {
        var scn = GetScenario();
        var hiddenCompartment = scn.GetLSCard("hiddenCompartment");
        var r2 = scn.GetLSCard("r2");
        var r5 = scn.GetLSCard("r5");
        var c3po = scn.GetLSCard("c3po");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(hiddenCompartment);
        scn.MoveCardsToLocation(lstart, r2, r5, c3po);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(hiddenCompartment);
        assertTrue(scn.LSHasCardChoicesAvailable(r2, r5));
        assertTrue(scn.LSHasCardChoiceNotAvailable(c3po));
    }

    /** A battle at the Marketplace with Luke and the droid with the device; Light Side has 4 Force and a blaster in Reserve Deck. */
    private void Battles(VirtualTableScenario scn, boolean opponentInitiates) {
        var hiddenCompartment = scn.GetLSCard("hiddenCompartment");
        var r2 = scn.GetLSCard("r2");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dstart, r2, luke, vader);
        scn.AttachCardsTo(r2, hiddenCompartment);
        if (!opponentInitiates) {
            scn.SkipToLSTurn(Phase.CONTROL);
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.MoveCardsToTopOfLSReserveDeck(blaster);
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(opponentInitiates ? scn.DS : scn.LS, dstart);
    }

    @Test
    public void HiddenCompartmentDeploysACharacterWeaponAsAReactOnAWarriorPresentAtStartOfABattle() {
        var scn = GetScenario();
        //test1: at normal use of the Force
        var hiddenCompartment = scn.GetLSCard("hiddenCompartment");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        Battles(scn, true);
        int force = scn.GetLSForcePileCount();
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardActionAvailable(hiddenCompartment)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(hiddenCompartment);
        scn.PassAllResponses();
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, blaster));
        assertTrue(scn.IsActiveBattle());
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void HiddenCompartmentMayNotReactWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var hiddenCompartment = scn.GetLSCard("hiddenCompartment");
        scn.StartGame();
        Battles(scn, false);
        while (!(scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(hiddenCompartment));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
