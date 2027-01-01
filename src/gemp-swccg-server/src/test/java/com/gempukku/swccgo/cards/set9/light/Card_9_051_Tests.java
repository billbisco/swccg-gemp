package com.gempukku.swccgo.cards.set9.light;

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

/** Heading For The Medical Frigate */
public class Card_9_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_51");
                    put("aim", "12_44");
                    put("plan", "12_41");
                    put("shot", "11_18");
                    put("memorial", "1_45");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void HeadingForTheMedicalFrigateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Heading For The Medical Frigate", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void HeadingForTheMedicalFrigateStartingDeploysUpToThreeEffectsThatAreFreeImmuneToAlterAndDeployOnTable() {
        //Crash Site Memorial is not immune to Alter
        var scn = GetScenario();
        scn.StartGame();
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("aim"), scn.GetLSCard("plan"), scn.GetLSCard("shot")));
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("aim"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("shot"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("aim"), scn.GetLSCard("shot"));
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSCard("plan")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    /** Luke battles a stormtrooper and Light Side draws battle destiny 3 with Heading For The Medical Frigate in hand. */
    private VirtualTableScenario GetDestinyDraw() {
        var scn = GetScenario();
        scn.StartGame();
        scn.LSPass();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.LSChooseYes();
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void HeadingForTheMedicalFrigateUsedAddsOneToYourBattleDestinyJustDrawn() {
        var scn = GetDestinyDraw();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(3 + 1, scn.GetLSTotalDestiny());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }
}
