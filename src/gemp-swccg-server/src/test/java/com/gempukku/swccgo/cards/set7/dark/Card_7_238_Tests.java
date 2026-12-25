package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_238_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("alter", "1_71");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("drive", "7_238");
                    put("rendili", "7_287");
                    put("carida", "8_156");
                    put("victory", "2_155");
                    put("imperialClass", "1_302");
                    put("battery", "1_323");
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
    public void RendiliStarDriveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("drive").getBlueprint();

        assertEquals("Rendili StarDrive", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void RendiliStarDriveDeploysOnlyOnRendiliSystem() {
        var scn = GetScenario();
        var drive = scn.GetDSCard("drive");
        var rendili = scn.GetDSCard("rendili");
        var carida = scn.GetDSCard("carida");
        scn.StartGame();
        scn.MoveLocationToTable(rendili);
        scn.MoveLocationToTable(carida);
        scn.MoveCardsToDSHand(drive);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(drive);
        assertTrue(scn.DSHasCardChoiceAvailable(rendili));
        assertTrue(scn.DSHasCardChoiceNotAvailable(carida));
        scn.DSChooseCard(rendili);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rendili, drive));
    }

    /** Force used to deploy the starship to the system with the Effect on Rendili. */
    private int ForceUsedToDeploy(String starship, String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.AttachCardsTo(scn.GetDSCard("rendili"), scn.GetDSCard("drive"));
        scn.MoveCardsToDSHand(scn.GetDSCard(starship));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(starship), scn.GetDSCard(system));
        assertAtLocation(scn.GetDSCard(system), scn.GetDSCard(starship));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void RendiliStarDriveMakesVictoryClassStarDestroyersDeployMinusTwoOnlyAtRendili() {
        //test1: Victory-class at Rendili
        //test2: Victory-class elsewhere
        //test3: another Star Destroyer at Rendili
        assertEquals(4, ForceUsedToDeploy("victory", "rendili")); //test1
        assertEquals(6, ForceUsedToDeploy("victory", "carida")); //test2
        assertEquals(8, ForceUsedToDeploy("imperialClass", "rendili")); //test3
    }

    @Test
    public void RendiliStarDriveMakesYourTurbolaserBatteriesDeployForFree() {
        var scn = GetScenario();
        var battery = scn.GetDSCard("battery");
        var imperialClass = scn.GetDSCard("imperialClass");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.AttachCardsTo(scn.GetDSCard("rendili"), scn.GetDSCard("drive"));
        scn.MoveCardsToLocation(scn.GetDSCard("carida"), imperialClass);
        scn.MoveCardsToDSHand(battery);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(battery, imperialClass);
        assertTrue(scn.IsAttachedTo(imperialClass, battery));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** Fires the battery at Carida at a Corellian Corvette (defense value 4) with destinies 2 and 3. */
    private VirtualTableScenario FireBattery(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        if (withEffect)
            scn.AttachCardsTo(scn.GetDSCard("rendili"), scn.GetDSCard("drive"));
        scn.MoveCardsToLocation(scn.GetDSCard("carida"), scn.GetDSCard("imperialClass"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard("imperialClass"), scn.GetDSCard("battery"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("carida"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(2);
        return scn;
    }

    @Test
    public void RendiliStarDriveMakesTurbolaserBatteryFireForFreeAndAddsOneToEachWeaponDestinyDraw() {
        //test1: no Force used
        //test2: 2 + 3 + 2 (one for each draw) - 2 = 5 > 4
        //test3: without the Effect, 2 Force used and 2 + 3 - 2 = 3 misses
        for (boolean withEffect : new boolean[]{true, false}) {
            var scn = FireBattery(withEffect);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("battery"));
            scn.DSChooseCard(scn.GetLSCard("corvette"));
            scn.PassAllResponses();
            assertEquals(withEffect ? force : force - 2, scn.GetDSForcePileCount()); //test1 //test3
            assertEquals(withEffect, scn.GetLSCard("corvette").isHit()); //test2 //test3
        }
    }

    @Test
    public void RendiliStarDriveIsImmuneToAlterOnlyWhileYouOccupyRendili() {
        for (boolean occupied : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("rendili"));
            scn.MoveLocationToTable(scn.GetDSCard("carida"));
            scn.AttachCardsTo(scn.GetDSCard("rendili"), scn.GetDSCard("drive"));
            scn.MoveCardsToLocation(scn.GetDSCard(occupied ? "rendili" : "carida"), scn.GetDSCard("victory"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
            scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!occupied, scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        }
    }
}
