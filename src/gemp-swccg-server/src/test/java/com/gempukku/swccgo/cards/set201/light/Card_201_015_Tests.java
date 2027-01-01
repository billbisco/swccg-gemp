package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sabotage", "201_15");
                    put("spy", "206_5");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("warrior", "1_194");
                    put("blaster", "1_317");
                    put("maul", "14_77");
                    put("superlaser", "2_161");
                    put("deathStar", "2_143");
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
    public void SabotageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sabotage").getBlueprint();

        assertEquals("Sabotage", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Imperial Blaster's destiny number is 3. */
    private boolean BlasterIsLost(int destiny, boolean spyOnTable) {
        var scn = GetScenario();
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.AttachCardsTo(scn.GetDSCard("deathStar"), scn.GetDSCard("superlaser"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("warrior"));
        scn.AttachCardsTo(scn.GetDSCard("warrior"), blaster);
        if (spyOnTable)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sabotage"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("sabotage"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("superlaser")));
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        return blaster.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void SabotageMakesAWeaponLostWhenTotalDestinyIsLessThanItsDestinyNumber() {
        //test1: 2 against 3; test2: 3 against 3; test3: 3 minus 1 for your spy against 3
        assertTrue(BlasterIsLost(2, false)); //test1
        assertFalse(BlasterIsLost(3, false)); //test2
        assertTrue(BlasterIsLost(3, true)); //test3
    }

    private VirtualTableScenario SwingAtTrooper(boolean withSpy) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("trooper"));
        if (withSpy)
            scn.MoveCardsToLocation(site, scn.GetLSCard("spy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sabotage"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("maul"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        return scn;
    }

    @Test
    public void SabotageCancelsAPermanentWeaponTargetingACardWithYourSpy() {
        var scn = SwingAtTrooper(true);
        scn.LSPlayCard(scn.GetLSCard("sabotage"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("trooper").isHit());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("sabotage"));
    }

    @Test
    public void SabotageNeedsYourSpyToCancelAPermanentWeapon() {
        var scn = SwingAtTrooper(false);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("trooper").isHit());
        assertInHand(scn.GetLSCard("sabotage"));
    }
}
