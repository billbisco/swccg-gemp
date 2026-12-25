package com.gempukku.swccgo.cards.set9.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("battery", "9_89");
                    put("liberty", "9_76");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tie", "1_304");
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
        var card = scn.GetLSCard("battery").getBlueprint();

        assertEquals("Heavy Turbolaser Battery", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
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
    public void HeavyTurbolaserBatteryDeploysForFourForceOnYourStarCruiserAndAddsTwoToPower() {
        var scn = GetScenario();
        //test1: not on another capital starship
        //test2: 4 Force, power +2
        var battery = scn.GetLSCard("battery");
        var liberty = scn.GetLSCard("liberty");
        var corvette = scn.GetLSCard("corvette");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, liberty, corvette);
        scn.MoveCardsToLSHand(battery);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int power = scn.GetPower(liberty);
        scn.LSDeployCard(battery);
        assertFalse(scn.LSHasCardChoiceAvailable(corvette)); //test1
        scn.LSChooseCard(liberty);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(liberty, battery)); //test2
        assertEquals(force - 4, scn.GetLSForcePileCount()); //test2
        assertEquals(power + 2, scn.GetPower(liberty)); //test2
    }

    /** Liberty fires at the target with the two destinies, for 2 Force; is the target hit? */
    private boolean Hits(VirtualTableScenario scn, String target, int first, int second) {
        var battery = scn.GetLSCard("battery");
        var liberty = scn.GetLSCard("liberty");
        var system = scn.GetLSStartingLocation();
        var enemy = scn.GetDSCard(target);
        scn.StartGame();
        scn.MoveCardsToLocation(system, liberty, enemy);
        scn.AttachCardsTo(liberty, battery);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(first);
        scn.PrepareLSDestiny(second);
        scn.LSUseCardAction(battery);
        scn.LSChooseCard(enemy);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return enemy.isHit();
    }

    @Test
    public void HeavyTurbolaserBatterySubtractsOneAgainstCapitalStarship() {
        var scn = GetScenario();
        //test1: 3 + 5 - 1 = 7 hits armor 6
        //test2: 3 + 4 - 1 = 6 does not
        assertTrue(Hits(scn, "destroyer", 3, 5)); //test1
        assertFalse(Hits(GetScenario(), "destroyer", 3, 4)); //test2
    }

    @Test
    public void HeavyTurbolaserBatterySubtractsSixAgainstOtherStarship() {
        var scn = GetScenario();
        //test1: 4 + 6 - 6 = 4 hits maneuver 3
        //test2: 4 + 5 - 6 = 3 does not
        assertTrue(Hits(scn, "tie", 4, 6)); //test1
        assertFalse(Hits(GetScenario(), "tie", 4, 5)); //test2
    }
}
