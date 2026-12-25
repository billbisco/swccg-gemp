package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_137_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("motion", "12_137");
                    put("tikkes", "12_122");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("five", "5_120");
                    put("dungeon", "6_164");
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
    public void MotionSupportedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("motion").getBlueprint();

        assertEquals("Motion Supported", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MotionSupportedAddsTwoToYourNextForceDrainAtBattlegroundWhenSenatorIsPlacedHere() {
        var scn = GetScenario();
        var motion = scn.GetDSCard("motion");
        var tikkes = scn.GetDSCard("tikkes");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(motion);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(tikkes);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(motion, "Add 2");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(motion, tikkes));
        scn.LSPass();
        //test1: with a senator here the action may not be used again
        assertFalse(scn.DSCardActionAvailable(motion)); //test1

        //test2: the next Force drain only
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(site.getBlueprint().getIconCount(Icon.LIGHT_FORCE) + 2, scn.GetForceDrainRemaining()); //test2
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(scn.GetDSStartingLocation().getBlueprint().getIconCount(Icon.LIGHT_FORCE), scn.GetForceDrainRemaining()); //test2
    }

    @Test
    public void MotionSupportedSubstitutesBattleDestinyFromHandWithWealthAgendaHere() {
        var scn = GetScenario();
        var motion = scn.GetDSCard("motion");
        var tikkes = scn.GetDSCard("tikkes");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(motion);
        scn.StackCardsOn(motion, tikkes);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.MoveCardsToDSHand(scn.GetDSCard("five"));
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        var drawn = scn.GetTopOfDSReserveDeck();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(motion, "substitute");
        scn.DSChooseCard(scn.GetDSCard("five"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, drawn);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("five"));
        assertEquals(4, scn.GetDSTotalDestiny());
    }
}
