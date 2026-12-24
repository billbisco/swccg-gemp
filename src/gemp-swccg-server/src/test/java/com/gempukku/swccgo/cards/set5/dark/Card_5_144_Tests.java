package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_144_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("pursuit", "5_37");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("yours", "5_144");
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("trooper", "1_194");
                    put("tie", "1_180");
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
    public void HesAllYoursBountyHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yours").getBlueprint();

        assertEquals("He's All Yours, Bounty Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario VaderEscortsLukeWith(String... others) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        for (String name : others)
        scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        scn.MoveCardsToDSHand(scn.GetDSCard("yours"));
        return scn;
    }

    @Test
    public void HesAllYoursBountyHunterLostTransfersEscortedCaptiveToBountyHunterOrWarriorPresentDuringYourMovePhase() {
        var scn = VaderEscortsLukeWith("bossk", "trooper", "tie");
        //test1: the bounty hunter or the warrior, not the pilot or the present escort
        var yours = scn.GetDSCard("yours");
        var luke = scn.GetLSCard("luke");
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(yours, "Transfer");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("bossk"), scn.GetDSCard("trooper"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bossk"), luke));
        assertTrue(luke.isCaptive());
        assertInZone(Zone.TOP_OF_LOST_PILE, yours);
    }

    @Test
    public void HesAllYoursBountyHunterIsNotPlayableToTransferInAnotherPhase() {
        var scn = VaderEscortsLukeWith("bossk");
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("yours")));
    }

    @Test
    public void HesAllYoursBountyHunterUsedCancelsCaptivePursuit() {
        var scn = VaderEscortsLukeWith("bossk");
        var yours = scn.GetDSCard("yours");
        var pursuit = scn.GetLSCard("pursuit");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(pursuit);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardPlayAvailable(pursuit)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(pursuit);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardPlayAvailable(yours)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(yours);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(pursuit));
        assertTrue(scn.GetDSUsedPile().contains(yours));
    }
}
