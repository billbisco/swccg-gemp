package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_180_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsbantha", "2_76");
                    put("lswart", "7_52");
                }},
                new HashMap<>() {{
                    put("cannon", "8_180");
                    put("bike", "8_169");
                    put("swoop", "7_314");
                    put("biker", "8_92");
                    put("sniper", "2_139");
                    put("atst", "8_171");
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
    public void SpeederBikeCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
        }});
    }

    /** Dark Side deploys the cannon on this vehicle for exactly this much Force. */
    private void DSDeploysCannonOn(VirtualTableScenario scn, PhysicalCardImpl bearer, int cost) {
        var cannon = scn.GetDSCard("cannon");
        var bike = scn.GetDSCard("bike");
        var swoop = scn.GetDSCard("swoop");
        var atst = scn.GetDSCard("atst");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, swoop, atst);
        scn.MoveCardsToDSHand(cannon);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        assertTrue(scn.DSHasCardChoicesAvailable(bike, swoop));
        assertFalse(scn.DSHasCardChoiceAvailable(atst));
        scn.DSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, cannon));
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void SpeederBikeCannonDeploysOnYourSpeederBikeForOneForce() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");

        scn.StartGame();
        DSDeploysCannonOn(scn, bike, 1);
    }

    @Test
    public void SpeederBikeCannonDeploysOnYourSwoopForTwoForce() {
        var scn = GetScenario();
        var swoop = scn.GetDSCard("swoop");

        scn.StartGame();
        DSDeploysCannonOn(scn, swoop, 2);
    }

    @Test
    public void SpeederBikeCannonAddsTwoToPowerOfTheVehicle() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var bike = scn.GetDSCard("bike");
        var biker = scn.GetDSCard("biker");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike);
        scn.BoardAsPilot(bike, biker);
        int power = scn.GetPower(bike);
        scn.AttachCardsTo(bike, cannon);
        assertEquals(power + 2, scn.GetPower(bike));
    }

    /** The speeder bike fires the cannon at the target in battle for free and draws this destiny. */
    private void BikeFiresAt(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var luke = scn.GetLSCard("luke");
        var cannon = scn.GetDSCard("cannon");
        var bike = scn.GetDSCard("bike");
        var biker = scn.GetDSCard("biker");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, target, luke);
        scn.BoardAsPilot(bike, biker);
        scn.AttachCardsTo(bike, cannon);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(cannon);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void SpeederBikeCannonHitsCharacterWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 4 + 1 against Luke's 4
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        BikeFiresAt(scn, luke, 4);
        assertTrue(luke.isHit()); //test1
    }

    @Test
    public void SpeederBikeCannonMissesCharacterWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 1 against Luke's 4
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        BikeFiresAt(scn, luke, 3);
        assertFalse(luke.isHit()); //test1
    }

    @Test
    public void SpeederBikeCannonTargetsVehicle() {
        var scn = GetScenario();
        //test1: 2 + 1 against the Rogue Bantha's maneuver of 2
        var lsbantha = scn.GetLSCard("lsbantha");

        scn.StartGame();
        BikeFiresAt(scn, lsbantha, 2);
        assertTrue(lsbantha.isHit()); //test1
    }

    @Test
    public void SpeederBikeCannonTargetsCreature() {
        var scn = GetScenario();
        //test1: Sniper fires it at a Scurrier in the control phase
        var luke = scn.GetLSCard("luke");
        var lswart = scn.GetLSCard("lswart");
        var cannon = scn.GetDSCard("cannon");
        var bike = scn.GetDSCard("bike");
        var biker = scn.GetDSCard("biker");
        var sniper = scn.GetDSCard("sniper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, luke);
        scn.BoardAsPilot(bike, biker);
        scn.AttachCardsTo(bike, cannon);
        scn.MoveCardsToDSHand(sniper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(site, lswart);
        scn.PrepareDSDestiny(7);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        scn.DSPlayCard(sniper);
        scn.DSChooseCard(cannon);
        scn.PassAllResponsesUntil("");
        assertTrue(scn.DSHasCardChoicesAvailable(luke, lswart));
        scn.DSChooseCard(lswart);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, lswart); //test1
    }
}
