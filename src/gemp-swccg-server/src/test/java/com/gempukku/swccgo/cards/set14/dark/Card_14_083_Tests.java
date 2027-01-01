package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("oom9", "14_83");
                    put("bike", "8_169");
                    put("aat", "14_121");
                    put("launchers", "14_128");
                    put("openFire", "14_99");
                    put("ceaseFire", "14_101");
                    put("plains", "12_170");
                    put("swamp", "12_171");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void OOM9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("oom9").getBlueprint();

        assertEquals("OOM-9", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.THEED_PALACE);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.OFFICER_BATTLE_DROID);
        }});
    }

    @Test
    public void OOM9AddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var oom9 = scn.GetDSCard("oom9");
        var bike = scn.GetDSCard("bike");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, bike);
        scn.BoardAsPilot(bike, oom9);
        assertEquals(3, scn.GetPower(bike));
    }

    private VirtualTableScenario FireLaunchersAtLuke(int destiny) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var oom9 = scn.GetDSCard("oom9");
        var aat = scn.GetDSCard("aat");
        var launchers = scn.GetDSCard("launchers");
        var plains = scn.GetDSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, aat, luke);
        scn.AttachCardsTo(aat, launchers);
        scn.BoardAsPilot(aat, oom9);
        scn.DSStartBattleAndSkipToWeaponsSegment(plains);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(launchers, "Fire");
        scn.DSChooseCard(luke);
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(oom9)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void OOM9MayAddOneToEnergyShellWeaponDestiny() {
        //test1: Luke's destiny number is 1
        var scn = FireLaunchersAtLuke(0);
        var luke = scn.GetLSCard("luke");
        var oom9 = scn.GetDSCard("oom9");
        scn.DSUseCardAction(oom9, "Add 1");
        scn.PassAllResponses();
        assertTrue(luke.isHit()); //test1
    }

    @Test
    public void OOM9MaySubtractOneFromEnergyShellWeaponDestiny() {
        //test1: Luke's destiny number is 1; the launchers themselves may subtract 1 too
        var scn = FireLaunchersAtLuke(2);
        var luke = scn.GetLSCard("luke");
        var oom9 = scn.GetDSCard("oom9");
        scn.DSUseCardAction(oom9, "Subtract 1");
        scn.PassAllResponses();
        assertTrue(luke.isHit()); //test1
    }

    @Test
    public void OOM9TakesOpenFireOrCeaseFireIntoHandTwicePerGameAtBattlePlains() {
        var scn = GetScenario();
        var oom9 = scn.GetDSCard("oom9");
        var openFire = scn.GetDSCard("openFire");
        var ceaseFire = scn.GetDSCard("ceaseFire");
        var plains = scn.GetDSCard("plains");
        var swamp = scn.GetDSCard("swamp");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        //test1: not at another site; test2: twice; test3: not a third time
        scn.MoveLocationToTable(plains);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, oom9);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(oom9)); //test1
        scn.MoveCardsToLocation(plains, oom9);
        scn.MoveCardsToTopOfDSReserveDeck(openFire, ceaseFire, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(oom9, "Take card");
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(openFire);
        scn.PassAllResponses();
        assertInHand(openFire); //test2
        scn.LSPass();
        scn.DSUseCardAction(oom9, "Take card");
        scn.DSChooseCard(ceaseFire);
        scn.PassAllResponses();
        assertInHand(ceaseFire); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(oom9)); //test3
    }
}
