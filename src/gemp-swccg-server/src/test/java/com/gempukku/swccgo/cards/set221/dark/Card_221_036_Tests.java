package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_221_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa", "1_12"); // Jawa
                    put("kabe", "1_14"); // Kabe (alien)
                    put("obiwan", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("camp", "221_36");
                    put("storm", "1_194"); // Stormtrooper
                    put("vader", "1_168");
                    put("fett", "105_4"); // Boba Fett (alien)
                    put("jawa", "1_182"); // Jawa
                    put("tatooine", "1_289"); // Tatooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TatooineJawaCampStatsAreCorrect() {
        /**
         * Title: Tatooine: Jawa Camp
         * Side: Dark
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Icons: Light Force, Dark Force, Exterior Site, Planet, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("camp").getBlueprint();

        assertEquals("Tatooine: Jawa Camp", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_21);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        return scn;
    }

    private int DrainWith(String character, String alien, String alienSite) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard(character));
        if (alien != null) {
            var card = alien.equals("kabe") ? scn.GetLSCard("kabe") : scn.GetDSCard("fett");
            scn.MoveCardsToLocation(alienSite.equals("cloudcity") ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), card);
        }
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetDSCard("camp"));
    }

    @Test
    public void JawaCampAddsOneToForceDrainWithYourTrooperAndNoAliensOnTatooine() {
        //test1: trooper and no aliens; test2: no trooper; test3: an alien of either player on Tatooine; test4: an alien elsewhere
        int base = DrainWith("vader", null, null);
        assertEquals(1, base); //test2
        assertEquals(base + 1, DrainWith("storm", null, null)); //test1
        assertEquals(base, DrainWith("storm", "kabe", "tatooine")); //test3
        assertEquals(base, DrainWith("storm", "fett", "tatooine"));
        assertEquals(base + 1, DrainWith("storm", "kabe", "cloudcity")); //test4
    }

    @Test
    public void JawaCampLetsLightSideJawaDeployHereForOneForceFromOwnerOnly() {
        //test1: 1 Force from its owner; test2: none from the opponent
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("jawa"));
        LSReady(scn, 5);
        scn.EnsureDSForcePile(3);
        int opponent = scn.GetDSForcePileCount();
        assertEquals(1, LSPays(scn, "jawa", scn.GetDSCard("camp"))); //test1
        assertEquals(opponent, scn.GetDSForcePileCount()); //test2
        assertAtLocation(scn.GetDSCard("camp"), scn.GetLSCard("jawa"));
    }

    @Test
    public void JawaCampLetsDarkSideJawaDeployHereForOneForceFromOwnerOnly() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("jawa"));
        DSReady(scn, 5);
        scn.EnsureLSForcePile(3);
        int opponent = scn.GetLSForcePileCount();
        assertEquals(1, DSPays(scn, "jawa", scn.GetDSCard("camp")));
        assertEquals(opponent, scn.GetLSForcePileCount());
    }

    @Test
    public void JawaCampDoesNotChangeJawaDeployedElsewhere() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("jawa"));
        DSReady(scn, 5);
        scn.EnsureLSForcePile(3);
        int opponent = scn.GetLSForcePileCount();
        assertEquals(1, DSPays(scn, "jawa", scn.GetDSStartingLocation()));
        assertEquals(opponent - 1, scn.GetLSForcePileCount());
    }

    private int ForceToMove(String character, boolean toCamp) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(toCamp ? scn.GetLSCard("dunes") : scn.GetDSCard("camp"), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(character), toCamp ? scn.GetDSCard("camp") : scn.GetLSCard("dunes"));
        scn.PassAllResponses();
        assertAtLocation(toCamp ? scn.GetDSCard("camp") : scn.GetLSCard("dunes"), scn.GetLSCard(character));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void JawaCampLetsObiWanMoveHereForFree() {
        //test1: Obi-Wan to here; test2: not from here; test3: no other character
        assertEquals(0, ForceToMove("obiwan", true)); //test1
        assertEquals(1, ForceToMove("obiwan", false)); //test2
        assertEquals(1, ForceToMove("luke", true)); //test3
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }
}
