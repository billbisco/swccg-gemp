package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("lsthrone", "1_138");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("power", "9_123");
                    put("throne", "9_147");
                    put("emperor", "9_109");
                    put("vader", "1_168");
                    put("pack", "1_219");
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
    public void EmperorsPowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("power").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void EmperorsPowerDeploysOnYourThroneRoomOnly() {
        var scn = GetScenario();
        //test1: not on Light Side's Massassi Throne Room
        var lsthrone = scn.GetLSCard("lsthrone");
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(lsthrone);
        scn.MoveCardsToDSHand(power);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(power);
        assertFalse(scn.DSHasCardChoiceAvailable(lsthrone)); //test1
        scn.DSChooseCard(throne);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(throne, power));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void EmperorsPowerKeepsYouFromForceDrainingHere() {
        var scn = GetScenario();
        //test1: Light Side still may
        var luke = scn.GetLSCard("luke");
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(throne));
        scn.AttachCardsTo(throne, power);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLocation(throne, luke);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(throne)); //test1
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLocation(throne, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(throne));
    }

    /** With the Effect on the Throne Room Light Side deploys Luke (deploy 3) there for exactly this much Force. */
    private void LSDeploysLuke(VirtualTableScenario scn, PhysicalCardImpl where, int cost) {
        var luke = scn.GetLSCard("luke");
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");
        scn.AttachCardsTo(throne, power);
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(luke, where);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void EmperorsPowerMakesOpponentsCharactersDeployForTwoMoreToDeathStarIISitesWhileEmperorHere() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var throne = scn.GetDSCard("throne");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, emperor, trooper);
        LSDeploysLuke(scn, throne, 5);
    }

    @Test
    public void EmperorsPowerLeavesDeployCostElsewhereAlone() {
        var scn = GetScenario();
        var throne = scn.GetDSCard("throne");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, emperor);
        LSDeploysLuke(scn, site, 3);
    }

    @Test
    public void EmperorsPowerLeavesDeployCostAloneWithoutEmperorHere() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var throne = scn.GetDSCard("throne");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, trooper);
        LSDeploysLuke(scn, throne, 3);
    }

    /** The Emperor is at the Throne Room and Vader battles Luke at the Marketplace. */
    private void VaderBattlesElsewhere(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");
        var emperor = scn.GetDSCard("emperor");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(throne);
        scn.AttachCardsTo(throne, power);
        scn.MoveCardsToLocation(throne, emperor);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void EmperorsPowerIsLostToAddOneBattleDestinyAnywhere() {
        var scn = GetScenario();
        var power = scn.GetDSCard("power");

        scn.StartGame();
        VaderBattlesElsewhere(scn);
        scn.DSUseCardAction(power, "Lose Effect");
        scn.PassAllResponsesUntil("weapons segment");
        assertInZone(Zone.LOST_PILE, power);
        assertEquals(2, scn.GetDSBattleDestinyCount());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void EmperorsPowerAddsOneBattleDestinyForTopCardOfReserveDeckOncePerTurn() {
        var scn = GetScenario();
        //test1: that card is lost and the Effect stays
        //test2: neither choice is offered again this turn
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");

        scn.StartGame();
        VaderBattlesElsewhere(scn);
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(power, "Lose 1 Force");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSChooseCard(top);
        scn.PassAllResponsesUntil("weapons segment");
        assertInZone(Zone.LOST_PILE, top); //test1
        assertTrue(scn.IsAttachedTo(throne, power));
        assertEquals(2, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        scn.DSExpectDecision("weapons segment");
        assertFalse(scn.DSCardActionAvailable(power)); //test2
    }

    @Test
    public void EmperorsPowerCannotAddBattleDestinyWithoutEmperorHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");
        var emperor = scn.GetDSCard("emperor");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(throne);
        scn.AttachCardsTo(throne, power);
        scn.MoveCardsToLocation(site, vader, emperor, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.DSCardActionAvailable(power));
    }

    @Test
    public void EmperorsPowerIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: Jawa Pack may be targeted, this may not
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var power = scn.GetDSCard("power");
        var throne = scn.GetDSCard("throne");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(throne);
        scn.AttachCardsTo(throne, power);
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(pack)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(power));
    }
}
