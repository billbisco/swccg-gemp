package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Mace Windu, Jedi Master */
public class Card_14_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("maceWinduJediMaster", "14_18");
                    put("plains", "12_79"); // Battle Plains
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("storm", "1_194"); // Stormtrooper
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
    public void MaceWinduJediMasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("maceWinduJediMaster").getBlueprint();
        
        assertEquals("Mace Windu, Jedi Master", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MACE);
        }});
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void MaceWinduJediMasterDeploysMinusTwoOnNaboo() {
        var scn = GetScenario();
        //test1: 8 elsewhere, 6 on Naboo
        var maceWinduJediMaster = scn.GetLSCard("maceWinduJediMaster");
        var plains = scn.GetLSCard("plains");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLSHand(maceWinduJediMaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(7);
        scn.DrainLSForcePileTo(7);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(maceWinduJediMaster);
        assertTrue(scn.LSHasCardChoiceAvailable(plains)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(lstart));
        scn.LSChooseCard(plains);
        scn.PassAllResponses();
        assertEquals(7 - 6, scn.GetLSForcePileCount());
    }

    @Test
    public void MaceWinduJediMasterIsImmuneToAttritionLessThanThreeOrFiveOnNaboo() {
        var scn = GetScenario();
        var maceWinduJediMaster = scn.GetLSCard("maceWinduJediMaster");
        var plains = scn.GetLSCard("plains");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(lstart, maceWinduJediMaster);
        assertEquals(3, GetImmunity(scn, maceWinduJediMaster), scn.epsilon);
        scn.MoveCardsToLocation(plains, maceWinduJediMaster);
        assertEquals(5, GetImmunity(scn, maceWinduJediMaster), scn.epsilon);
    }

    @Test
    public void MaceWinduJediMasterOnNabooCancelsMaulsImmunityToAttritionForOneForceForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: costs 1 Force, once per control phase
        //test2: until end of turn
        var maceWinduJediMaster = scn.GetLSCard("maceWinduJediMaster");
        var plains = scn.GetLSCard("plains");
        var maul = scn.GetDSCard("maul");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, maceWinduJediMaster);
        scn.MoveCardsToLocation(dstart, maul);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertEquals(5, GetImmunity(scn, maul), scn.epsilon);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(maceWinduJediMaster);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        assertEquals(0, GetImmunity(scn, maul), scn.epsilon); //test2
        scn.SkipToDSTurn();
        assertEquals(5, GetImmunity(scn, maul), scn.epsilon);
    }

    @Test
    public void MaceWinduJediMasterDoesNotCancelMaulsImmunityWhileNotOnNaboo() {
        var scn = GetScenario();
        var maceWinduJediMaster = scn.GetLSCard("maceWinduJediMaster");
        var maul = scn.GetDSCard("maul");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lstart, maceWinduJediMaster);
        scn.MoveCardsToLocation(dstart, maul);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertFalse(scn.LSCardActionAvailable(maceWinduJediMaster));
    }
}
