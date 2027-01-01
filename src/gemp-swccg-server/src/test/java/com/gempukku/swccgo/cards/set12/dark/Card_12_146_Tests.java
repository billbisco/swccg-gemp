package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_146_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sense", "1_109");
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("immediate", "13_18");
                    put("core", "13_32");
                    put("mobile", "6_57");
                    put("rebel", "1_28");
                    put("desert", "7_119");
                    put("siesta", "1_51");
                }},
                new HashMap<>() {{
                    put("control", "12_146");
                    put("pack", "1_219");
                    put("barrier", "1_249");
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
    public void ControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("control").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ControlCancelsOpponentsForceDrain() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(site);
        scn.DSPlayCard(control);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertInZone(Zone.LOST_PILE, control);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void ControlCancelsAlter() {
        var scn = GetScenario();
        //test1: Jawa Pack stays on table
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var control = scn.GetDSCard("control");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(pack);
        scn.PrepareLSDestiny(1);
        scn.LSChooseCard(luke);
        scn.DSPlayCard(control);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.SIDE_OF_TABLE, pack); //test1
        assertInZone(Zone.LOST_PILE, control);
    }

    @Test
    public void ControlCancelsSenseAndIsImmuneToSense() {
        var scn = GetScenario();
        //test1: Sense may not be played against Control when it cancels an Alter either
        var sense = scn.GetLSCard("sense");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var control = scn.GetDSCard("control");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(alter, sense);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(pack);
        scn.LSChooseCard(luke);
        scn.DSPlayCard(control);
        scn.LSExpectDecision("ptional responses");
        assertFalse(scn.LSCardPlayAvailable(sense)); //test1
    }

    @Test
    public void ControlCancelsSense() {
        var scn = GetScenario();
        //test1: Jawa Pack's owner plays Imperial Barrier, Light Side answers with Sense
        //test2: no destiny is drawn for Sense, so the Barrier takes effect
        var sense = scn.GetLSCard("sense");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var control = scn.GetDSCard("control");
        var barrier = scn.GetDSCard("barrier");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLocation(chasm, vader);
        scn.MoveCardsToLSHand(sense, rebel);
        scn.MoveCardsToDSHand(control, barrier);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(site);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(barrier)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.LSPlayCard(sense);
        scn.LSChooseCard(luke);
        scn.PrepareLSDestiny(1);
        scn.DSPlayCard(control);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, control);
        assertInZone(Zone.USED_PILE, barrier);
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSDestiny(1))); //test2
    }

    @Test
    public void ControlCancelsMobileEffectOnTableAsATopLevelAction() {
        var scn = GetScenario();
        var mobile = scn.GetLSCard("mobile");
        var desert = scn.GetLSCard("desert");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.AttachCardsTo(desert, mobile);
        scn.MoveCardsToDSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(control);
        scn.DSChooseCard(mobile);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, mobile, control);
    }

    @Test
    public void ControlCancelsImmediateEffectOnTable() {
        var scn = GetScenario();
        var immediate = scn.GetLSCard("immediate");
        var core = scn.GetLSCard("core");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.AttachCardsTo(core, immediate);
        scn.MoveCardsToDSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(control);
        scn.DSChooseCard(immediate);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, immediate, control);
    }

    @Test
    public void ControlCannotCancelAnOrdinaryEffect() {
        var scn = GetScenario();
        var siesta = scn.GetLSCard("siesta");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(siesta);
        scn.MoveCardsToDSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardPlayAvailable(control));
    }
}
