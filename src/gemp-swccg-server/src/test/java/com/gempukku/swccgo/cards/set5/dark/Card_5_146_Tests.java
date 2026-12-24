package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Levitation Attack */
public class Card_5_146_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("levitationAttack", "5_146");
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
                    put("comlink", "1_201"); // Comlink
                    put("tube", "2_114"); // Magnetic Suction Tube
                    put("blaster", "1_317"); // Imperial Blaster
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
    public void LevitationAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("levitationAttack").getBlueprint();
        
        assertEquals("Levitation Attack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Battles(VirtualTableScenario scn, PhysicalCardImpl character) {
        var trooper = scn.GetLSCard("trooper");
        var levitationAttack = scn.GetDSCard("levitationAttack");
        var storm = scn.GetDSCard("storm");
        var comlink = scn.GetDSCard("comlink");
        var tube = scn.GetDSCard("tube");
        var blaster = scn.GetDSCard("blaster");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(levitationAttack);
        scn.MoveCardsToLocation(dstart, character, storm, trooper);
        scn.MoveCardsToTopOfDSUsedPile(comlink, tube, blaster);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dstart);
    }

    @Test
    public void LevitationAttackAddsDestinyNumberOfACharacterDeviceFromUsedPileToTotalPower() {
        var scn = GetScenario();
        //test1: only a device that deploys on a character
        //test2: destiny of 3
        //test3: the device stays in Used Pile
        var levitationAttack = scn.GetDSCard("levitationAttack");
        var vader = scn.GetDSCard("vader");
        var comlink = scn.GetDSCard("comlink");
        scn.StartGame();
        Battles(scn, vader);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardPlayAvailable(levitationAttack)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(levitationAttack);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(comlink));
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        int power = scn.GetDSTotalPower();
        scn.DSChooseCard(comlink);
        scn.PassAllResponses();
        assertEquals(power + 3, scn.GetDSTotalPower()); //test2
        assertInZone(Zone.USED_PILE, comlink, levitationAttack); //test3
    }

    @Test
    public void LevitationAttackMayNotBePlayedWithoutACharacterOfAbilityMoreThanThree() {
        var scn = GetScenario();
        var levitationAttack = scn.GetDSCard("levitationAttack");
        var motti = scn.GetDSCard("motti");
        scn.StartGame();
        Battles(scn, motti);
        while (!(scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions())) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(levitationAttack));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(levitationAttack);
    }
}
