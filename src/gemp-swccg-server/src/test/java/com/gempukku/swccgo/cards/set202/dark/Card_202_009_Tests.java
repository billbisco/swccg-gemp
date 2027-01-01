package com.gempukku.swccgo.cards.set202.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Daroe */
public class Card_202_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                    put("artoo", "2_14"); // R2-D2 (Artoo-Detoo)
                }},
                new HashMap<>() {{
                    put("card", "202_9"); // Daroe
                    put("avenger", "4_172"); // TIE Avenger
                    put("droid", "1_192"); // R1-G4 (Arone-Geefour)
                    put("bolt", "1_205"); // Restraining Bolt
                    put("trooper", "1_194"); // Stormtrooper
                    put("tatooine", "1_289"); // Tatooine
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
    public void DaroeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Daroe", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_2);
            add(Icon.PILOT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
        }});
        assertEquals(Species.JAWA, card.getSpecies());
    }

    @Test
    public void DaroeAddsTwoToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var avenger = scn.GetDSCard("avenger");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, avenger);
        scn.BoardAsPilot(avenger, card);
        assertEquals(2 + 2, scn.GetPower(avenger));
    }

    @Test
    public void DaroeMayDeployDroidHereWhenDeployed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var droid = scn.GetDSCard("droid");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        DeployDaroe(scn);
        assertEquals(1, scn.DSGetSelectableCount()); // no droid here to put a Restraining Bolt on
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card, droid);
    }

    @Test
    public void DaroeMayDeployRestrainingBoltWhenDeployed() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var bolt = scn.GetDSCard("bolt");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, artoo);
        DeployDaroe(scn);
        assertTrue(scn.DSHasCardChoiceAvailable(bolt));
        scn.DSChooseCard(bolt);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(artoo, bolt));
    }

    @Test
    public void DaroeMayRetargetWeaponFromDroidToAnotherCharacterPresent() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var droid = scn.GetDSCard("droid");
        var trooper = scn.GetDSCard("trooper");

        FireAtDroid(scn);
        scn.DSUseCardAction(card, "Re-target");
        scn.DSChooseCard(droid);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
        assertFalse(droid.isHit());
    }

    @Test
    public void DaroeLeavesDroidTargetedWhenDeclined() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var droid = scn.GetDSCard("droid");
        var trooper = scn.GetDSCard("trooper");

        FireAtDroid(scn);
        assertTrue(scn.DSCardActionAvailable(card, "Re-target"));
        scn.PassAllResponses();
        assertTrue(droid.isHit());
        assertFalse(trooper.isHit());
    }

    private void DeployDaroe(VirtualTableScenario scn) {
        var card = scn.GetDSCard("card");
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("droid"), scn.GetDSCard("bolt"), scn.GetDSCard("trooper"));
        scn.DSDeployCard(card);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(card, "Reserve Deck");
        scn.PassAllResponses();
    }

    private void FireAtDroid(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var droid = scn.GetDSCard("droid");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetDSCard("card"), droid, scn.GetDSCard("trooper"), luke);
        scn.AttachCardsTo(luke, blaster);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(droid);
        scn.PassForceUseResponses();
    }
}
