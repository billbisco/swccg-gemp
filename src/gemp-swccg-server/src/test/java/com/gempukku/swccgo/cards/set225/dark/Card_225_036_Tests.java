package com.gempukku.swccgo.cards.set225.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** With Thunderous Applause */
public class Card_225_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                    put("speeder", "1_149"); // Luke's X-34 Landspeeder
                }},
                new HashMap<>() {{
                    put("card", "225_36"); // With Thunderous Applause
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("argente", "12_116"); // Passel Argente
                    put("argente17", "217_18"); // Passel Argente
                    put("dod", "12_110"); // Lott Dod
                    put("tikkes", "12_122"); // Tikkes
                    put("moe", "12_97"); // Aks Moe
                    put("hovercam", "14_100"); // Senate Hovercam
                    put("political", "12_127"); // Accepting Trade Federation Control
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WithThunderousApplauseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("With Thunderous Applause", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetSenate(Phase phase, String... senators) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        for (String senator : senators) scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard(senator));
        scn.MoveCardsToDSHand(scn.GetDSCard("moe"));
        scn.SkipToPhase(phase);
        return scn;
    }

    @Test
    public void WithThunderousApplauseDeploysOnGalacticSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("senate"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("senate"), scn.GetDSCard("card")));
    }

    @Test
    public void WithThunderousApplauseCancelsGameTextOfSet17PasselArgente() {
        var scn = GetSenate(Phase.CONTROL, "argente17");
        assertTrue(scn.GetDSCard("argente17").isGameTextCanceled());
    }

    @Test
    public void WithThunderousApplauseTaxationActivatesOneForceForCharacterWithPoliticsFromHand() {
        var scn = GetSenate(Phase.CONTROL, "argente");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Taxation: Activate");
        scn.DSChooseCard(scn.GetDSCard("argente"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("moe"));
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void WithThunderousApplauseTargetsAgendasOnlyTwicePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("argente"));
        scn.MoveCardsToDSHand(scn.GetDSCard("moe"), scn.GetDSCard("dod"), scn.GetDSCard("tikkes"));
        scn.SkipToPhase(Phase.CONTROL);
        for (String senator : new String[]{"moe", "dod"}) {
            scn.DSUseCardAction(scn.GetDSCard("card"), "Taxation: Activate");
            scn.DSChooseCard(scn.GetDSCard("argente"));
            scn.DSChooseCard(scn.GetDSCard(senator));
            scn.PassAllResponses();
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void WithThunderousApplauseTaxationDeploysSenateHovercamFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("argente"));
        scn.MoveCardsToDSHand(scn.GetDSCard("moe"));
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("hovercam"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Taxation: Deploy");
        scn.DSChooseCard(scn.GetDSCard("argente"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("hovercam"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("senate"), scn.GetDSCard("hovercam")));
    }

    @Test
    public void WithThunderousApplauseTradeTakesTopCardOfShuffledLostPileDuringYourDrawPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("dod"));
        scn.MoveCardsToDSHand(scn.GetDSCard("moe"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Trade"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Trade");
        scn.DSChooseCard(scn.GetDSCard("dod"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSHandCount());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void WithThunderousApplauseWealthSubtractsOneFromAttritionAgainstYou() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("tikkes"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Wealth");
        scn.DSChooseCard(scn.GetDSCard("tikkes"));
        assertEquals(4 - 1, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void WithThunderousApplauseBlockadeCancelsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("dod"));
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("mos"), scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("mos"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("speeder"), "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Blockade");
        scn.DSChooseCard(scn.GetDSCard("dod"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("mos"), scn.GetLSCard("speeder"));
    }

    @Test
    public void WithThunderousApplauseCancelsYourPoliticalEffects() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("political"));
    }
}
