package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

/** Prepared Defenses */
public class Card_9_139_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "9_139");
                    put("arrest", "12_135");
                    put("anakin", "11_70");
                    put("battle", "12_129");
                    put("rack", "1_211");
                    put("rebellion", "9_127");
                    put("trooper", "1_194");
                    put("djas", "1_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PreparedDefensesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Prepared Defenses", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PreparedDefensesStartingDeploysUpToThreeEffectsThatAreFreeImmuneToAlterAndDeployOnTable() {
        //Blaster Rack is not immune to Alter and Insignificant Rebellion costs 2 Force
        var scn = GetScenario();
        scn.StartGame();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("arrest"), scn.GetDSCard("anakin"), scn.GetDSCard("battle")));
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("arrest"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("anakin"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("battle"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("arrest"), scn.GetDSCard("anakin"), scn.GetDSCard("battle"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }

    /** Djas Puhr battles a trooper and Dark Side draws battle destiny 3 with Prepared Defenses in hand. */
    private VirtualTableScenario GetDestinyDraw() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSPass();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("djas"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void PreparedDefensesUsedAddsOneToYourBattleDestinyJustDrawn() {
        var scn = GetDestinyDraw();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }
}
