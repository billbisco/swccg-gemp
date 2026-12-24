package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_106_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("suppressive", "7_106");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("lukesblaster", "1_152");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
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
    public void SuppressiveFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("suppressive").getBlueprint();

        assertEquals("Suppressive Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A Rebel Trooper and Luke, each with a Blaster, are at Marketplace with a stormtrooper and Vader. */
    private void Setup(VirtualTableScenario scn) {
        var suppressive = scn.GetLSCard("suppressive");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var lukesblaster = scn.GetLSCard("lukesblaster");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke, stormtrooper, vader);
        scn.AttachCardsTo(trooper, blaster);
        scn.AttachCardsTo(luke, lukesblaster);
        scn.MoveCardsToLSHand(suppressive);
    }

    @Test
    public void SuppressiveFireFiresTroopersBlasterForFreeDuringYourControlPhaseAndHitTargetIsLost() {
        var scn = GetScenario();
        var suppressive = scn.GetLSCard("suppressive");
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var lukesblaster = scn.GetLSCard("lukesblaster");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        //test1: not the blaster of Luke, who is no trooper
        //test2: for free
        //test3: the 'hit' target is lost
        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(suppressive);
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        assertTrue(scn.LSHasCardChoiceNotAvailable(lukesblaster)); //test1
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        scn.PrepareLSDestiny(3);
        scn.LSChooseCard(stormtrooper);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, stormtrooper); //test3
    }

    @Test
    public void SuppressiveFireMissedTargetIsNotLost() {
        var scn = GetScenario();
        var suppressive = scn.GetLSCard("suppressive");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(suppressive);
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), vader);
    }

    @Test
    public void SuppressiveFireIsPlayableOnlyDuringYourControlPhase() {
        var scn = GetScenario();
        var suppressive = scn.GetLSCard("suppressive");

        Setup(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(suppressive));
    }
}
