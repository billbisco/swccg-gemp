package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_207_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("belt", "1_207");
                    put("trooper", "1_194");
                    put("greedo", "2_89");
                    put("droid", "2_99");
                    put("corridor", "1_286");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StormtrooperUtilityBeltStatsAreCorrect() {
        /**
         * Title: Stormtrooper Utility Belt
         * Side: Dark
         * Type: Device
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Device
         * Keywords: Deploys On Characters
         * Set: Premiere Limited
         * Lore: Standard Imperial issue for stormtroopers. Contains grappling hook, rope, and other miscellaneous emergency tools. Rebels have been known to steal and use them.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("belt").getBlueprint();

        assertEquals("Stormtrooper Utility Belt", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Standard Imperial issue for stormtroopers. Contains grappling hook, rope, and other miscellaneous emergency tools. Rebels have been known to steal and use them.", card.getLore());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void StormtrooperUtilityBeltDeploysOnYourImperialOrAlienForOneForce() {
        //test1: Imperial and alien, no droid or opponent's character; test2: 1 Force; test3: power and forfeit +1
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("greedo"), scn.GetDSCard("droid"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("belt"));
        DSReady(scn, 4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("belt"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("greedo"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("droid"), scn.GetLSCard("rebel")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("trooper"))); //test3
        assertEquals(2 + 1, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    @Test
    public void StormtrooperUtilityBeltAddsTwoOnDeathStar() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("belt"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("trooper")));
        assertEquals(2 + 2, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }
}
