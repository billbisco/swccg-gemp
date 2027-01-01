package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Kuat Drive Yards (V) */
public class Card_200_111_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "200_111"); // Kuat Drive Yards
                    put("devastator", "1_301"); // Devastator
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("order", "9_96"); // We're In Attack Position Now
                    put("kiffex", "2_147"); // Kiffex
                    put("deathstar", "2_143"); // Death Star
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KuatDriveYardsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Kuat Drive Yards", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void KuatDriveYardsMakesUniqueImperialClassStarDestroyersDrawBattleDestinyAndImmuneToAttritionLessThanFour() {
        for (String starship : new String[]{"devastator", "isd"}) {
            var scn = GetTable();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(starship), scn.GetLSCard("xwing"));
            boolean unique = starship.equals("devastator");
            assertEquals(unique ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard(starship)), scn.epsilon);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(unique ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void KuatDriveYardsDeploysBattlegroundSystemFromReserveDeckForTwoForce() {
        var scn = GetTable();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("kiffex"), scn.GetDSCard("deathstar"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy battleground system");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("kiffex"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kiffex"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void KuatDriveYardsCancelsWereInAttackPositionNow() {
        var scn = GetTable();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("order"));
    }
}
