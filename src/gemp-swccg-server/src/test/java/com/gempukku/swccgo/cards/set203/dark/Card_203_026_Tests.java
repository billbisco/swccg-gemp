package com.gempukku.swccgo.cards.set203.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("amidala", "12_22");
                    put("deflection", "6_61");
                }},
                new HashMap<>() {{
                    put("maul", "203_26");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void DarthMaulLoneHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maul").getBlueprint();

        assertEquals("Darth Maul, Lone Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_3);
            add(Icon.SITH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DarthMaulLoneHunterMayBeTakenIntoHandToRedrawDestiny() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(4);
        scn.MoveCardsToTopOfDSReserveDeck(maul);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(maul, "Take into hand");
        scn.PassAllResponses();
        assertInHand(maul);
        // Vader adds 1 to the new draw
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void DarthMaulLoneHunterCancelsAmidalasGameTextAtSameLocationOnly() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var amidala = scn.GetLSCard("amidala");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, amidala);
        scn.MoveCardsToLocation(elsewhere, maul);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(amidala.isGameTextCanceled());
        scn.MoveCardsToLocation(site, maul);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(amidala.isGameTextCanceled());
    }

    /** Vader swings at Obi-Wan and Light Side answers with Blaster Deflection; whether Obi-Wan is hit. */
    private boolean SwingAtObiWan(boolean maulHere) {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var obi = scn.GetLSCard("obi");
        var deflection = scn.GetLSCard("deflection");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, obi);
        scn.MoveCardsToLocation(maulHere ? site : scn.GetLSStartingLocation(), maul);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToLSHand(deflection);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(obi);
        scn.LSPlayCard(deflection);
        scn.PassAllResponses();
        return obi.isHit();
    }

    @Test
    public void DarthMaulLoneHunterCancelsBlasterDeflectionHere() {
        assertTrue(SwingAtObiWan(true));
        assertFalse(SwingAtObiWan(false));
    }

    @Test
    public void DarthMaulLoneHunterIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, maul);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), maul), scn.epsilon);
    }
}
