package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_228_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("firepower", "7_228");
                    put("destroyer", "1_302");
                    put("devastator", "1_301");
                    put("battery1", "1_323");
                    put("battery2", "1_323");
                    put("tie", "1_304");
                    put("cannon", "2_158");
                    put("rifle", "1_312");
                    put("vader", "1_168");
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
    public void FirepowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("firepower").getBlueprint();

        assertEquals("Firepower", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void LoseWeapons(VirtualTableScenario scn) {
        var firepower = scn.GetDSCard("firepower");
        var destroyer = scn.GetDSCard("destroyer");
        var battery1 = scn.GetDSCard("battery1");
        var cannon = scn.GetDSCard("cannon");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(firepower);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer);
        scn.MoveCardsToTopOfDSLostPile(battery1, cannon, rifle);
    }

    @Test
    public void FirepowerStarshipWithTwoStarshipWeaponsIsPowerPlusTwo() {
        var scn = GetScenario();
        //test1: one weapon: nothing
        //test2: two weapons: +2
        var firepower = scn.GetDSCard("firepower");
        var destroyer = scn.GetDSCard("destroyer");
        var devastator = scn.GetDSCard("devastator");
        var battery1 = scn.GetDSCard("battery1");
        var battery2 = scn.GetDSCard("battery2");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(firepower);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer, devastator);
        scn.AttachCardsTo(destroyer, battery1);
        int power = scn.GetPower(destroyer);
        assertEquals(8, power); //test1
        scn.AttachCardsTo(destroyer, battery2);
        assertEquals(10, scn.GetPower(destroyer)); //test2
        assertEquals(9, scn.GetPower(devastator));
    }

    @Test
    public void FirepowerDeploysStarshipWeaponFromLostPileForTwoForceOnceDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: 2 Force in all, not the 3 Force of the weapon
        //test2: once
        var firepower = scn.GetDSCard("firepower");
        var destroyer = scn.GetDSCard("destroyer");
        var battery1 = scn.GetDSCard("battery1");

        LoseWeapons(scn);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(firepower));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(firepower, "Deploy card from Lost Pile");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(battery1);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, battery1));
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(firepower)); //test2
    }
}
