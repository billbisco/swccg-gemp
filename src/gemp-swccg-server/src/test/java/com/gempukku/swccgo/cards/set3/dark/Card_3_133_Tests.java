package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "102_2");
                    put("leia", "102_3");
                    put("solo", "1_111");
                    put("courage", "1_119");
                    put("know", "8_56");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("nerf", "3_133");
                    put("vader", "1_168");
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
    public void ScruffyLookingNerfHerderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nerf").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Dark Side attacks and Light Side plays the Interrupt; Dark Side cancels it with the Used mode. */
        private void CancelWith(VirtualTableScenario scn, String light, String... rebels) {
            var site = scn.GetDSStartingLocation();
            var interrupt = scn.GetLSCard(light);
            scn.MoveCardsToDSHand(scn.GetDSCard("nerf"));
            scn.MoveCardsToLSHand(interrupt);
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            for (var rebel : rebels)
                scn.MoveCardsToLocation(site, scn.GetLSCard(rebel));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            int destinies = scn.GetLSBattleDestinyCount();
            scn.DSPass();
            scn.LSPlayCard(interrupt);
            scn.DSPlayUsedInterrupt(scn.GetDSCard("nerf"));
            scn.PassAllResponses();

            assertInZone(Zone.TOP_OF_LOST_PILE, interrupt);
            assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("nerf"));
            assertEquals(destinies, scn.GetLSBattleDestinyCount());
        }

    @Test
    public void ScruffyLookingNerfHerderCancelsSoloHanAsUsedInterrupt() {
        var scn = GetScenario();

        scn.StartGame();
        CancelWith(scn, "solo", "han");
    }

    @Test
    public void ScruffyLookingNerfHerderCancelsWarriorsCourageAsUsedInterrupt() {
        var scn = GetScenario();

        scn.StartGame();
        CancelWith(scn, "courage", "leia");
    }

    @Test
    public void ScruffyLookingNerfHerderCancelsIKnowAsUsedInterrupt() {
        var scn = GetScenario();

        scn.StartGame();
        CancelWith(scn, "know", "han", "leia");
    }

        /** Vader (6) attacks Han (2) and Leia (2); Dark Side draws 0 (+1 from Vader) and Light Side the given destiny. */
        private void SubtractTwoDestiny(VirtualTableScenario scn, int lightDestiny, int first, int second) {
            var site = scn.GetDSStartingLocation();
            var nerf = scn.GetDSCard("nerf");
            scn.MoveCardsToDSHand(nerf);
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareDSDestiny(0);
            scn.PrepareLSDestiny(lightDestiny);
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(7, scn.GetDSTotalPower());
            assertEquals(4 + lightDestiny, scn.GetLSTotalPower());
            scn.PrepareDSDestiny(second);
            scn.PrepareDSDestiny(first);
            scn.LSPass();
            scn.DSPlayLostInterrupt(nerf);
            scn.PassAllResponses();
        }

    @Test
    public void ScruffyLookingNerfHerderSubtractsTwoDestinyFromOpponentsAttritionAndTotalPower() {
        var scn = GetScenario();
        //test1: Light Side's attrition of 5 drops by 1 + 2 to 2
        //test2: its total power of 9 drops to 6, so it loses to 7 by 1

        scn.StartGame();
        SubtractTwoDestiny(scn, 5, 1, 2);
        assertEquals(2, scn.GetUnpaidDSAttrition()); //test1
        assertEquals(1, scn.GetUnpaidLSBattleDamage()); //test2
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void ScruffyLookingNerfHerderCannotReduceAttritionOrTotalPowerBelowZero() {
        var scn = GetScenario();
        //test1: 6 + 7 is more than the attrition of 5 and the total power of 9

        scn.StartGame();
        SubtractTwoDestiny(scn, 5, 6, 7);
        assertEquals(0, scn.GetUnpaidDSAttrition()); //test1
        assertEquals(7, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void ScruffyLookingNerfHerderCannotBeUsedAgainstAttritionWithoutBothHanAndLeia() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var nerf = scn.GetDSCard("nerf");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(nerf);
        scn.MoveCardsToLocation(site, vader, han, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(nerf));
    }
}
