package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_323o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("battery", "1_323o");
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("deathstar", "2_143");
                }},
                10, 10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void TurbolaserBatteryPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("battery").getBlueprint();

        assertEquals("Turbolaser Battery", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("High-powered blasters. Require power generators, cryogenic cooling units and large crews. More effective against capital starships than starfighters.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TURBOLASER_BATTERY);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_CAPITALS);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    @Test
    public void TurbolaserBatteryPrintedDeploysForThreeForceOnYourStarDestroyerOrMobileSystem() {
        var scn = GetScenario();
        var battery = scn.GetDSCard("battery");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer, scn.GetDSCard("tie"), scn.GetLSCard("corvette"));
        scn.MoveCardsToDSHand(battery);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(battery);
        assertTrue(scn.DSHasCardChoicesAvailable(destroyer, scn.GetDSCard("deathstar")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("tie"), scn.GetLSCard("corvette"), scn.GetDSStartingLocation()));
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, battery));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    private boolean hitsDrawing(String target, int first, int second) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("battery"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void TurbolaserBatteryPrintedSubtractsTwoAgainstCapitalStarship() {
        // Corellian Corvette armor 4
        assertTrue(hitsDrawing("corvette", 3, 4));
        assertFalse(hitsDrawing("corvette", 2, 4));
    }

    @Test
    public void TurbolaserBatteryPrintedSubtractsFiveAgainstStarfighter() {
        // X-wing maneuver 4
        assertTrue(hitsDrawing("xwing", 4, 6));
        assertFalse(hitsDrawing("xwing", 4, 5));
    }
}
