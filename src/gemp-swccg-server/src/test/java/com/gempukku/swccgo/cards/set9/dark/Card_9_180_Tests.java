package com.gempukku.swccgo.cards.set9.dark;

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

public class Card_9_180_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("luke", "1_19");
                    put("redFive", "1_145");
                }},
                new HashMap<>() {{
                    put("battery", "9_180");
                    put("devastator", "1_302");
                    put("tie", "1_304");
                    put("battleship", "14_116");
                    put("deathstar", "2_143");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HeavyTurbolaserBatteryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("battery").getBlueprint();

        assertEquals("Heavy Turbolaser Battery", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TURBOLASER_BATTERY);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_CAPITALS);
        }});
    }

    @Test
    public void HeavyTurbolaserBatteryDeploysOnYourStarDestroyerOrMobileSystemForFourForce() {
        var scn = GetScenario();
        var battery = scn.GetDSCard("battery");
        var devastator = scn.GetDSCard("devastator");
        scn.MoveCardsToDSHand(battery);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), devastator, scn.GetDSCard("tie"), scn.GetDSCard("battleship"), scn.GetLSCard("corvette"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(8, scn.GetPower(devastator));
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(battery);
        assertTrue(scn.DSHasCardChoicesAvailable(devastator, scn.GetDSCard("deathstar")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("tie"), scn.GetDSCard("battleship"), scn.GetLSCard("corvette"),
                scn.GetDSStartingLocation()));
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(devastator, battery));
        assertEquals(force - 4, scn.GetDSForcePileCount());
        assertEquals(10, scn.GetPower(devastator));
    }

    @Test
    public void HeavyTurbolaserBatteryMayNotDeployWithThreeForce() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("battery"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.PassControlActions();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("battery")));
    }

    private boolean targetHit(boolean fromDeathStar, String target, int firstDestiny, int secondDestiny) {
        var scn = GetScenario();
        var deathStar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        var system = fromDeathStar ? deathStar : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"), scn.GetLSCard("xwing"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(fromDeathStar ? deathStar : scn.GetDSCard("devastator"), scn.GetDSCard("battery"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("battery"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("xwing"), scn.GetLSCard("corvette")));
        scn.PrepareDSDestiny(firstDestiny);
        scn.PrepareDSDestiny(secondDestiny);
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void HeavyTurbolaserBatterySubtractsOneWhenTargetingCapitalStarship() {
        //armor of 4
        assertTrue(targetHit(false, "corvette", 3, 3));
        assertFalse(targetHit(false, "corvette", 2, 3));
    }

    @Test
    public void HeavyTurbolaserBatterySubtractsSixWhenTargetingAnyOtherStarship() {
        //maneuver of 4
        assertTrue(targetHit(false, "xwing", 5, 6));
        assertFalse(targetHit(false, "xwing", 5, 5));
    }

    @Test
    public void HeavyTurbolaserBatteryFiresFromMobileSystem() {
        assertTrue(targetHit(true, "corvette", 3, 3));
        assertFalse(targetHit(true, "xwing", 5, 5));
    }
}
